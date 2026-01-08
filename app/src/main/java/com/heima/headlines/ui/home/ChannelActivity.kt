package com.heima.headlines.ui.home

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.flexbox.FlexboxLayout
import com.google.android.flexbox.FlexboxLayout.LayoutParams
import com.heima.headlines.R

class ChannelActivity : AppCompatActivity() {
    // 控件声明
    private lateinit var tvEdit: Button
    private lateinit var flowMyChannels: FlexboxLayout
    private lateinit var flowOptionalChannels: FlexboxLayout

    // 编辑模式标记
    private var isEditMode = false
    // 示例数据（实际需替换为接口返回/本地存储数据）
    private val myChannelList = mutableListOf("推荐", "热点", "视频", "财经", "科技", "体育")
    private val optionalChannelList = mutableListOf("娱乐", "汽车", "军事", "教育", "健康", "文化", "旅游", "美食", "游戏")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 设置布局（对应act_channel.xml）
        setContentView(R.layout.act_channel)

        // 初始化控件
        initView()
        // 加载频道数据
        loadMyChannels()
        loadOptionalChannels()
        // 设置编辑按钮点击事件
        setEditButtonListener()
    }

    // 初始化控件
    private fun initView() {
        tvEdit = findViewById(R.id.tv_edit)
        flowMyChannels = findViewById(R.id.flow_my_channels)
        flowOptionalChannels = findViewById(R.id.flow_optional_channels)
    }

    /**
     * 设置编辑按钮点击事件（切换编辑/完成模式）
     */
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
        myChannelList.forEach { channelName ->
            // 创建频道标签
            val channelTag = createChannelTag(channelName, true)
            // 添加到流式布局
            flowMyChannels.addView(channelTag)
        }
    }

    /**
     * 加载"可选频道"数据
     */
    private fun loadOptionalChannels() {
        flowOptionalChannels.removeAllViews() // 清空原有视图
        optionalChannelList.forEach { channelName ->
            // 创建频道标签
            val channelTag = createChannelTag(channelName, false)
            // 添加到流式布局
            flowOptionalChannels.addView(channelTag)
        }
    }

    /**
     * 创建频道标签TextView
     * @param channelName 频道名称
     * @param isMyChannel 是否是"我的频道"（区分样式/交互）
     */
    private fun createChannelTag(channelName: String, isMyChannel: Boolean): TextView {
        val textView = TextView(this)
        // 设置布局参数（适配FlexboxLayout）
        val layoutParams = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            dp2px(32) // 高度32dp，和编辑按钮高度一致
        )
        textView.layoutParams = layoutParams

        // 基础样式
        textView.text = channelName
        textView.textSize = 14f
        textView.gravity = Gravity.CENTER
        textView.setPadding(dp2px(16), 0, dp2px(16), 0) // 左右内边距16dp
        textView.isClickable = true

        // 区分"我的频道"和"可选频道"样式
        if (isMyChannel) {
            // 我的频道样式：白色背景+橙色边框
            textView.setBackgroundResource(R.drawable.bg_my_channel_tag)
            textView.setTextColor(resources.getColor(R.color.color_333333, null))
        } else {
            // 可选频道样式：浅灰色背景+灰色文字
            textView.setBackgroundResource(R.drawable.bg_optional_channel_tag)
            textView.setTextColor(resources.getColor(R.color.default_gray, null))
        }

        // 设置点击事件
        setChannelTagClickListener(textView, channelName, isMyChannel)

        return textView
    }

    /**
     * 设置频道标签点击事件
     */
    private fun setChannelTagClickListener(
        tagView: TextView,
        channelName: String,
        isMyChannel: Boolean
    ) {
        tagView.setOnClickListener {
            if (isMyChannel) {
                // 我的频道点击逻辑
                if (isEditMode) {
                    // 编辑模式：移除该频道
                    removeMyChannel(channelName)
                } else {
                    // 非编辑模式：进入频道页面
                    enterChannelPage(channelName)
                }
            } else {
                // 可选频道点击逻辑：添加到我的频道
                addToMyChannel(channelName)
            }
        }
    }

    /**
     * 刷新我的频道编辑模式UI（显示/隐藏删除逻辑）
     * 注：可扩展为添加删除图标，此处简化为点击删除
     */
    private fun refreshMyChannelsEditMode() {
        for (i in 0 until flowMyChannels.childCount) {
            val tagView = flowMyChannels.getChildAt(i) as TextView
            val channelName = tagView.text.toString()
            // 重新设置点击事件（切换编辑/非编辑逻辑）
            setChannelTagClickListener(tagView, channelName, true)

            // 编辑模式下修改样式提示（可选：比如添加删除标识）
            if (isEditMode) {
                tagView.setBackgroundResource(R.drawable.bg_my_channel_tag_edit)
            } else {
                tagView.setBackgroundResource(R.drawable.bg_my_channel_tag)
            }
        }
    }

    /**
     * 进入频道详情页
     */
    private fun enterChannelPage(channelName: String) {
        Toast.makeText(this, "进入[$channelName]频道", Toast.LENGTH_SHORT).show()
        // 实际业务逻辑：跳转到对应频道页面
    }

    /**
     * 添加频道到"我的频道"
     */
    private fun addToMyChannel(channelName: String) {
        if (!myChannelList.contains(channelName)) {
            myChannelList.add(channelName)
            optionalChannelList.remove(channelName)
            // 刷新UI
            loadMyChannels()
            loadOptionalChannels()
            Toast.makeText(this, "已添加[$channelName]到我的频道", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 从"我的频道"移除
     */
    private fun removeMyChannel(channelName: String) {
        if (myChannelList.contains(channelName) && myChannelList.size > 1) { // 保留至少1个频道
            myChannelList.remove(channelName)
            optionalChannelList.add(channelName)
            // 刷新UI
            loadMyChannels()
            loadOptionalChannels()
            Toast.makeText(this, "已移除[$channelName]从我的频道", Toast.LENGTH_SHORT).show()
        } else if (myChannelList.size <= 1) {
            Toast.makeText(this, "至少保留一个频道", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * dp转px（适配不同屏幕）
     */
    private fun dp2px(dpValue: Int): Int {
        val scale = resources.displayMetrics.density
        return (dpValue * scale + 0.5f).toInt()
    }
}