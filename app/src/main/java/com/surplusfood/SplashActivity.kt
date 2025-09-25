// Create this new file: com/surplusfood/activity/SplashActivity.kt

package com.surplusfood.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.surplusfood.R
import com.surplusfood.SessionManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val sessionManager = SessionManager(this)

            // Check if user is logged in
            if (sessionManager.isLoggedIn()) {
                // If logged in, navigate to the correct dashboard
                sessionManager.navigateToDashboard()
            } else {
                // If not logged in, start the main activity which contains the intro/login flow
                startActivity(Intent(this, MainActivity::class.java))
            }
            // Finish SplashActivity so it's removed from the back stack
            finish()
        }, 2000) // 2-second delay
    }
}