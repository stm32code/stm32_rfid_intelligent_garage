package com.example.intelligentwindows.Model

import java.time.LocalDateTime

data class Receive(
    var temp: String? = null,
    var humi: String? = null,
    var light: String? = null,
    var smoke: String? = null,
    var door: String? = null,
    var led: String? = null
)
