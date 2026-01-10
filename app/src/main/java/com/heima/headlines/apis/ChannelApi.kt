package com.heima.headlines.apis

import com.heima.headlines.bean.ChannelResponse
import retrofit2.http.GET

interface ChannelApi {
    // GET请求：获取用户频道列表
    @GET("v1_0/user/channels")
    suspend fun getChannels(): ChannelResponse
}
