package com.heima.headlines.storage

import android.content.Context
import android.content.SharedPreferences
import com.heima.headlines.HeadlinesApplication

object SPUtils {
    private const val SP_NAME = "user_info"
    private const val KEY_PHONE = "phone"
    private const val KEY_NICKNAME = "nickname"
    private const val KEY_TOKEN = "token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"

    private fun getSP(context: Context): SharedPreferences {
        return context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)
    }

    // 保存手机号（登录状态）
    fun savePhone(context: Context, phone: String) {
        getSP(context).edit().putString(KEY_PHONE, phone).apply()
    }

    // 获取手机号
    fun getPhone(context: Context): String {
        return getSP(context).getString(KEY_PHONE, "") ?: ""
    }

    // 保存昵称
    fun saveNickname(context: Context, nickname: String) {
        getSP(context).edit().putString(KEY_NICKNAME, nickname).apply()
    }

    // 获取昵称
    fun getNickname(context: Context): String {
        return getSP(context).getString(KEY_NICKNAME, "") ?: ""
    }

    // 保存Token
    fun saveToken(context: Context, token: String, refreshToken: String) {
        getSP(context).edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    // 获取Token
    fun getToken(context: Context): String {
        return getSP(context).getString(KEY_TOKEN, "") ?: ""
    }

    // 获取Token（适配RetrofitClient中不需要context的情况）
    fun getToken(host: String): String {
        // 这里简化处理，实际项目可能需要根据host存储不同的token
        // 注意：在实际项目中，应该使用Application的单例来获取上下文
        val context = HeadlinesApplication.context
        return getSP(context).getString(KEY_TOKEN, "") ?: ""
    }

    // 获取Refresh Token
    fun getRefreshToken(context: Context): String {
        return getSP(context).getString(KEY_REFRESH_TOKEN, "") ?: ""
    }

    fun isLogin(context: Context): Boolean {
        return getPhone(context).isNotEmpty() && getToken(context).isNotEmpty()
    }

    // 退出登录（清除数据）
    fun logout(context: Context) {
        getSP(context).edit().clear().apply()
    }
}