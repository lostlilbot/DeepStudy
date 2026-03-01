package com.deepstudy.browser.ui.settings

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.deepstudy.browser.DeepStudyApp
import com.deepstudy.browser.R
import com.deepstudy.browser.util.PreferencesManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var securityLevelSpinner: Spinner
    private lateinit var javascriptSwitch: Switch
    private lateinit var useBridgesSwitch: Switch
    private lateinit var customBridgesInput: EditText
    private lateinit var saveButton: Button
    private lateinit var versionText: TextView

    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        preferencesManager = DeepStudyApp.getInstance().preferencesManager

        initializeViews()
        setupSecurityLevelSpinner()
        loadSettings()
        setupSaveButton()
    }

    private fun initializeViews() {
        securityLevelSpinner = findViewById(R.id.securityLevelSpinner)
        javascriptSwitch = findViewById(R.id.javascriptSwitch)
        useBridgesSwitch = findViewById(R.id.useBridgesSwitch)
        customBridgesInput = findViewById(R.id.customBridgesInput)
        saveButton = findViewById(R.id.saveButton)
        versionText = findViewById(R.id.versionText)

        try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            versionText.text = getString(R.string.version, packageInfo.versionName)
        } catch (e: Exception) {
            versionText.text = getString(R.string.version, "1.0.0")
        }
    }

    private fun setupSecurityLevelSpinner() {
        val securityLevels = arrayOf(
            getString(R.string.security_standard),
            getString(R.string.security_safer),
            getString(R.string.security_safest)
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, securityLevels)
        securityLevelSpinner.adapter = adapter
    }

    private fun loadSettings() {
        lifecycleScope.launch {
            val securityLevel = preferencesManager.securityLevel.first()
            val javascriptEnabled = preferencesManager.javascriptEnabled.first()
            val useBridges = preferencesManager.useBridges.first()
            val customBridges = preferencesManager.customBridges.first()

            securityLevelSpinner.setSelection(securityLevel)
            javascriptSwitch.isChecked = javascriptEnabled
            useBridgesSwitch.isChecked = useBridges
            customBridgesInput.setText(customBridges)
        }
    }

    private fun setupSaveButton() {
        saveButton.setOnClickListener {
            saveSettings()
        }
    }

    private fun saveSettings() {
        lifecycleScope.launch {
            val securityLevel = securityLevelSpinner.selectedItemPosition
            val javascriptEnabled = javascriptSwitch.isChecked
            val useBridges = useBridgesSwitch.isChecked
            val customBridges = customBridgesInput.text.toString()

            preferencesManager.setSecurityLevel(securityLevel)
            preferencesManager.setJavascriptEnabled(javascriptEnabled)
            preferencesManager.setUseBridges(useBridges)
            preferencesManager.setCustomBridges(customBridges)

            // Restart Tor to apply bridge changes if needed
            if (useBridges) {
                // Restart Tor service with new bridges
                // This would require stopping and starting the service
            }

            finish()
        }
    }
}
