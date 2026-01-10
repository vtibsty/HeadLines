package com.heima.headlines.ui.login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.heima.headlines.MainActivity
import com.heima.headlines.R
import com.heima.headlines.databinding.AcLoginBinding
import com.heima.headlines.storage.SPUtils

class LoginActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: AcLoginBinding

    // 倒计时计时器
    private lateinit var countDownTimer: CountDownTimer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 初始化ViewBinding
        binding = AcLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化事件
        initView()
    }

    private fun initView(){
        // 绑定点击事件
        binding.tvSendCode.setOnClickListener(this)
        binding.tvLogin.setOnClickListener(this)

        initPhoneTextWatcher() // 提取手机号监听逻辑

    }

    // 提取手机号格式化监听
    private fun initPhoneTextWatcher() {
        binding.etPhone.addTextChangedListener(object : TextWatcher{
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isFormatting) return
                isFormatting = true

                val original = s?.toString()?.replace(" ", "") ?: ""
                val formatted = formatPhoneNumber(original) // 提取格式化逻辑

                binding.etPhone.setText(formatted)
                binding.etPhone.setSelection(formatted.length.coerceAtMost(13))

                isFormatting = false
            }
        })
    }

    // 提取手机号格式化方法
    private fun formatPhoneNumber(original: String): String {
        return buildString {
            for (i in original.indices) {
                append(original[i])
                if (i == 2 || i == 6) {
                    append(" ")
                }
            }
        }
    }


    override fun onClick(v: View) {
        when (v.id) {
            binding.tvSendCode.id -> sendCode()
            binding.tvLogin.id -> login()
        }
    }

    // 发送验证码
    private fun sendCode() {
        val phone = binding.etPhone.text.toString().replace(" ", "")
        if (!isPhoneValid(phone)) {
            Toast.makeText(this, "请输入正确的手机号", Toast.LENGTH_SHORT).show()
            return
        }

        // 模拟接口请求（实际项目替换为Retrofit）
        Toast.makeText(this, "验证码已发送至$phone", Toast.LENGTH_SHORT).show()
        startCountDown()
    }

    // 验证码倒计时
    private fun startCountDown() {
        binding.tvSendCode.isClickable = false
        countDownTimer = object : CountDownTimer(60 * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvSendCode.text = "${millisUntilFinished / 1000}s后重发"
                binding.tvSendCode.setTextColor(resources.getColor(R.color.default_gray))
            }

            override fun onFinish() {
                binding.tvSendCode.text = "发送验证码"
                binding.tvSendCode.isClickable = true
                binding.tvSendCode.setTextColor(resources.getColor(R.color.colorPrimary))
            }
        }.start()
    }

    // 登录逻辑
    private fun login() {
        val phone = binding.etPhone.text.toString().replace(" ", "")
        val code = binding.etCode.text.toString()

        // 输入校验
        if (!isPhoneValid(phone)) {
            Toast.makeText(this, "手机号格式错误", Toast.LENGTH_SHORT).show()
            return
        }

        if (code.length != 6) {
            Toast.makeText(this, "请输入6位验证码", Toast.LENGTH_SHORT).show()
            return
        }

        // 模拟登录成功（实际项目中校验接口返回结果）
        SPUtils.savePhone(this, phone)  // 保存手机号
        // 保存模拟的token和refreshToken，使SPUtils.isLogin()返回true
        SPUtils.saveToken(this, "mock_token", "mock_refresh_token")
        Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show()

        //不跳转MainActivity，而是设置返回结果并关闭登录页
        setResult(Activity.RESULT_OK) // 通知MeFragment登录成功
        finish() // 关闭登录页，回到MeFragment
    }

    // 手机号校验（11位数字，以13-9开头）
    private fun isPhoneValid(phone: String): Boolean {
        return phone.matches(Regex("1[3-9]\\d{9}"))
    }

    override fun onDestroy() {
        super.onDestroy()
        // 防止内存泄漏，只有在countDownTimer已初始化时才调用cancel()
        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }
    }
}