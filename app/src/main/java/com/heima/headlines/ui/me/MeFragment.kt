package com.heima.headlines.ui.me

import android.app.Activity
import android.content.Intent
import android.content.pm.LauncherUserInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.heima.headlines.R
import com.heima.headlines.databinding.FragmentMineBinding
import com.heima.headlines.storage.SPUtils
import com.heima.headlines.ui.login.LoginActivity
import com.heima.headlines.ui.me.UserInfoActivity
import org.w3c.dom.Text

class MeFragment : Fragment() {

    private lateinit var binding: FragmentMineBinding

    // 个人信息页面回调
    private val userInfoLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ){ result ->
        if (result.resultCode == Activity.RESULT_OK){
            val newNickname = result.data?.getStringExtra("new_nickname")
            newNickname?.let{
                binding.tvNickname.text = newNickname
                SPUtils.saveNickname(requireContext(), newNickname)  // 保存昵称
            }
        }
    }

    // 登录页面回调（登录后刷新UI）
    private val loginLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            updateUserInfo()  // 刷新用户信息
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initListener()

        // 初始化用户信息
        updateUserInfo()

        // 进入"我的"模块时检查登录状态
        checkLoginStatus()

    }

    // 检查登录状态，未登录则跳转登录页
    private fun checkLoginStatus() {
        if (!isLogin()){
            // 未登录：跳转到登录页
            loginLauncher.launch(Intent(context, LoginActivity::class.java))
        }
    }

    private fun initListener(){
        // 个人信息入口点击事件
        binding.tvPersonalInfo.setOnClickListener {
            if (!isLogin()) {
                // 未登录：跳转到登录页
                loginLauncher.launch(Intent(context, LoginActivity::class.java))
            } else {
                launchUserInfoActivity()
            }
        }
    }

    // 提取跳转个人信息页逻辑
    private fun launchUserInfoActivity() {
        val intent = Intent(activity, UserInfoActivity::class.java).apply {
            putExtra("nickname", binding.tvNickname.text.toString())
            putExtra("avatar", R.mipmap.ic_avatar)
            putExtra("gender", "男")
            putExtra("birthday", "2021-05-04")
            putExtra("intro", "未填写")
        }
        userInfoLauncher.launch(intent)
    }

    // 统一判断登录状态
    private fun isLogin() = SPUtils.isLogin(requireContext())

    //根据登录状态更新UI
    private fun updateUserInfo() {
        val phone = SPUtils.getPhone(requireContext())
        val nickname = SPUtils.getNickname(requireContext()).ifEmpty {
            phone.ifEmpty { "请登录" }  // 未登录显示"请登录"
        }
        binding.tvNickname.text = nickname
    }
}