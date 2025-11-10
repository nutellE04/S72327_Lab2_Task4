// Make sure this package name matches YOUR project
package com.example.s72327_lab2_task4

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.s72327_lab2_task4.databinding.ActivityMainBinding

class MainActivity: AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // TASK 4: Store original hint text
    private var originalEmailHint: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // TASK 4 [Req 1]: Disable button on start
        binding.btnCreate.isEnabled = false

        // TASK 4 [Req 3]: Store original hint
        originalEmailHint = binding.tilEmail.hint.toString()

        // Exposed dropdown (AutoCompleteTextView)
        val interests = resources.getStringArray(R.array.interests)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
            interests)
        binding.actInterest.setAdapter(adapter)

        // Email validation (inline TextWatcher)
        binding.edtEmail.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int,
                                           after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int,
                                       count: Int) {
                val email = s?.toString()?.trim().orEmpty()
                if (email.isNotEmpty() &&
                    Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    binding.tilEmail.error = null
                } else {
                    binding.tilEmail.error = "Invalid email format"
                }

                // TASK 4 [Req 1]: Check form validity to enable button
                validateForm()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Password validation (inline TextWatcher)
        binding.edtPassword.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int,
                                           after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int,
                                       count: Int) {
                val pass = s?.toString().orEmpty()

                // TASK 4 [Req 4]: Password strength logic
                when {
                    pass.isEmpty() -> {
                        binding.tilPassword.error = "Password too short"
                        binding.tvPasswordStrength.text = "" // Hide strength
                    }
                    pass.length < 6 -> {
                        binding.tilPassword.error = "Password too short"
                        binding.tvPasswordStrength.text = "Strength: Weak"
                    }
                    pass.length < 10 -> {
                        binding.tilPassword.error = null
                        binding.tvPasswordStrength.text = "Strength: OK"
                    }
                    else -> {
                        binding.tilPassword.error = null
                        binding.tvPasswordStrength.text = "Strength: Strong"
                    }
                }

                // TASK 4 [Req 1]: Check form validity to enable button
                validateForm()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // SeekBar changes preview text size (inline listener)
        binding.seekTextSize.setOnSeekBarChangeListener(object:
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser:
            Boolean) {
                val size = if (value < 10) 10 else value
                binding.tvPreview.textSize = size.toFloat()
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // TASK 4 [Req 3]: Dynamic hint for email based on switch
        binding.switchNewsletter.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tilEmail.hint = "Email for newsletter"
            } else {
                binding.tilEmail.hint = originalEmailHint
            }
        }

        // Button click (inline lambda) with inline validation
        binding.btnCreate.setOnClickListener {
            // Re-run validation checks on click, just in case
            val email = binding.edtEmail.text?.toString()?.trim().orEmpty()
            val pass = binding.edtPassword.text?.toString().orEmpty()
            val interest = binding.actInterest.text?.toString().orEmpty()
            val newsletter = if (binding.switchNewsletter.isChecked) "Yes" else "No"

            val emailOk = email.isNotEmpty() &&
                    Patterns.EMAIL_ADDRESS.matcher(email).matches()
            val passOk = pass.length >= 6

            // TASK 4 [Req 2]: Interest required check
            val interestOk = interest.isNotEmpty()

            binding.tilEmail.error = if (emailOk) null else "Invalid email format"
            binding.tilPassword.error = if (passOk) null else "Password too short"
            binding.tilInterest.error = if (interestOk) null else "Please select an interest"

            if (emailOk && passOk && interestOk) {
                binding.tvResult.text = """
                Account Created
                Email: $email
                Interest: $interest
                Newsletter: $newsletter
                """.trimIndent()
                Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * TASK 4 [Req 1]: Helper function to check validation status and enable/disable button
     */
    private fun validateForm() {
        // Button is enabled only if both error fields are null
        // and the text fields are not empty (to avoid enabling on initial "null" error)
        val emailValid = binding.tilEmail.error == null && binding.edtEmail.text.toString().isNotEmpty()
        val passValid = binding.tilPassword.error == null && binding.edtPassword.text.toString().isNotEmpty()

        binding.btnCreate.isEnabled = emailValid && passValid
    }
}