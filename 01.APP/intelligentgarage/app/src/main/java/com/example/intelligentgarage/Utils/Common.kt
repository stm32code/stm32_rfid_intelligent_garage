package com.example.intelligentwaterheater.Utils


import android.os.Handler
import com.itfitness.mqttlibrary.MQTTHelper
import org.json.JSONObject

object Common {
    var Sever = "tcp://183.230.40.39:6002" //mqtt连接ip oneNET为183.230.40.39

//    var Sever = "tcp://192.168.37.20:1883" //mqtt连接ip oneNET为183.230.40.39
    var PORT = "6002"//oneNET为6002
    var ReceiveTopic = "carbarnapp_topic"
    var PushTopic = "carbarn_topic"
    var DriveID = "1076891894"  //mqtt连接id  oneNET为设备id
    var DriveName = "519264"  //设置用户名。跟Client ID不同。用户名可以看做权限等级"  oneNET为产品ID
    var DrivePassword = "5"// //设置登录密码  oneNET为设备鉴权或apikey
    var Drive2ID = "1076891854"
    var api_key = "2LWjAR4kKBdnPgA2QDCfWW4UU0E="
    var DeviceOnline = false //底层是否在线
    var LatestOnlineDate = "离线" //最近在线时间
    var mqttHelper: MQTTHelper? = null
    lateinit var mHandler: Handler

    /**
     * 去除实体类中的为null的
     */
    fun modelRemoveNull(send: String): String {
        val jsonObject = JSONObject(send)
        val dataObject = jsonObject.getJSONObject("data")
        val filteredDataObject = JSONObject()
        val keys = dataObject.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = dataObject.opt(key)
            if (value != null && value != JSONObject.NULL) {
                filteredDataObject.put(key, value)
            }
        }
        val filteredJsonObject =
            JSONObject().put("cmd", jsonObject["cmd"]).put("data", filteredDataObject)
        return filteredJsonObject.toString()
    }
}


