package com.example.movieapp.Activity

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.movieapp.databinding.ActivityResetPasswordBinding

/**
 * Màn hình thay đổi mật khẩu (quên mật khẩu)
 * - Nhập email đã đăng ký và mật khẩu mới, nếu email tồn tại sẽ cập nhật mật khẩu
 */
class ResetPasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResetPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

        binding.buttonResetPassword.setOnClickListener {
            val email = binding.editTextResetEmail.text.toString().trim()
            val newPassword = binding.editTextResetNewPassword.text.toString()

            if (email.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email và mật khẩu mới", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val key = "user:$email"
            if (!prefs.contains(key)) {
                Toast.makeText(this, "Email chưa được đăng ký", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit().putString(key, newPassword).apply()
            Toast.makeText(this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}


