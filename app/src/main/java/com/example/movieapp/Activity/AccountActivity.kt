package com.example.movieapp.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.Timestamp
import com.example.movieapp.databinding.ActivityAccountBinding
import android.app.AlertDialog
import android.view.LayoutInflater
import com.example.movieapp.databinding.DialogChangePasswordBinding
import android.widget.ImageButton
import android.widget.EditText
import android.text.InputType
import android.content.SharedPreferences

// Activity để quản lý thông tin tài khoản người dùng
class AccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAccountBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hiển thị thông tin người dùng từ FirebaseAuth (email, tên, uid, thời gian đăng nhập)
        try {
            val auth: FirebaseAuth = Firebase.auth
            val user = auth.currentUser
            if (user != null) {
                binding.txtEmail.text = "Email: ${user.email ?: "-"}"
                binding.txtUid.text = "UID: ${user.uid}"
            } else {
                binding.txtEmail.text = "Email: -"
                binding.txtUid.text = "UID: -"
            }
            // Lấy thời gian đăng nhập lưu trong SharedPreferences (được set lúc đăng nhập)
            val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
            val lastLogin = prefs.getLong("last_login_time", 0L)
            val timeText = if (lastLogin > 0L) {
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                sdf.format(Date(lastLogin))
            } else {
                "-"
            }
            binding.txtLoginTime.text = "Thời gian đăng nhập: $timeText"

            try {
                val db = Firebase.firestore
                val uid = Firebase.auth.currentUser?.uid
                if (!uid.isNullOrEmpty()) {
                    db.collection("users").document(uid).get()
                        .addOnSuccessListener { doc ->
                            if (doc != null && doc.exists()) {
                                val ts = doc.getTimestamp("createdAt")
                                if (ts != null) {
                                    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                                    binding.txtLoginTime.text = "Thời gian tạo tài khoản: ${sdf.format(ts.toDate())}"
                                }
                            }
                        }
                }
            } catch (e: Exception) {
                // ignore firestore read errors
            }
        } catch (e: Exception) {
            // ignore
        }
        // Thiết lập lắng nghe sự kiện click cho nút đổi mật khẩu
        binding.btnChangePassword.setOnClickListener {
            handleChangePasswordClick()
        }

        // Thiết lập lắng nghe sự kiện click cho nút đăng xuất
        binding.btnLogout.setOnClickListener {
            handleLogoutClick()
        }
    }

    // Xử lý khi nút "Đổi mật khẩu" được nhấn
    private fun handleChangePasswordClick() {
        val prefs: SharedPreferences = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val inflater = LayoutInflater.from(this)
        val dialogBinding = DialogChangePasswordBinding.inflate(inflater)

        val editOld = dialogBinding.edtOldPassword
        val editNew = dialogBinding.edtNewPassword
        val editConfirm = dialogBinding.edtConfirmPassword
        val btnToggleOld = dialogBinding.btnToggleOldPassword
        val btnToggleNew = dialogBinding.btnToggleNewPassword
        val btnToggleConfirm = dialogBinding.btnToggleConfirmPassword

        fun toggleField(edit: EditText, btn: ImageButton) {
            val visible = (edit.inputType and InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            val inputType = if (visible) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            }
            edit.inputType = inputType
            try {
                val resShow = com.example.movieapp.R.drawable.ic_visibility_24
                val resHide = com.example.movieapp.R.drawable.ic_visibility_24
                btn.setImageResource(if (visible) resShow else resHide)
            } catch (e: Exception) {
                // ignore
            }
            edit.setSelection(edit.text?.length ?: 0)
        }

        btnToggleOld.setOnClickListener { toggleField(editOld, btnToggleOld) }
        btnToggleNew.setOnClickListener { toggleField(editNew, btnToggleNew) }
        btnToggleConfirm.setOnClickListener { toggleField(editConfirm, btnToggleConfirm) }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Đổi mật khẩu")
            .setView(dialogBinding.root)
            .setPositiveButton("Lưu", null)
            .setNegativeButton("Huỷ", null)
            .create()

        dialog.setOnShowListener {
            val btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnSave.setOnClickListener {
                val oldPass = editOld.text.toString()
                val newPass = editNew.text.toString()
                val confirmPass = editConfirm.text.toString()

                val currentUser = prefs.getString("current_user", null)
                if (currentUser.isNullOrEmpty()) {
                    Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    return@setOnClickListener
                }

                val stored = prefs.getString("user:$currentUser", null)
                if (stored == null || stored != oldPass) {
                    Toast.makeText(this, "Mật khẩu cũ không đúng", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (newPass.length < 6) {
                    Toast.makeText(this, "Mật khẩu mới phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (newPass != confirmPass) {
                    Toast.makeText(this, "Mật khẩu nhập lại không khớp", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                prefs.edit().putString("user:$currentUser", newPass).apply()
                Toast.makeText(this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    // Xử lý khi nút "Đăng xuất" được nhấn
    private fun handleLogoutClick() {
        // Đăng xuất khỏi FirebaseAuth
        try {
            val auth: FirebaseAuth = Firebase.auth
            auth.signOut()
        } catch (e: Exception) {
            // ignore
        }

        Toast.makeText(this, "Đăng xuất thành công!", Toast.LENGTH_SHORT).show()
        // Xóa các thông tin lưu trong SharedPreferences để không còn hiển thị account
        try {
            val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
            prefs.edit().remove("current_user").putBoolean("is_logged_in", false).remove("last_login_time").apply()
        } catch (e: Exception) {
            // ignore
        }

        // Sau khi đăng xuất, điều hướng người dùng về màn hình đăng nhập
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}