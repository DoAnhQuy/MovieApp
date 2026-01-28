package com.example.movieapp.Activity

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.movieapp.databinding.ActivityRegisterBinding
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.FirebaseApp

/**
 * RegisterActivity - đăng ký bằng email/password qua FirebaseAuth
 * Sau khi tạo user sẽ tạo document trong Firestore: users/{uid}
 */
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Khởi tạo Firebase an toàn; nếu không có google-services.json thì fallback về SharedPreferences
        var firebaseInitialized = false
        try {
            val app = FirebaseApp.initializeApp(this)
            firebaseInitialized = app != null || FirebaseApp.getApps(this).isNotEmpty()
        } catch (e: Exception) {
            firebaseInitialized = false
        }

        val auth = if (firebaseInitialized) Firebase.auth else null
        val db = if (firebaseInitialized) Firebase.firestore else null
        val prefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

        // Prefill email if available
        try {
            val currentEmail = if (firebaseInitialized) try { Firebase.auth.currentUser?.email } catch (e: Exception) { null } else null
            if (!currentEmail.isNullOrEmpty()) {
                binding.edtRegisterUsername.setText(currentEmail)
            } else {
                val saved = prefs.getString("current_user", null)
                if (!saved.isNullOrEmpty()) binding.edtRegisterUsername.setText(saved)
            }
        } catch (e: Exception) {
            // ignore
        }

        // Toggle register password visibility
        try {
            val btnToggle = binding.root.findViewById<android.widget.ImageButton>(com.example.movieapp.R.id.btnToggleRegisterPassword)
            btnToggle?.setOnClickListener {
                val edit = binding.edtRegisterPassword
                val visible = (edit.inputType and android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                edit.inputType = if (visible) {
                    android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                } else {
                    android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                }
                edit.setSelection(edit.text?.length ?: 0)
            }
        } catch (e: Exception) {
            // ignore
        }

        binding.btnRegister.setOnClickListener {
            val email = binding.edtRegisterUsername.text.toString().trim()
            val password = binding.edtRegisterPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firebaseInitialized && auth != null && db != null) {
                try {
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this) { task ->
                            if (task.isSuccessful) {
                                val user = auth.currentUser
                                if (user != null) {
                                    val uid = user.uid
                                    val username = email.substringBefore("@")
                                    val doc = hashMapOf(
                                        "createdAt" to FieldValue.serverTimestamp(),
                                        "email" to email,
                                        "uid" to uid,
                                        "username" to username
                                    )
                                    try {
                                        db.collection("users").document(uid).set(doc)
                                            .addOnSuccessListener {
                                                Toast.makeText(this, "Đăng ký thành công", Toast.LENGTH_SHORT).show()
                                                finish()
                                            }
                                            .addOnFailureListener { e ->
                                                Log.e("RegisterActivity", "Firestore set failed", e)
                                                Toast.makeText(this, "Đăng ký thành công (Firestore lỗi): ${e.message}", Toast.LENGTH_SHORT).show()
                                                finish()
                                            }
                                    } catch (e: Exception) {
                                        Log.e("RegisterActivity", "Exception writing user doc", e)
                                        Toast.makeText(this, "Đăng ký thành công (Firestore lỗi): ${e.message}", Toast.LENGTH_SHORT).show()
                                        finish()
                                    }
                                } else {
                                    Toast.makeText(this, "Đăng ký thất bại", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(this, "Đăng ký thất bại: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                } catch (e: Exception) {
                    Log.e("RegisterActivity", "Firebase createUser error", e)
                    Toast.makeText(this, "Lỗi khởi tạo Firebase: ${e.message}. Hãy thêm google-services.json hoặc kiểm tra cấu hình.", Toast.LENGTH_LONG).show()
                }
            } else {
                // Fallback: nếu Firebase chưa cấu hình, lưu tạm tài khoản vào SharedPreferences (như trước)
                try {
                    prefs.edit().putString("user:${email}", password).apply()
                    Toast.makeText(this, "Đăng ký cục bộ thành công (Firebase chưa cấu hình)", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    Log.e("RegisterActivity", "Local register failed", e)
                    Toast.makeText(this, "Đăng ký thất bại: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}


