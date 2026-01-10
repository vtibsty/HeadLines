package com.heima.headlines.bean

// 单个频道数据类
data class Channel(
    val id: String, // 频道ID
    val name: String // 频道名称
)

// 频道响应数据体
data class ChannelData(
    val channels: List<Channel> // 频道列表
)

// 完整的频道响应
data class ChannelResponse(
    val message: String, // 消息提示
    val data: ChannelData // 响应数据体
)
