package com.heima.headlines.ui.me

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.heima.headlines.R
import com.heima.headlines.databinding.ActUserInfoBinding
import com.heima.headlines.databinding.LayoutBirthdayBottomSheetBinding
import com.heima.headlines.databinding.LayoutGenderBottomSheetBinding
import com.heima.headlines.ui.login.LoginActivity

class UserInfoActivity : AppCompatActivity() {

    private lateinit var binding: ActUserInfoBinding

    companion object {
        const val EXTRA_NICKNAME = "nickname"
        const val EXTRA_AVATAR = "avatar"
        const val EXTRA_INTRO = "intro"
        const val EXTRA_GENDER = "gender"
        const val EXTRA_BIRTHDAY = "birthday"
        const val RESULT_NICKNAME = "new_nickname"
        const val RESULT_INTRO = "new_intro"

        const val EXTRA_CURRENT_NICKNAME = "current_nickname"
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 初始化ViewBinding
        binding = ActUserInfoBinding.inflate(layoutInflater)

        setContentView(binding.root)

        initViews()

        receiveData()

        bindEvents()
    }

    private fun initViews(){

    }

    // 接收上一个页面（MeFragment）传递的数据并展示
    private fun receiveData(){
        intent?.run {
            val nickname = getStringExtra(EXTRA_NICKNAME) ?: "未填写"
            val avatarRes = getIntExtra(EXTRA_AVATAR, R.mipmap.ic_avatar)
            val intro = getStringExtra(EXTRA_INTRO) ?: "未填写"
            val gender = getStringExtra(EXTRA_GENDER) ?: "未知"
            val birthday = getStringExtra(EXTRA_BIRTHDAY) ?: "未选择"

            binding.tvNickname.text = nickname
            binding.etIntro.setText(intro)
            binding.tvGender.text = gender
            binding.tvBirthday.text = birthday
            binding.ivAvatarImg.setImageResource(avatarRes)
        }
    }

    // 绑定所有视图事件
    private fun bindEvents(){
        // 返回按钮事件
        binding.ivBack.setOnClickListener {
            finish()
        }

        // 注册用于接收昵称编辑结果的回调
        val nicknameEditLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
            if (result.resultCode == Activity.RESULT_OK){
                // 获取新昵称并更新页面显示
                val newNickname = result.data?.getStringExtra(RESULT_NICKNAME)
                newNickname?.let {
                    binding.tvNickname.text = it
                }
            }
        }

        // 昵称区域点击事件
        binding.llNickname.setOnClickListener {
            val intent = Intent(this, EditNicknameActivity::class.java)
            // 传递当前昵称
            intent.putExtra(EXTRA_CURRENT_NICKNAME,binding.tvNickname.text.toString())
            nicknameEditLauncher.launch(intent)
        }


