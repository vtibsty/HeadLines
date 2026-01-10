package com.heima.headlines.ui.search

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.heima.headlines.databinding.ActSearchBinding

class SearchActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActSearchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 绑定点击事件
        binding.ivBack.setOnClickListener(this)
        binding.tvSearch.setOnClickListener(this)

        // 设置搜索框自动获取焦点
        binding.etSearch.requestFocus()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            binding.ivBack.id -> {
                // 返回上一页
                finish()
            }
            binding.tvSearch.id -> {
                // 执行搜索
                performSearch()
            }
        }
    }

    private fun performSearch() {
        val keyword = binding.etSearch.text.toString().trim()
        if (keyword.isEmpty()) {
            Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show()
            return
        }

        // 这里可以添加搜索逻辑，比如调用搜索API
        Toast.makeText(this, "搜索: $keyword", Toast.LENGTH_SHORT).show()

        // 示例：可以将搜索结果传递回主页面或其他页面
        val intent = Intent()
        intent.putExtra("search_keyword", keyword)
        setResult(RESULT_OK, intent)
        finish()
    }
}