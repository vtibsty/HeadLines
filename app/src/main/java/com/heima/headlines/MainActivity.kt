package com.heima.headlines


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.heima.headlines.databinding.AcMainBinding
import com.heima.headlines.ui.home.HomeFragment
import com.heima.headlines.ui.me.MeFragment
import com.heima.headlines.ui.qa.QaFragment
import com.heima.headlines.ui.video.VideoFragment

class MainActivity : AppCompatActivity(){
    private lateinit var binding: AcMainBinding
    private lateinit var adapter: ViewPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AcMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化ViewPager2适配器
        adapter = ViewPagerAdapter(this)
        binding.vpMain.adapter = adapter

        // 设置初始页面为首页（HomeFragment）
        binding.vpMain.currentItem = 0

        // 设置底部导航栏点击事件
        setBottomNavigation()
    }

    private fun setBottomNavigation() {
        // 设置底部导航栏点击事件
        binding.llBottomNavigation.navHome.setOnClickListener {
            binding.vpMain.currentItem = 0
            updateNavigationBar(0)
        }
        binding.llBottomNavigation.navQa.setOnClickListener {
            binding.vpMain.currentItem = 1
            updateNavigationBar(1)
        }
        binding.llBottomNavigation.navVideo.setOnClickListener {
            binding.vpMain.currentItem = 2
            updateNavigationBar(2)
        }
        binding.llBottomNavigation.navProfile.setOnClickListener {
            binding.vpMain.currentItem = 3
            updateNavigationBar(3)
        }

        // 初始化状态
        updateNavigationBar(0)
    }

    private fun updateNavigationBar(position: Int) {
        // 重置所有导航项的颜色
        val colorBlack = getColor(R.color.black)
        val colorPrimary = getColor(R.color.colorPrimary)

        binding.llBottomNavigation.apply {
            tvHome.setTextColor(if (position == 0) colorPrimary else colorBlack)
            tvQa.setTextColor(if (position == 1) colorPrimary else colorBlack)
            tvVideo.setTextColor(if (position == 2) colorPrimary else colorBlack)
            tvProfile.setTextColor(if (position == 3) colorPrimary else colorBlack)

            imgHome.setColorFilter(if (position == 0) colorPrimary else colorBlack)
            imgQa.setColorFilter(if (position == 1) colorPrimary else colorBlack)
            imgVideo.setColorFilter(if (position == 2) colorPrimary else colorBlack)
            imgProfile.setColorFilter(if (position == 3) colorPrimary else colorBlack)
        }
    }
}