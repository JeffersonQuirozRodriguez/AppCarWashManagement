package com.quirozrodriguez.carwashmanagement.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("carwash_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_GROUP_ID = "group_id"
    }

    fun setCurrentGroupId(groupId: String) {
        prefs.edit().putString(KEY_GROUP_ID, groupId).apply()
    }

    fun getCurrentGroupId(): String {
        return prefs.getString(KEY_GROUP_ID, "") ?: ""
    }
}