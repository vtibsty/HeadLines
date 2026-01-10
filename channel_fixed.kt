package com.heima.headlines.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button\r\nimport android.widget.TextView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.flexbox.FlexboxLayout
import com.google.android.flexbox.FlexboxLayout.LayoutParams
import com.heima.headlines.R
import com.heima.headlines.apis.ChannelApi
import com.heima.headlines.bean.Channel
import com.heima.headlines.storage.SPUtils
import com.heima.headlines.utils.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChannelActivity : AppCompatActivity() {
    // 控件声明
    private lateinit var tvEdit: Button
    private lateinit var flowMyChannels: FlexboxLayout
    private lateinit var flowOptionalChannels: FlexboxLayout

    // 编辑模式标记
    private var isEditMode = false
    // 频道数据
    private val myChannelList = mutableListOf<Channel>()
    private val optionalChannelList = mutableListOf<Channel>()
    
    // 默认推荐频道（不可删除）
    private val defaultChannel = Channel("0", "推荐")
    
    // 所有可选频道列表（模拟完整的频道库�?    private val allChannels = listOf(
        Channel("1", "html"),
        Channel("2", "开发者资�?),
        Channel("3", "c++"),
        Channel("4", "css"),
        Channel("5", "数据�?),
        Channel("6", "区块�?),
        Channel("7", "go"),
        Channel("8", "产品"),
        Channel("9", "后端"),
        Channel("10", "linux"),
        Channel("11", "人工智能"),
        Channel("12", "php"),
        Channel("13", "架构"),
        Channel("14", "前端"),
        Channel("15", "java"),
        Channel("16", "算法"),
        Channel("17", "面试"),
        Channel("18", "科技动�?),
        Channel("19", "数码产品"),
        Channel("20", "javascript"),
        Channel("21", "python"),
        Channel("22", "js"),
        Channel("23", "设计"),
        Channel("24", "软件测试")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 设置布局（对应act_channel.xml�?        setContentView(R.layout.act_channel)

        // 初始化控�?        initView()
        // 加载频道数据
        fetchChannelsFromApi()
        // 设置编辑按钮点击事件
        setEditButtonListener()
    }

    // 初始化控�?    private fun initView() {
        tvEdit = findViewById(R.id.tv_edit)
        flowMyChannels = findViewById(R.id.flow_my_channels)
        flowOptionalChannels = findViewById(R.id.flow_optional_channels)
    }

    // 从API获取频道数据
    private fun fetchChannelsFromApi() {
        lifecycleScope.launch {
            try {
                // 检查是否有从HomeFragment传递过来的频道数据
                val currentChannels = intent.getStringArrayListExtra("current_channels")
                
                if (currentChannels != null && currentChannels.isNotEmpty()) {
                    // 使用传递过来的频道数据
                    myChannelList.clear()
                    optionalChannelList.clear()
                    
                    // 默认推荐频道始终在我的频道中
                    myChannelList.add(defaultChannel)
                    
                    // 添加其他频道到我的频�?                    val myChannelNames = currentChannels.toMutableSet()
                    myChannelNames.remove(defaultChannel.name) // 避免重复添加推荐频道
                    myChannelNames.forEach { myChannelList.add(Channel(it.hashCode().toString(), it)) }
                    
                    // 从所有频道中找出不在当前频道列表中的频道，作为可选频�?                    val optionalChannels = allChannels.filter { !myChannelNames.contains(it.name) }
                    optionalChannelList.addAll(optionalChannels)
                    
                    // 加载频道数据到UI
                    loadMyChannels()
                    loadOptionalChannels()
                    return@launch
                }
                
                // 调用API获取频道列表
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.channelApi.getChannels()
                }

                // 处理响应数据
                val channels = response.data.channels
                if (channels.isNotEmpty()) {
                    // 清空原有列表
                    myChannelList.clear()
                    optionalChannelList.clear()
                    
                    // 默认推荐频道始终在我的频道中
                    myChannelList.add(defaultChannel)
                    
                    // 添加API返回的频道到我的频道
                    val apiChannelNames = channels.map { it.name }.toSet()
                    channels.filter { it.id != defaultChannel.id }
                        .forEach { myChannelList.add(it) }
                    
                    // 从所有频道中找出不在API返回列表中的频道，作为可选频�?                    val optionalChannels = allChannels.filter { !apiChannelNames.contains(it.name) }
                    optionalChannelList.addAll(optionalChannels)
                    
                    // 加载频道数据到UI
                    loadMyChannels()
                    loadOptionalChannels()
                } else {
                    Toast.makeText(this@ChannelActivity, "没有获取到频道数�?, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ChannelActivity, "获取频道数据失败: ${e.message}", Toast.LENGTH_SHORT).show()
                
                // 加载失败时使用默认数�?                loadDefaultChannels()
            }
        }
    }

    // 加载默认频道数据（API调用失败时使用）
    private fun loadDefaultChannels() {
        myChannelList.clear()
        optionalChannelList.clear()
        
        // 默认频道
        myChannelList.add(Channel("0", "推荐"))
        myChannelList.add(Channel("1", "热点"))
        myChannelList.add(Channel("2", "视频"))
        myChannelList.add(Channel("3", "财经"))
        myChannelList.add(Channel("4", "科技"))
        myChannelList.add(Channel("5", "体育"))
        
        // 可选频�?        optionalChannelList.add(Channel("6", "娱乐"))
        optionalChannelList.add(Channel("7", "汽车"))
        optionalChannelList.add(Channel("8", "军事"))
        optionalChannelList.add(Channel("9", "教育"))
        optionalChannelList.add(Channel("10", "健康"))
        optionalChannelList.add(Channel("11", "文化"))
        optionalChannelList.add(Channel("12", "旅游"))
        optionalChannelList.add(Channel("13", "美食"))
        optionalChannelList.add(Channel("14", "游戏"))
        
        // 加载频道数据到UI
        loadMyChannels()
        loadOptionalChannels()
    }

    /**
     * 设置编辑按钮点击事件（切换编�?完成模式�?     */
    private fun setEditButtonListener() {
        tvEdit.setOnClickListener {
            isEditMode = !isEditMode
            // 更新按钮文字
            tvEdit.text = if (isEditMode) "完成" else "编辑"
            // 刷新我的频道UI（编辑模式显示删除标识，非编辑模式隐藏）
            refreshMyChannelsEditMode()
        }
    }

    /**
     * 加载"我的频道"数据
     */
    private fun loadMyChannels() {
        flowMyChannels.removeAllViews() // 清空原有视图
        myChannelList.forEach { channel ->
            // 创建频道标签
            val channelTag = createChannelTag(channel, true)
            // 添加到流式布局
            flowMyChannels.addView(channelTag)
        }
    }

    /**
     * 加载"可选频�?数据
     */
    private fun loadOptionalChannels() {
        flowOptionalChannels.removeAllViews() // 清空原有视图
        optionalChannelList.forEach { channel ->
            // 创建频道标签
            val channelTag = createChannelTag(channel, false)
            // 添加到流式布局
            flowOptionalChannels.addView(channelTag)
        }
    }

    /**
     * 创建频道标签TextView
     * @param channel 频道对象
     * @param isMyChannel 是否�?我的频道"（区分样�?交互�?     */
    private fun createChannelTag(channel: Channel, isMyChannel: Boolean): TextView {
        val textView = TextView(this)
        // 设置布局参数（适配FlexboxLayout�?        val layoutParams = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            dp2px(32) // 高度32dp，和编辑按钮高度一�?        )
        textView.layoutParams = layoutParams

        // 基础样式
        textView.text = if (isMyChannel) channel.name else "+${channel.name}"
        textView.textSize = 14f
        textView.gravity = Gravity.CENTER
        textView.setPadding(dp2px(16), 0, dp2px(16), 0) // 左右内边�?6dp
        textView.isClickable = true

        // 区分"我的频道"�?可选频�?样式
        if (isMyChannel) {
            if (channel.id == defaultChannel.id) {
                // 推荐频道样式：橙色背�?白色文字
                textView.setBackgroundResource(R.drawable.bg_my_channel_recommend)
                textView.setTextColor(resources.getColor(R.color.white, null))
            } else {
                // 其他我的频道样式：白色背�?橙色边框
                textView.setBackgroundResource(R.drawable.bg_my_channel_tag)
                textView.setTextColor(resources.getColor(R.color.color_333333, null))
            }
        } else {
            // 可选频道样式：浅灰色背�?灰色文字
            textView.setBackgroundResource(R.drawable.bg_optional_channel_tag)
            textView.setTextColor(resources.getColor(R.color.default_gray, null))
        }

        // 设置点击事件
        setChannelTagClickListener(textView, channel, isMyChannel)

        return textView
    }

    /**
     * 设置频道标签点击事件
     */
    private fun setChannelTagClickListener(
        tagView: TextView,
        channel: Channel,
        isMyChannel: Boolean
    ) {
        tagView.setOnClickListener {
            if (isMyChannel) {
                // 我的频道点击逻辑
                if (isEditMode) {
                    // 编辑模式：移除该频道（推荐频道不可删除）
                    if (channel.id != defaultChannel.id) {
                        removeMyChannel(channel)
                    }
                } else {
                    // 非编辑模式：进入频道页面
                    enterChannelPage(channel)
                }
            } else {
                // 可选频道点击逻辑：添加到我的频道
                addToMyChannel(channel)
            }
        }
    }

    /**
     * 刷新我的频道编辑模式UI（显�?隐藏删除逻辑�?     * 注：可扩展为添加删除图标，此处简化为点击删除
     */
    private fun refreshMyChannelsEditMode() {
        for (i in 0 until flowMyChannels.childCount) {
            val tagView = flowMyChannels.getChildAt(i) as TextView
            val channelName = tagView.text.toString()
            
            // 找到对应的频道对�?            val channel = myChannelList.find { it.name == channelName } ?: continue
            
            // 重新设置点击事件（切换编�?非编辑逻辑�?            setChannelTagClickListener(tagView, channel, true)

            // 编辑模式下修改样式提�?            if (channel.id == defaultChannel.id) {
                // 推荐频道保持橙色背景+白色文字
                tagView.setBackgroundResource(R.drawable.bg_my_channel_recommend)
                tagView.setTextColor(resources.getColor(R.color.white, null))
            } else if (isEditMode) {
                // 编辑模式下其他频道使用编辑样�?                tagView.setBackgroundResource(R.drawable.bg_my_channel_tag_edit)
                tagView.setTextColor(resources.getColor(R.color.color_333333, null))
            } else {
                // 非编辑模式下其他频道使用普通样�?                tagView.setBackgroundResource(R.drawable.bg_my_channel_tag)
                tagView.setTextColor(resources.getColor(R.color.color_333333, null))
            }
        }
    }

    /**
     * 进入频道详情�?     */
    private fun enterChannelPage(channel: Channel) {
        // 返回结果给HomeFragment，包括选中的频道和更新后的频道列表
        val intent = Intent()
        intent.putExtra("selected_channel", channel.name)
        intent.putStringArrayListExtra("new_channels", ArrayList(myChannelList.map { it.name }))
        setResult(RESULT_OK, intent)
        finish()
    }

    /**
     * 添加频道�?我的频道"
     */
    private fun addToMyChannel(channel: Channel) {
        if (!myChannelList.contains(channel)) {
            myChannelList.add(channel)
            optionalChannelList.remove(channel)
            // 刷新UI
            loadMyChannels()
            loadOptionalChannels()
            Toast.makeText(this, "已添加[${channel.name}]到我的频�?, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * �?我的频道"移除
     */
    private fun removeMyChannel(channel: Channel) {
        if (myChannelList.contains(channel) && myChannelList.size > 1) { // 保留至少1个频�?            myChannelList.remove(channel)
            optionalChannelList.add(channel)
            // 刷新UI
            loadMyChannels()
            loadOptionalChannels()
            Toast.makeText(this, "已移除[${channel.name}]从我的频�?, Toast.LENGTH_SHORT).show()
        } else if (myChannelList.size <= 1) {
            Toast.makeText(this, "至少保留一个频�?, Toast.LENGTH_SHORT).show()
        }
    }

    // 完成编辑，返回结果给HomeFragment
    override fun onBackPressed() {
        // 返回更新后的频道列表
        val intent = Intent()
        intent.putStringArrayListExtra("new_channels", ArrayList(myChannelList.map { it.name }))
        setResult(RESULT_OK, intent)
        super.onBackPressed()
    }

    /**
     * dp转px（适配不同屏幕�?     */
    private fun dp2px(dpValue: Int): Int {
        val scale = resources.displayMetrics.density
        return (dpValue * scale + 0.5f).toInt()
    }
}
