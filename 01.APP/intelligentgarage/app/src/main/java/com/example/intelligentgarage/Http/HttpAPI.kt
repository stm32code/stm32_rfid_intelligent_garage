package com.example.intellectwalkingstick.Http

import com.example.intelligentgarage.Model.EquipmentData.Equipment0nline
import com.example.intelligentgarage.Model.EquipmentData.EquipmentBean
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Headers


interface HttpAPI {
    //OneNET 历史数据
    @Headers("api-key:2LWjAR4kKBdnPgA2QDCfWW4UU0E=")
    @GET("1076891854/datapoints?limit=100")
    fun getEquipmentData(): Call<EquipmentBean>

    //OneNET 设备状态
    @Headers("api-key:2LWjAR4kKBdnPgA2QDCfWW4UU0E=")
    @GET("1076891854")
    fun getEquipmentonline(): Call<Equipment0nline>
}