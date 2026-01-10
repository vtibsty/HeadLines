package com.heima.headlines.utils

import android.content.Context
import com.heima.headlines.apis.ChannelApi
import com.heima.headlines.apis.LoginApi
import com.heima.headlines.storage.SPUtils
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 接口的统一前缀地址（接口文档里的“接口统一的前缀地址”）
    private const val BASE_URL = "https://geek.itheima.net/"

    // 创建OkHttpClient实例
    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY // 打印完整日志
        }

        val authInterceptor = object : Interceptor {
            override fun intercept(chain: Interceptor.Chain): Response {
                val originalRequest = chain.request()
                // 从SP获取token
                val token = SPUtils.getToken(chain.call().request().url.host)
                
                // 如果有token，添加认证头
                val newRequest = if (token.isNotEmpty()) {
                    originalRequest.newBuilder()
                        .addHeader("Authorization", "Bearer $token")
                        .build()
                } else {
                    originalRequest
                }
                return chain.proceed(newRequest)
            }
        }

        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .build()
    }

    // 单例Retrofit实例（lazy懒加载，用到时才初始化）
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // 自动解析JSON
            .build()
    }

    // 提供LoginApi的实例（供外部调用）
    val loginApi: LoginApi by lazy {
        retrofit.create(LoginApi::class.java)
    }

    // 提供ChannelApi的实例（供外部调用）
    val channelApi: ChannelApi by lazy {
        retrofit.create(ChannelApi::class.java)
    }
}