package com.heima.headlines.storage

import android.content.Context
import android.content.SharedPreferences

object SPUtils {
    private const val SP_NAME = "user_info"
    private const val KEY_PHONE = "phone"
    private const val KEY_NICKNAME = "nickname"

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

    fun isLogin(context: Context): Boolean {
        return getPhone(context).isNotEmpty()
    }

    // 退出登录（清除数据）
    fun logout(context: Context) {
        getSP(context).edit().clear().apply()
    }
}