package com.example.movieapp.Activity

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.widget.Toast
import android.text.InputType
import android.widget.ImageButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.movieapp.R
import com.example.movieapp.databinding.ActivityLoginBinding
import com.google.firebase.FirebaseApp
import android.util.Log

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Khởi tạo Firebase an toàn (nếu google-services.json có)
        var firebaseInitialized = false
        try {
            val app = FirebaseApp.initializeApp(this)
            firebaseInitialized = app != null || FirebaseApp.getApps(this).isNotEmpty()
        } catch (e: Exception) {
            firebaseInitialized = false
        }
        // Prefill email if available (Firebase currentUser or saved prefs)
        try {
            val currentEmail = try { Firebase.auth.currentUser?.email } catch (e: Exception) { null }
            if (!currentEmail.isNullOrEmpty()) {
                binding.editTextText.setText(currentEmail)
            } else {
        val prefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                val saved = prefs.getString("current_user", null)
                if (!saved.isNullOrEmpty()) binding.editTextText.setText(saved)
            }
        } catch (e: Exception) {
            // ignore
        }

        // Toggle password visibility
        try {
            val btnToggle = binding.root.findViewById<ImageButton>(R.id.btnTogglePassword)
            btnToggle?.setOnClickListener {
                val edit = binding.editTextPassword
                val visible = (edit.inputType and InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                edit.inputType = if (visible) {
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                } else {
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                }
                edit.setSelection(edit.text?.length ?: 0)
            }
        } catch (e: Exception) {
            // ignore if view missing
        }

        // Xử lý khi bấm nút Đăng nhập
        binding.button2.setOnClickListener {
            val email = binding.editTextText.text.toString().trim()
            val password = binding.editTextPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email và mật khẩu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firebaseInitialized) {
                try {
                    val auth: FirebaseAuth = Firebase.auth
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this) { task ->
                            if (task.isSuccessful) {
                                // Lưu thời gian đăng nhập và user để dùng cho gợi ý email / kiểm tra phiên
                                val prefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                                prefs.edit().putLong("last_login_time", System.currentTimeMillis())
                                    .putString("current_user", email)
                                    .putBoolean("is_logged_in", true)
                                    .apply()

                                // Chuyển đến MainActivity
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
                            } else {
                                Toast.makeText(this, "Đăng nhập thất bại: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                Log.e("LoginActivity", "signIn failed", task.exception)
                            }
                        }
                } catch (e: Exception) {
                    Log.e("LoginActivity", "Firebase signIn error", e)
                    Toast.makeText(this, "Lỗi khởi tạo Firebase: ${e.message}.", Toast.LENGTH_LONG).show()
                }
            } else {
                // Fallback sang SharedPreferences cục bộ (nếu Firebase chưa cấu hình)
                try {
                    val prefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                    val storedPassword = prefs.getString("user:$email", null)
                    if (storedPassword == null) {
                        Toast.makeText(this, "Tài khoản chưa được đăng ký cục bộ", Toast.LENGTH_SHORT).show()
                    } else if (storedPassword != password) {
                        Toast.makeText(this, "Mật khẩu không đúng", Toast.LENGTH_SHORT).show()
                    } else {
                        prefs.edit().putBoolean("is_logged_in", true).putString("current_user", email).putLong("last_login_time", System.currentTimeMillis()).apply()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                } catch (e: Exception) {
                    Log.e("LoginActivity", "Local login failed", e)
                    Toast.makeText(this, "Lỗi đăng nhập cục bộ: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Bấm "Quên mật khẩu?" -> mở màn hình thay đổi mật khẩu
        binding.textView4.setOnClickListener {
            val intent = Intent(this, ResetPasswordActivity::class.java)
            startActivity(intent)
        }

        // Bấm "Đăng ký ngay" -> mở màn hình đăng ký
        binding.textView6.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}