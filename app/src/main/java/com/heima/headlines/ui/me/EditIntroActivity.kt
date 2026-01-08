package com.heima.headlines.ui.me

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.heima.headlines.R
import com.heima.headlines.databinding.ActEditIntroBinding

class EditIntroActivity : AppCompatActivity() {

    private lateinit var binding: ActEditIntroBinding

    companion object {
        const val EXTRA_CURRENT_INTRO = "current_intro"
        const val RESULT_INTRO = "new_intro"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActEditIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)


        // 获取当前简介并显示
        val currentIntro = intent.getStringExtra(EXTRA_CURRENT_INTRO)
        binding.etIntro.setText(currentIntro)
        updateWordCount(currentIntro?.length ?: 0)

        // 监听文本变化，更新字数统计
        binding.etIntro.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                updateWordCount(length)

                // 限制最大字数为100
                if (length > 100) {
                    binding.etIntro.setText(s?.subSequence(0, 100))
                    binding.etIntro.setSelection(100)
                    updateWordCount(100)
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // 返回按钮
        binding.ivBack.setOnClickListener {
            finish()
        }

        // 提交按钮
        binding.tvSubmit.setOnClickListener {
            val newIntro = binding.etIntro.text.toString().trim()
            val intent = Intent().apply {
                putExtra(RESULT_INTRO, newIntro)
            }
            setResult(RESULT_OK, intent)
            Toast.makeText(this, "简介更新成功", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    // 更新字数统计显示
    private fun updateWordCount(length: Int) {
        binding.tvWordCount.text = "$length/100"
        // 超过80字时改变颜色提醒
        binding.tvWordCount.setTextColor(
            if (length > 80) resources.getColor(R.color.colorPrimary, theme)
            else resources.getColor(R.color.default_gray, theme)
        )
    }
}




