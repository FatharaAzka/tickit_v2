package com.tickit_final.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.tickit_final.databinding.ActivitySplashBinding
import com.tickit_final.ui.auth.login.LoginActivity
import com.tickit_final.ui.dashboard.MainActivity
import com.tickit_final.utils.SessionManager

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.postDelayed({

            val session = SessionManager(this)

            if (session.isLogin()) {

                startActivity(
                    Intent(this, MainActivity::class.java)
                )

            } else {

                startActivity(
                    Intent(this, LoginActivity::class.java)
                )

            }

            finish()

        }, 2000)

    }
}