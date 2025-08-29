package com.example.intelligentgarage.DIYViews

import android.app.Dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout

import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.example.intellectwalkingstick.Http.HttpAPI
import com.example.intelligentgarage.Model.EquipmentData.EquipmentBean
import com.example.intelligentmedicinecabinet.Adapter.HistoryListViewAdapter
import com.example.intelligentgarage.R
import com.example.intelligentgarage.Utils.HandlerAction
import com.example.intelligentgarage.Utils.MToast
import com.example.intelligentgarage.databinding.BottomSheetDialogFrgmentLayoutBinding
import com.example.intelligentmedicinecabinet.Model.HistoryMedicine
import com.example.outdemotemplate.DB.NurseDao

import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class CustomBottomSheetDialogFragment : BottomSheetDialogFragment(), HandlerAction {
    private lateinit var binding: BottomSheetDialogFrgmentLayoutBinding
    private lateinit var retrofit: Retrofit
    private lateinit var api: HttpAPI
    private lateinit var dataEquipmentCall: retrofit2.Call<EquipmentBean>
    private var dataList = mutableListOf<HistoryMedicine>()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // 填充底部弹窗的布局文件
        binding = BottomSheetDialogFrgmentLayoutBinding.inflate(
            inflater,
            container,
            false
        )

        //构建Retrofit实例
        retrofit = Retrofit.Builder()
            //设置网络请求BaseUrl地址
            .baseUrl("https://api.heclouds.com/devices/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        //创建网络请求接口对象实例
        api = retrofit.create(HttpAPI::class.java)
        dataEquipmentCall = api.getEquipmentData()
        dataEquipmentCall.enqueue(object : retrofit2.Callback<EquipmentBean> {
            override fun onResponse(
                call: retrofit2.Call<EquipmentBean>,
                response: retrofit2.Response<EquipmentBean>
            ) {
                val data: EquipmentBean = response.body()!!
                Log.e("http", Gson().toJson(data))
                if (data.errno == 0) {
                    var i = 0
                    val inputFormat =
                        SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
                    val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

                    for (datagram in data.data.datastreams[0].datapoints) {
//                        val date = inputFormat.parse(datagram.at)
                        dataList.add(
                            HistoryMedicine(
                                datagram.value,
                                outputFormat.format(inputFormat.parse(datagram.at)!!)
                            )
                        )

                    }
                    binding.settingList.adapter = HistoryListViewAdapter(
                        dataList, requireContext()
                    )
                } else MToast.mToast(context, "获取数据失败")
            }

            override fun onFailure(call: retrofit2.Call<EquipmentBean>, t: Throwable) {
                MToast.mToast(context, "请检查网络连接！")
            }

        })

        return binding.root // 返回根视图
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return BottomSheetDialog(requireContext())
    }


    override fun onStart() {
        super.onStart()
        //获取dialog对象
        val dialog = dialog as BottomSheetDialog?
        //把windowsd的默认背景颜色去掉，不然圆角显示不见
        dialog!!.window!!.findViewById<View>(R.id.design_bottom_sheet).setBackgroundDrawable(
            ColorDrawable(
                Color.TRANSPARENT
            )
        )
        //获取diglog的根部局
        val bottomSheet = dialog.delegate.findViewById<FrameLayout>(R.id.design_bottom_sheet)
        if (bottomSheet != null) {
            //获取根部局的LayoutParams对象
            val layoutParams = bottomSheet.layoutParams as CoordinatorLayout.LayoutParams
            layoutParams.height = getPeekHeight()
            //修改弹窗的最大高度，不允许上滑（默认可以上滑）
            bottomSheet.layoutParams = layoutParams
            val behavior = BottomSheetBehavior.from(bottomSheet)
            //peekHeight即弹窗的最大高度
            behavior.peekHeight = getPeekHeight()
            // 初始为展开状态
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }

    }

    /**
     * 弹窗高度，默认为屏幕高度的四分之三
     * 子类可重写该方法返回peekHeight
     * @return height
     */
    private fun getPeekHeight(): Int {
        val peekHeight = resources.displayMetrics.heightPixels
        //设置弹窗高度为屏幕高度的3/4
        return (peekHeight * 0.8F).toInt()
    }

    /**
     * 关闭窗口
     */
    override fun dismiss() {
        super.dismiss()
    }


}