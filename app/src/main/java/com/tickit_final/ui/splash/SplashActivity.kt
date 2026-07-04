package com.tickit_final.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.tickit_final.databinding.ActivitySplashBinding
import com.tickit_final.utils.SessionManager
import com.tickit_final.ui.auth.login.LoginActivity
import com.tickit_final.ui.dashboard.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        Handler(Looper.getMainLooper()).postDelayed({

            if (session.isLoggedIn()) {

                startActivity(
                    Intent(
                        this,
                        MainActivity::class.java
                    )
                )

            } else {

                startActivity(
                    Intent(
                        this,
                        LoginActivity::class.java
                    )
                )

            }

            finish()

        }, 1500)

    }

}