        // 添加简介编辑跳转逻辑
        val introEditLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
            if (result.resultCode == Activity.RESULT_OK){
                val newIntro = result.data?.getStringExtra(EditIntroActivity.RESULT_INTRO)
                newIntro?.let {
                    binding.etIntro.setText(it)
                }
            }
        }

        // 简介区域点击事件
        binding.llIntro.setOnClickListener {
            val intent = Intent(this, EditIntroActivity::class.java)
            intent.putExtra(EditIntroActivity.EXTRA_CURRENT_INTRO, binding.etIntro.text.toString())
            introEditLauncher.launch(intent)
        }

        // 性别区域点击事件
        binding.llGender.setOnClickListener {
            showGenderBottomSheetDialog()
        }

        // 生日区域点击事件
        binding.llBirthday.setOnClickListener {
            showBirthdayBottomSheetDialog()
        }

        // 保存按钮事件
        binding.btnSave.setOnClickListener {
            val newNickname = binding.tvNickname.text.toString().trim()
            val newIntro = binding.etIntro.text.toString().trim()


            // 返回修改后的信息
            val resultIntent = Intent().apply {
                putExtra(RESULT_NICKNAME, newNickname)
                putExtra(RESULT_INTRO, newIntro)
            }

            setResult(Activity.RESULT_OK, resultIntent)
            Toast.makeText(this,"信息保存成功", Toast.LENGTH_SHORT).show()
            finish()
        }

        // 注销登录事件
        binding.btnLogout.setOnClickListener {
            // 清除所有关联的Activity，确保退出干净
            finishAffinity()
            // 启动登录页并清除历史任务栈，避免返回
            val loginIntent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(loginIntent)
        }
    }

    // 显示性别选择对话框
    private fun showGenderBottomSheetDialog() {
        // 1. 创建BottomSheetDialog（可选自定义圆角样式）
        val bottomSheetDialog = BottomSheetDialog(this)

        // 2. 绑定简洁布局
        val genderBinding = LayoutGenderBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(genderBinding.root)

        // 3. 处理“男”选项点击
        genderBinding.tvMale.setOnClickListener {
            binding.tvGender.text = "男"
            bottomSheetDialog.dismiss()
        }

        // 4. 处理“女”选项点击
        genderBinding.tvFemale.setOnClickListener {
            binding.tvGender.text = "女"
            bottomSheetDialog.dismiss()
        }

        // 5. 处理“取消”按钮点击
        genderBinding.tvCancel.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        // 6. 显示弹窗
        bottomSheetDialog.show()
    }

    // 显示生日选择对话框
    private fun showBirthdayBottomSheetDialog(){
        // 1. 创建底部弹窗
        val bottomSheetDialog = BottomSheetDialog(this)

        val birthdayBinding = LayoutBirthdayBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(birthdayBinding.root)

        // 2. 初始化年份滚轮（比如设置1900-2025年）
        val currentYear = 2025
        val yearRange = 1900..currentYear
        birthdayBinding.npYear.minValue = yearRange.first
        birthdayBinding.npYear.maxValue = yearRange.last
        birthdayBinding.npYear.value = currentYear // 默认选中当前年

        // 3. 初始化月份滚轮（1-12月）
        birthdayBinding.npMonth.minValue = 1
        birthdayBinding.npMonth.maxValue = 12
        birthdayBinding.npMonth.value = 12 // 默认选中当前月

        // 4. 初始化日期滚轮（根据年月动态调整天数，这里先默认31天，后续可优化联动）
        birthdayBinding.npDay.minValue = 1
        birthdayBinding.npDay.maxValue = 31
        birthdayBinding.npDay.value = 1 // 默认选中当前日

        // ========== 在这里添加年月联动的监听器 ==========
        // 监听年份变化，更新日期范围
        birthdayBinding.npYear.setOnValueChangedListener { _, _, _ ->
            updateDayRange(birthdayBinding.npYear, birthdayBinding.npMonth, birthdayBinding.npDay)
        }

        // 监听月份变化，更新日期范围
        birthdayBinding.npMonth.setOnValueChangedListener { _, _, _ ->
            updateDayRange(birthdayBinding.npYear, birthdayBinding.npMonth, birthdayBinding.npDay)
        }

        // 初始化时也调用一次（确保默认年月对应的天数正确，比如默认选2月时，天数自动变成28/29）
        updateDayRange(birthdayBinding.npYear, birthdayBinding.npMonth, birthdayBinding.npDay)
        // ==============================================


        // 5. 确认按钮：获取选择的年/月/日，更新页面
        birthdayBinding.tvConfirm.setOnClickListener {
            val selectedYear = birthdayBinding.npYear.value
            val selectedMonth = birthdayBinding.npMonth.value
            val selectedDay = birthdayBinding.npDay.value
            // 示例：更新个人信息页面的生日显示
            binding.tvBirthday.text = "$selectedYear-$selectedMonth-$selectedDay"
            bottomSheetDialog.dismiss()
        }

        // 6. 取消按钮：关闭弹窗
        birthdayBinding.tvCancel.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    // 监听年/月变化，更新日期的最大天数
    private fun updateDayRange(yearPicker: NumberPicker, monthPicker: NumberPicker, dayPicker: NumberPicker) {
        val year = yearPicker.value
        val month = monthPicker.value
        // 获取当前年月的最大天数
        val maxDay = when (month) {
            2 -> if (isLeapYear(year)) 29 else 28
            4,6,9,11 -> 30
            else -> 31
        }
        dayPicker.maxValue = maxDay
        // 避免日期超过新的最大天数
        if (dayPicker.value > maxDay) {
            dayPicker.value = maxDay
        }
    }

    // 判断闰年
    private fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }
}