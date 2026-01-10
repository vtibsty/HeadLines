package com.heima.headlines.ui.home

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment

import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.heima.headlines.R
import com.heima.headlines.apis.ChannelApi
import com.heima.headlines.bean.Channel
import com.heima.headlines.databinding.FragmentHomeBinding
import com.heima.headlines.storage.SPUtils
import com.heima.headlines.ui.login.LoginActivity
import com.heima.headlines.ui.search.SearchActivity
import com.heima.headlines.utils.RetrofitClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HomeFragment : Fragment(){
    // 绑定布局（视图绑定，替代findViewById）
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // 频道列表
    private val channelList = mutableListOf<String>()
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
        // 1. 从接口获取频道数据并初始化横向频道栏
        fetchChannelsFromApi()
        // 2. 绑定编辑频道按钮事件（暂时保留，后续可移除）
        bindEditChannelBtn()
        // 3. 绑定搜索按钮事件
        bindSearchBtn()
        // 4. 绑定菜单按钮事件
        bindMenuBtn()
    }

    // 从接口获取频道数据
    private fun fetchChannelsFromApi() {
        lifecycleScope.launch {
            try {
                // 检查登录状态
                if (!SPUtils.isLogin(requireContext())) {
                    // 未登录，先跳转到登录页面，并等待登录结果
                    val intent = Intent(activity, LoginActivity::class.java)
                    startActivityForResult(intent, 100)
                    return@launch
                }

                // 显示加载状态
                binding.progressBar.visibility = View.VISIBLE
                binding.rvChannelBar.visibility = View.GONE

                // 调用API获取频道列表
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.channelApi.getChannels()
                }

                // 处理响应数据
                val channels = response.data.channels
                if (channels.isNotEmpty()) {
                    // 清空原有列表
                    channelList.clear()
                    // 添加频道名称到列表
                    channelList.addAll(channels.map { it.name })
                    
                    // 初始化频道栏
                    initChannelBar()
                    // 加载默认选中频道的内容
                    selectedChannel = channelList.first()
                    loadContent(selectedChannel)
                } else {
                    Toast.makeText(requireContext(), "没有获取到频道数据", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "获取频道数据失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                // 隐藏加载状态
                binding.progressBar.visibility = View.GONE
                binding.rvChannelBar.visibility = View.VISIBLE
            }
        }
    }

    // 绑定搜索按钮：跳转到搜索页面
    private fun bindSearchBtn() {
        binding.ivSearch.setOnClickListener {
            val intent = Intent(activity, SearchActivity::class.java)
            startActivity(intent)
        }
    }

    // 绑定菜单按钮：直接进入频道编辑界面
    private fun bindMenuBtn() {
        binding.ivMenu.setOnClickListener {
            // 点击菜单按钮直接跳转到频道管理页面
            val intent = Intent(activity, ChannelActivity::class.java)
            intent.putStringArrayListExtra("current_channels", ArrayList(channelList))
            startActivityForResult(intent, 100)
        }
    }

    // 初始化横向滚动频道栏
    private fun initChannelBar() {
        channelAdapter = ChannelBarAdapter(
            channelList = channelList,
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
            intent.putStringArrayListExtra("current_channels", ArrayList(channelList))
            startActivityForResult(intent, 100)
        }
    }

    // 接收频道管理页返回的结果，更新频道栏
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            100 -> {
                if (resultCode == android.app.Activity.RESULT_OK) {
                    // 检查是否有频道数据返回
                    val newChannels = data?.getStringArrayListExtra("new_channels")
                    if (newChannels != null) {
                        // 更新频道列表
                        channelList.clear()
                        channelList.addAll(newChannels)
                        channelAdapter.updateChannels(newChannels)
                        
                        // 如果返回了选中的频道，则加载该频道的内容，否则加载第一个频道
                        val selectedChannel = data.getStringExtra("selected_channel")
                        if (selectedChannel != null && newChannels.contains(selectedChannel)) {
                            loadContent(selectedChannel)
                        } else {
                            loadContent(newChannels.firstOrNull() ?: "推荐")
                        }
                    } else {
                        // 登录成功后，重新加载频道数据
                        fetchChannelsFromApi()
                    }
                }
            }
        }
    }

    // 释放绑定，避免内存泄漏
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}