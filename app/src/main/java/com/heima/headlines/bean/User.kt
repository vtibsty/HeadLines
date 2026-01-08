package com.heima.headlines.bean

// 请求体参数（对应接口的“请求体-data”）
data class LoginRequest(
    val mobile: String, // 手机号（必须）
    val code: String    // 密码（必须，接口要求万能密码是246810）
)

// 接口响应数据（对应接口的“响应体格式”）
data class LoginResponse(
    val message: String, // 消息提示（比如“登录成功”）
    val data: LoginData  // 响应数据体
)

// 响应数据体中的token信息
data class LoginData(
    val token: String,         // 用户token（有效期2小时）
    val refresh_token: String  // 刷新token（用于token过期后更新）
)