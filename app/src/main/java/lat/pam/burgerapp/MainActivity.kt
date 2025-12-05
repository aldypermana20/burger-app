package lat.pam.burgerapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var prefs: SharedPreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = SharedPreferencesManager(this)

        // Cek apakah user sudah login
        if (prefs.isLoggedIn()) {
            // Langsung ke Profile jika sudah login
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        } else {
            // Ke Login jika belum login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}