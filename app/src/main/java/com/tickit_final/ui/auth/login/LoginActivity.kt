package com.tickit_final.ui.auth.login

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.tickit_final.data.local.database.AppDatabase
import com.tickit_final.data.repository.UserRepository
import com.tickit_final.databinding.ActivityLoginBinding
import com.tickit_final.ui.auth.register.RegisterActivity
import com.tickit_final.ui.dashboard.MainActivity
import com.tickit_final.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var repository: UserRepository
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initDatabase()

        initSession()

        initListener()
    }

    private fun initDatabase() {

        val database = AppDatabase.getInstance(this)

        repository = UserRepository(
            database.userDao()
        )

    }

    private fun initSession() {

        session = SessionManager(this)

    }

    private fun initListener() {

        binding.btnLogin.setOnClickListener {
            login()
        }

        binding.tvRegister.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )

        }

    }

    private fun login() {

        clearError()

        val email =
            binding.etEmail.text.toString().trim()

        val password =
            binding.etPassword.text.toString()

        if (!validate(email, password))
            return

        lifecycleScope.launch {

            val user =
                repository.login(email, password)

            if (user == null) {

                Snackbar.make(
                    binding.root,
                    "Email atau password salah",
                    Snackbar.LENGTH_SHORT
                ).show()

                return@launch
            }

            session.saveLogin(
                user.id,
                user.fullName,
                user.email
            )

            startActivity(
                Intent(
                    this@LoginActivity,
                    MainActivity::class.java
                )
            )

            finishAffinity()

        }

    }

    private fun validate(
        email: String,
        password: String
    ): Boolean {

        when {

            email.isEmpty() -> {

                binding.tilEmail.error =
                    "Email wajib diisi"

                return false
            }

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {

                binding.tilEmail.error =
                    "Format email tidak valid"

                return false
            }

            password.isEmpty() -> {

                binding.tilPassword.error =
                    "Password wajib diisi"

                return false
            }

        }

        return true

    }

    private fun clearError() {

        binding.tilEmail.error = null
        binding.tilPassword.error = null

    }
}