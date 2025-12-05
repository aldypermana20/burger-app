package lat.pam.burgerapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView

class ProfileActivity : AppCompatActivity() {
    private lateinit var prefs: SharedPreferencesManager

    // Views
    private lateinit var tvWelcome: MaterialTextView
    private lateinit var tvUsername: MaterialTextView
    private lateinit var tvEmail: MaterialTextView
    private lateinit var tvPhone: MaterialTextView
    private lateinit var tvBio: MaterialTextView
    private lateinit var tvDateOfBirth: MaterialTextView
    private lateinit var tvGender: MaterialTextView
    private lateinit var tvLastLogin: MaterialTextView
    private lateinit var tvLoginCount: MaterialTextView
    private lateinit var btnEditProfile: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var btnDeleteAccount: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        prefs = SharedPreferencesManager(this)

        // Initialize views
        initViews()

        // Load user data
        loadUserData()

        // Setup listeners
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        // Reload data setiap kali kembali dari edit profile
        loadUserData()
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        tvUsername = findViewById(R.id.tvUsername)
        tvEmail = findViewById(R.id.tvEmail)
        tvPhone = findViewById(R.id.tvPhone)
        tvBio = findViewById(R.id.tvBio)
        tvDateOfBirth = findViewById(R.id.tvDateOfBirth)
        tvGender = findViewById(R.id.tvGender)
        tvLastLogin = findViewById(R.id.tvLastLogin)
        tvLoginCount = findViewById(R.id.tvLoginCount)
        btnEditProfile = findViewById(R.id.btnEditProfile)
        btnLogout = findViewById(R.id.btnLogout)
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount)
    }

    private fun loadUserData() {
        val username = prefs.getUsername()
        val email = prefs.getEmail()
        val phone = prefs.getPhoneNumber()
        val bio = prefs.getBio()
        val dateOfBirth = prefs.getDateOfBirth()
        val gender = prefs.getGender()
        val lastLogin = prefs.getLastLoginFormatted()
        val loginCount = prefs.getLoginCount()

        // Display data
        tvWelcome.text = "Selamat Datang, $username!"
        tvUsername.text = ": $username"
        tvEmail.text = ": $email"
        tvPhone.text = ": ${if (phone.isEmpty()) "Belum diisi" else phone}"
        tvBio.text = if (bio.isEmpty()) "Belum diisi" else bio
        tvDateOfBirth.text = ": ${if (dateOfBirth.isEmpty()) "Belum diisi" else dateOfBirth}"
        tvGender.text = ": ${if (gender.isEmpty()) "Belum diisi" else gender}"
        tvLastLogin.text = "Login terakhir: $lastLogin"
        tvLoginCount.text = "Total login: $loginCount kali"

        // Show alert if profile incomplete
        if (!prefs.isProfileComplete() && prefs.isFirstTimeUser()) {
            showCompleteProfileDialog()
            prefs.setFirstTimeUser(false)
        }
    }

    private fun setupListeners() {
        // Edit Profile button
        btnEditProfile.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivity(intent)
        }

        // Logout button
        btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        // Delete Account button
        btnDeleteAccount.setOnClickListener {
            showDeleteAccountDialog()
        }
    }

    private fun showCompleteProfileDialog() {
        AlertDialog.Builder(this)
            .setTitle("Lengkapi Profil")
            .setMessage("Profil Anda belum lengkap. Lengkapi sekarang untuk mendapatkan pengalaman terbaik!")
            .setPositiveButton("Lengkapi") { _, _ ->
                val intent = Intent(this, EditProfileActivity::class.java)
                startActivity(intent)
            }
            .setNegativeButton("Nanti") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?\n\nData Anda akan tetap tersimpan dan Anda bisa login kembali.")
            .setPositiveButton("Ya, Logout") { _, _ ->
                // Logout: hanya ubah status login, data tetap tersimpan
                prefs.logout()

                // Kembali ke Login
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showDeleteAccountDialog() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ Hapus Akun")
            .setMessage("PERINGATAN!\n\nSemua data Anda akan dihapus permanen dan tidak dapat dikembalikan!\n\nApakah Anda yakin ingin menghapus akun?")
            .setPositiveButton("Ya, Hapus") { _, _ ->
                showFinalConfirmationDialog()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showFinalConfirmationDialog() {
        val dialogView = layoutInflater.inflate(R.layout.delete_confirmation, null)
        val etPasswordConfirm = dialogView.findViewById<TextInputEditText>(R.id.etPasswordConfirm)

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Penghapusan")
            .setMessage("Masukkan password Anda untuk konfirmasi:")
            .setView(dialogView)
            .setPositiveButton("Hapus Akun") { _, _ ->
                val password = etPasswordConfirm.text.toString().trim()
                val savedPassword = prefs.getPassword()

                // DEBUG: Log untuk cek
                Log.d("DeleteAccount", "Input Password: '$password'")
                Log.d("DeleteAccount", "Saved Password: '$savedPassword'")
                Log.d("DeleteAccount", "Match: ${password == savedPassword}")

                when {
                    password.isEmpty() -> {
                        Toast.makeText(this, "Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    }
                    password != savedPassword -> {
                        Toast.makeText(this, "Password salah!", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        // Hapus semua data
                        prefs.clearAllData()
                        Toast.makeText(this, "Akun berhasil dihapus", Toast.LENGTH_SHORT).show()

                        // Kembali ke Login
                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Prevent back button, show logout dialog instead
        showLogoutDialog()
    }
}