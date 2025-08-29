#include "usart.h"
#include "usart2.h"
#include "sg90.h"

// C库
#include <string.h>
#include <stdio.h>
extern Device_Satte_Typedef device_state_init; // 设备状态

/**
 * @brief  配置嵌套向量中断控制器NVIC
 * @param  无
 * @retval 无
 */
static void NVIC_Configuration(void)
{
	NVIC_InitTypeDef NVIC_InitStructure;

	/* 嵌套向量中断控制器组选择 */
	NVIC_PriorityGroupConfig(NVIC_PriorityGroup_2);

	/* 配置USART为中断源 */
	NVIC_InitStructure.NVIC_IRQChannel = DEBUG_USART_IRQ;
	/* 抢断优先级*/
	NVIC_InitStructure.NVIC_IRQChannelPreemptionPriority = 3;
	/* 子优先级 */
	NVIC_InitStructure.NVIC_IRQChannelSubPriority = 3;
	/* 使能中断 */
	NVIC_InitStructure.NVIC_IRQChannelCmd = ENABLE;
	/* 初始化配置NVIC */
	NVIC_Init(&NVIC_InitStructure);
}
// 串口1中断服务程序
// 注意,读取USARTx->SR能避免莫名其妙的错误
u8 USART2_RX_BUF[USART2_REC_LEN]; // 接收缓冲,最大USART_REC_LEN个字节.
// 接收状态
// bit15，	接收完成标志
// bit14，	接收到0x0d
// bit13~0，	接收到的有效字节数目
u16 USART2_RX_STA = 0; // 接收状态标记
					   /**
						* @brief  USART GPIO 配置,工作参数配置
						* @param  无
						* @retval 无
						*/
void Usart2_Init(u32 bound)
{
	GPIO_InitTypeDef GPIO_InitStructure;
	USART_InitTypeDef USART_InitStructure;

	// 打开串口GPIO的时钟
	DEBUG_USART_GPIO_APBxClkCmd(DEBUG_USART_GPIO_CLK, ENABLE);

	// 打开串口外设的时钟
	DEBUG_USART_APBxClkCmd(DEBUG_USART_CLK, ENABLE);

	// 将USART Tx的GPIO配置为推挽复用模式
	GPIO_InitStructure.GPIO_Pin = DEBUG_USART_TX_GPIO_PIN;
	GPIO_InitStructure.GPIO_Mode = GPIO_Mode_AF_PP;
	GPIO_InitStructure.GPIO_Speed = GPIO_Speed_50MHz;
	GPIO_Init(DEBUG_USART_TX_GPIO_PORT, &GPIO_InitStructure);

	// 将USART Rx的GPIO配置为浮空输入模式
	GPIO_InitStructure.GPIO_Pin = DEBUG_USART_RX_GPIO_PIN;
	GPIO_InitStructure.GPIO_Mode = GPIO_Mode_IN_FLOATING;
	GPIO_Init(DEBUG_USART_RX_GPIO_PORT, &GPIO_InitStructure);

	// 配置串口的工作参数
	// 配置波特率
	USART_InitStructure.USART_BaudRate = bound;
	// 配置 针数据字长
	USART_InitStructure.USART_WordLength = USART_WordLength_8b;
	// 配置停止位
	USART_InitStructure.USART_StopBits = USART_StopBits_1;
	// 配置校验位
	USART_InitStructure.USART_Parity = USART_Parity_No;
	// 配置硬件流控制
	USART_InitStructure.USART_HardwareFlowControl = USART_HardwareFlowControl_None;
	// 配置工作模式，收发一起
	USART_InitStructure.USART_Mode = USART_Mode_Rx | USART_Mode_Tx;
	// 完成串口的初始化配置
	USART_Init(DEBUG_USARTx, &USART_InitStructure);

	// 串口中断优先级配置
	NVIC_Configuration();

	// 使能串口接收中断
	USART_ITConfig(DEBUG_USARTx, USART_IT_RXNE, ENABLE);

	// 使能串口
	USART_Cmd(DEBUG_USARTx, ENABLE);

	// 清除发送完成标志
	// USART_ClearFlag(USART1, USART_FLAG_TC);
}
void Usart2_Clear(void)
{

	memset(USART2_RX_BUF, 0, USART2_REC_LEN);
	USART2_RX_STA = 0;
}
// 处理接收到的串口的数据
void Send_Usart2(void)
{
	if (USART2_RX_STA)
	{
		if (USART2_RX_STA > 15)
		{
			if (device_state_init.open == 0)
			{
				device_state_init.open = 1;
				device_state_init.check_open++;
				TIM_SetCompare1(TIM3, 15);
			}
			device_state_init.open_time = 10;
		}
		Usart2_Clear(); // 清空接收数据
	}
}
// 读取卡内次数模式
void ReadNfc(void)
{
	u8 NFC[11] = {0x00, 0x00, 0xFF, 0x04, 0xFC, 0xD4, 0x4A, 0x02, 0x00, 0xE0, 0x00};
	Usart_SendArray(DEBUG_USARTx, NFC, 11);
}
// 唤醒模式
void RouseNfc(void)
{
	u8 NFC[24] = {0x55, 0x55, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0xff, 0x03, 0xfd, 0xd4, 0x14, 0x01, 0x17, 0x00};

	Usart_SendArray(DEBUG_USARTx, NFC, 24);
}
// 串口中断服务函数
void DEBUG_USART_IRQHandler(void)
{
	u8 Res;
	if (USART_GetITStatus(DEBUG_USARTx, USART_IT_RXNE) != RESET) // 接收中断(接收到的数据必须是0x0d 0x0a结尾)
	{
		Res = USART_ReceiveData(DEBUG_USARTx); // 读取接收到的数据

		if ((USART2_RX_STA & 0x8000) == 0) // 接收未完成
		{
			if (USART2_RX_STA & 0x4000) // 接收到了0x0d
			{
				if (Res != 0x0a)
					USART2_RX_STA = 0; // 接收错误,重新开始
				else
					USART2_RX_STA |= 0x8000; // 接收完成了
			}
			else // 还没收到0X0D
			{
				if (Res == 0x0d)
					USART2_RX_STA |= 0x4000;
				else
				{
					USART2_RX_BUF[USART2_RX_STA & 0X3FFF] = Res;
					USART2_RX_STA++;
					if (USART2_RX_STA > (USART2_REC_LEN - 1))
						USART2_RX_STA = 0; // 接收数据错误,重新开始接收
				}
			}
		}
	}
}
