package com.heima.headlines.apis

import com.heima.headlines.bean.LoginRequest
import com.heima.headlines.bean.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginApi {
    // POST请求：接口路径是/v1_0/authorizations
    // @Body：将LoginRequest对象转为JSON请求体
    @POST("v1_0/authorizations")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}