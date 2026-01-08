package com.heima.headlines

import android.util.SparseArray
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.heima.headlines.ui.home.HomeFragment
import com.heima.headlines.ui.me.MeFragment
import com.heima.headlines.ui.qa.QaFragment
import com.heima.headlines.ui.video.VideoFragment


class ViewPagerAdapter(fragmentActivity: FragmentActivity)
    : FragmentStateAdapter(fragmentActivity) {

    // 使用SparseArray缓存已创建的Fragment实例，key为position，value为Fragment
    private val fragmentCache = SparseArray<Fragment>()

    // 根据位置创建或获取对应的Fragment实例
    override fun createFragment(position: Int): Fragment {
        // 首先尝试从缓存中获取Fragment
        val cachedFragment = fragmentCache.get(position)
        return if (cachedFragment != null) {
            // 如果缓存中存在，直接返回缓存的Fragment
            cachedFragment
        } else {
            // 如果缓存中不存在，则根据position创建新的Fragment实例
            val newFragment = when (position) {
                0 -> HomeFragment()
                1 -> QaFragment()
                2 -> VideoFragment()
                3 -> MeFragment()
                else -> throw IllegalArgumentException("Invalid position: $position") // 非法position抛出异常
            }
            // 将新创建的Fragment放入缓存中
            fragmentCache.put(position, newFragment)
            // 返回新创建的Fragment实例
            newFragment
        }
    }

    // 返回页面总数，这里固定为4个页面
    override fun getItemCount(): Int {
        return 4
    }

}