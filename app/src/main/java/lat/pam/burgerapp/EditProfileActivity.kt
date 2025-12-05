package lat.pam.burgerapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.*

class EditProfileActivity : AppCompatActivity() {
    private lateinit var prefs: SharedPreferencesManager

    // Input fields
    private lateinit var etUsername: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etBio: TextInputEditText
    private lateinit var etDateOfBirth: TextInputEditText
    private lateinit var actvGender: AutoCompleteTextView
    private lateinit var tilDateOfBirth: TextInputLayout

    // Buttons
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnChangePassword: MaterialButton

    // Calendar for date picker
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        // Set action bar title
        supportActionBar?.title = "Edit Profile"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs = SharedPreferencesManager(this)

        // Initialize views
        initViews()

        // Load current data
        loadCurrentData()

        // Setup listeners
        setupListeners()

        // Setup gender dropdown
        setupGenderDropdown()
    }

    private fun initViews() {
        etUsername = findViewById(R.id.etUsername)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etBio = findViewById(R.id.etBio)
        etDateOfBirth = findViewById(R.id.etDateOfBirth)
        actvGender = findViewById(R.id.actvGender)
        tilDateOfBirth = findViewById(R.id.tilDateOfBirth)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        btnChangePassword = findViewById(R.id.btnChangePassword)
    }

    private fun loadCurrentData() {
        etUsername.setText(prefs.getUsername())
        etEmail.setText(prefs.getEmail())
        etPhone.setText(prefs.getPhoneNumber())
        etBio.setText(prefs.getBio())
        etDateOfBirth.setText(prefs.getDateOfBirth())
        actvGender.setText(prefs.getGender(), false)
    }

    private fun setupGenderDropdown() {
        val genders = arrayOf("Laki-laki", "Perempuan", "Lainnya")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, genders)
        actvGender.setAdapter(adapter)
    }

    private fun setupListeners() {
        // Date picker for date of birth
        etDateOfBirth.setOnClickListener {
            showDatePicker()
        }

        tilDateOfBirth.setEndIconOnClickListener {
            showDatePicker()
        }

        // Save button
        btnSave.setOnClickListener {
            saveProfile()
        }

        // Cancel button
        btnCancel.setOnClickListener {
            finish()
        }

        // Change password button
        btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }
    }

    private fun showDatePicker() {
        // Parse current date if exists
        val currentDate = prefs.getDateOfBirth()
        if (currentDate.isNotEmpty()) {
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = sdf.parse(currentDate)
                date?.let {
                    calendar.time = it
                }
            } catch (e: Exception) {
                // Use current date if parsing fails
            }
        }

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                etDateOfBirth.setText(sdf.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Set max date to today (can't be born in the future)
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()

        // Set min date to 100 years ago
        val minCalendar = Calendar.getInstance()
        minCalendar.add(Calendar.YEAR, -100)
        datePickerDialog.datePicker.minDate = minCalendar.timeInMillis

        datePickerDialog.show()
    }

    private fun saveProfile() {
        val username = etUsername.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val bio = etBio.text.toString().trim()
        val dateOfBirth = etDateOfBirth.text.toString().trim()
        val gender = actvGender.text.toString().trim()

        // Validation
        when {
            username.isEmpty() -> {
                etUsername.error = "Username tidak boleh kosong"
                etUsername.requestFocus()
                return
            }
            username.length < 3 -> {
                etUsername.error = "Username minimal 3 karakter"
                etUsername.requestFocus()
                return
            }
            email.isEmpty() -> {
                etEmail.error = "Email tidak boleh kosong"
                etEmail.requestFocus()
                return
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                etEmail.error = "Format email tidak valid"
                etEmail.requestFocus()
                return
            }
            phone.isNotEmpty() && phone.length < 10 -> {
                etPhone.error = "Nomor telepon minimal 10 digit"
                etPhone.requestFocus()
                return
            }
            phone.isNotEmpty() && !phone.matches(Regex("^[0-9+]+$")) -> {
                etPhone.error = "Nomor telepon hanya boleh angka dan +"
                etPhone.requestFocus()
                return
            }
        }

        // Update profile
        prefs.updateProfile(
            username = username,
            email = email,
            phone = phone,
            bio = bio,
            dateOfBirth = dateOfBirth,
            gender = gender
        )

        Toast.makeText(this, "Profile berhasil diupdate!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun showChangePasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)
        val etOldPassword = dialogView.findViewById<TextInputEditText>(R.id.etOldPassword)
        val etNewPassword = dialogView.findViewById<TextInputEditText>(R.id.etNewPassword)
        val etConfirmPassword = dialogView.findViewById<TextInputEditText>(R.id.etConfirmPassword)

        AlertDialog.Builder(this)
            .setTitle("Ganti Password")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val oldPassword = etOldPassword.text.toString().trim()
                val newPassword = etNewPassword.text.toString().trim()
                val confirmPassword = etConfirmPassword.text.toString().trim()
                val savedPassword = prefs.getPassword()

                // DEBUG: Log untuk cek
                Log.d("ChangePassword", "Input Password: '$oldPassword'")
                Log.d("ChangePassword", "Saved Password: '$savedPassword'")
                Log.d("ChangePassword", "Match: ${oldPassword == savedPassword}")

                when {
                    oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty() -> {
                        Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
                    }
                    oldPassword != savedPassword -> {
                        Toast.makeText(this, "Password lama salah!", Toast.LENGTH_SHORT).show()
                    }
                    newPassword.length < 6 -> {
                        Toast.makeText(this, "Password baru minimal 6 karakter", Toast.LENGTH_SHORT).show()
                    }
                    newPassword != confirmPassword -> {
                        Toast.makeText(this, "Password baru tidak cocok", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        prefs.setPassword(newPassword)
                        Toast.makeText(this, "Password berhasil diubah!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}