package com.heima.headlines.ui.me

import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.heima.headlines.R
import com.heima.headlines.databinding.ActEditNicknameBinding

class EditNicknameActivity : AppCompatActivity(){
    // ViewBinding
    private lateinit var binding: ActEditNicknameBinding

    // 定义常量替代字符串字面量，避免硬编码
    companion object {
        const val EXTRA_CURRENT_NICKNAME = "current_nickname"

        const val RESULT_NICKNAME = "new_nickname"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActEditNicknameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 获取当前昵称并显示
        val currentNickname = intent.getStringExtra(EXTRA_CURRENT_NICKNAME)
        binding.etNickname.setText(currentNickname)

        binding.etNickname.setSelection(currentNickname?.length ?: 0)


        // 返回按钮
        binding.ivBack.setOnClickListener {
            finish()
        }

        // 提交按钮
        binding.tvSubmit.setOnClickListener {
            val newNickname = binding.etNickname.text.toString().trim()

            if (newNickname.isNotEmpty()) {
                val intent = Intent().apply {
                    putExtra(RESULT_NICKNAME, newNickname)
                }
                setResult(RESULT_OK, intent)
                // 显示昵称更新成功提示
                Toast.makeText(this, "昵称更新成功", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                binding.etNickname.error = "昵称不能为空"
            }
        }
    }

}