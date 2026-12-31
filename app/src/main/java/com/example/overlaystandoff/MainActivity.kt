package com.example.overlaystandoff

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val REQ_SHIZUKU = 100
    private val REQ_NOTIF = 101

    private lateinit var keyInput: EditText
    private lateinit var btnOverlay: Button

    private val shizukuListener = Shizuku.OnRequestPermissionResultListener { _, res ->
        toast(if (res == PackageManager.PERMISSION_GRANTED) "Shizuku OK" else "Shizuku denied")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Shizuku.addRequestPermissionResultListener(shizukuListener)

        keyInput = findViewById(R.id.keyInput)
        btnOverlay = findViewById(R.id.btnOverlay)

        val activated = LicenseManager.isActivated(this)
        if (activated) keyInput.setText(LicenseManager.stored(this))
        btnOverlay.isEnabled = activated

        findViewById<Button>(R.id.btnActivate).setOnClickListener {
            if (LicenseManager.validate(keyInput.text.toString())) {
                LicenseManager.save(this, keyInput.text.toString())
                btnOverlay.isEnabled = true
                toast("Ключ принят")
            } else {
                toast("Неверный ключ")
            }
        }

        btnOverlay.setOnClickListener {
            if (!LicenseManager.isActivated(this)) {
                toast("Введи ключ")
                return@setOnClickListener
            }
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
                return@setOnClickListener
            }
            if (!Shizuku.pingBinder()) {
                toast("Shizuku не запущен — стартани сервис")
                return@setOnClickListener
            }
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(REQ_SHIZUKU)
                return@setOnClickListener
            }
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIF)
            }
            startForegroundService(Intent(this, OverlayService::class.java))
            finish()
        }
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(shizukuListener)
        super.onDestroy()
    }

    private fun toast(s: String) =
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
