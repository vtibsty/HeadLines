package com.heima.headlines.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import com.heima.headlines.R
import com.heima.headlines.databinding.FragmentHomeBinding

class HomeFragment : Fragment(){
    // 绑定布局（视图绑定，替代findViewById）
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // 初始频道列表
    private val initChannelList = mutableListOf(
        "推荐", "html", "开发者资讯", "c++", "css", "数据库", "产品"
    )
    private lateinit var channelAdapter: ChannelBarAdapter
    private var selectedChannel = "推荐" // 默认选中“推荐”

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 1. 初始化横向频道栏
        initChannelBar()
        // 2. 初始化内容列表（默认加载推荐频道）
        loadContent(selectedChannel)
        // 3. 绑定编辑频道按钮事件
        bindEditChannelBtn()
    }

    // 初始化横向滚动频道栏
    private fun initChannelBar() {
        channelAdapter = ChannelBarAdapter(
            channelList = initChannelList,
            selectedPos = 0,
            onChannelClick = { channel ->
                selectedChannel = channel
                loadContent(channel) // 点击频道加载对应内容
            }
        )

        binding.rvChannelBar.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = channelAdapter
            overScrollMode = View.OVER_SCROLL_NEVER // 移除过度滚动效果
        }
    }

    // 加载对应频道的内容（实际项目替换为接口请求）
    private fun loadContent(channel: String) {
        // 模拟不同频道的内容数据
        val contentData = when (channel) {
            "推荐" -> listOf("测试gai", "无图", "44", "666333", "测试修改")
            "html" -> listOf("HTML入门教程", "CSS布局技巧", "JS与HTML交互", "HTML5新特性")
            "开发者资讯" -> listOf("2026安卓新特性", "Kotlin 2.0更新", "Jetpack Compose实战")
            else -> listOf("${channel}频道内容1", "${channel}频道内容2", "${channel}频道内容3")
        }

        // 设置内容列表适配器
        binding.rvContent.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = ContentAdapter().apply { submitList(contentData) }
        }
    }

    // 绑定编辑频道按钮：跳转到频道管理页面
    private fun bindEditChannelBtn() {
        binding.btnEditChannel.setOnClickListener {
            // 跳转到频道管理页（ChannelActivity需自己实现，或替换为你的编辑页）
            val intent = Intent(activity, ChannelActivity::class.java)
            intent.putStringArrayListExtra("current_channels", ArrayList(initChannelList))
            startActivityForResult(intent, 100)
        }
    }

    // 接收频道管理页返回的结果，更新频道栏
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == android.app.Activity.RESULT_OK) {
            val newChannels = data?.getStringArrayListExtra("new_channels") ?: return
            initChannelList.clear()
            initChannelList.addAll(newChannels)
            channelAdapter.updateChannels(newChannels)
            loadContent(newChannels.firstOrNull() ?: "推荐") // 加载第一个频道内容
        }
    }

    // 释放绑定，避免内存泄漏
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}