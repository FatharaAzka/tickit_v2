package com.tickit_final.ui.auth.register

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.tickit_final.data.local.database.AppDatabase
import com.tickit_final.data.local.entity.User
import com.tickit_final.data.repository.UserRepository
import com.tickit_final.databinding.ActivityRegisterBinding
import com.tickit_final.ui.auth.login.LoginActivity
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private lateinit var repository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getInstance(this)
        repository = UserRepository(database.userDao())

        initDatabase()

        initListener()
    }

    private fun initDatabase() {

        val database = AppDatabase.getInstance(this)

        repository = UserRepository(
            database.userDao()
        )

    }

    private fun initListener() {

        binding.btnRegister.setOnClickListener {
            register()
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun register() {

        clearError()

        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        if (!validate(fullName, email, password, confirmPassword))
            return

        lifecycleScope.launch {

            if (repository.isEmailExist(email)) {

                binding.tilEmail.error = "Email sudah digunakan"

                return@launch
            }

            val user = User(
                fullName = fullName,
                email = email,
                password = password
            )

            repository.register(user)

            Snackbar.make(
                binding.root,
                "Registrasi berhasil",
                Snackbar.LENGTH_SHORT
            ).show()

            startActivity(
                Intent(
                    this@RegisterActivity,
                    LoginActivity::class.java
                )
            )

            finish()
        }

    }

    private fun validate(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {

        if (fullName.isEmpty()) {

            binding.tilFullName.error = "Nama wajib diisi"

            return false
        }

        if (email.isEmpty()) {

            binding.tilEmail.error = "Email wajib diisi"

            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            binding.tilEmail.error = "Format email tidak valid"

            return false
        }

        if (password.length < 8) {

            binding.tilPassword.error = "Minimal 8 karakter"

            return false
        }

        if (password != confirmPassword) {

            binding.tilConfirmPassword.error = "Password tidak sama"

            return false
        }

        return true
    }

    private fun clearError() {

        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

    }

}