package com.heima.headlines.utils

import com.heima.headlines.apis.LoginApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 接口的统一前缀地址（接口文档里的“接口统一的前缀地址”）
    private const val BASE_URL = "https://geek.itheima.net/"

    // 单例Retrofit实例（lazy懒加载，用到时才初始化）
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // 自动解析JSON
            .build()
    }

    // 提供LoginApi的实例（供外部调用）
    val loginApi: LoginApi by lazy {
        retrofit.create(LoginApi::class.java)
    }
}