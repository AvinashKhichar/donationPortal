// In file: com/surplusfood/SessionManager.kt

package com.surplusfood

import android.content.Context
import android.content.Intent
import com.surplusfood.activity.AdminActivity
import com.surplusfood.activity.DonorActivity
import com.surplusfood.activity.MainActivity // Import MainActivity
import com.surplusfood.activity.ReceiverActivity

class SessionManager(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor = prefs.edit()

    fun createLoginSession(userId: String?, name: String, role: String) {
        editor.putBoolean(IS_LOGIN, true)
        editor.putString(KEY_USER_ID, userId)
        editor.putString(KEY_NAME, name)
        editor.putString(KEY_ROLE, role)
        editor.apply()
    }

    /**
     * Checks the user's login status. If not logged in, it redirects to MainActivity.
     */
    fun checkLogin() {
        if (!isLoggedIn()) {
            // CORRECTED: Intent now points to MainActivity
            val i = Intent(context, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(i)
        }
    }

    fun getUserDetails(): HashMap<String, String?> {
        val user = HashMap<String, String?>()
        user[KEY_USER_ID] = prefs.getString(KEY_USER_ID, null)
        user[KEY_NAME] = prefs.getString(KEY_NAME, null)
        user[KEY_ROLE] = prefs.getString(KEY_ROLE, null)
        return user
    }

    /**
     * Clears session details and redirects to MainActivity.
     */
    fun logoutUser() {
        editor.clear()
        editor.apply()
        // CORRECTED: Intent now points to MainActivity
        val i = Intent(context, MainActivity::class.java)
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(i)
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(IS_LOGIN, false)
    }

    fun navigateToDashboard() {
        val role = prefs.getString(KEY_ROLE, null)
        val intent = when (role) {
            "Admin" -> Intent(context, AdminActivity::class.java)
            "Donor" -> Intent(context, DonorActivity::class.java)
            "Receiver" -> Intent(context, ReceiverActivity::class.java)
            // Fallback to MainActivity if role is unknown
            else -> Intent(context, MainActivity::class.java)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }

    companion object {
        private const val PREF_NAME = "SurplusFoodPref"
        private const val IS_LOGIN = "IsLoggedIn"
        const val KEY_USER_ID = "userId"
        const val KEY_NAME = "name"
        const val KEY_ROLE = "role"
    }
}