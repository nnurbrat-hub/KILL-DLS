package com.example.overlaystandoff

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: View
    private lateinit var infoText: TextView
    private val scope = CoroutineScope(Dispatchers.Main)
    private val handler = Handler(Looper.getMainLooper())
    private var infoVisible = true
    private var selfHidden = false

    private val updater = object : Runnable {
        override fun run() {
            if (infoVisible) {
                scope.launch(Dispatchers.IO) {
                    val info = VisualsModule.collect()
                    scope.launch(Dispatchers.Main) { infoText.text = info }
                }
            }
            handler.postDelayed(this, 2000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(1, buildNotification())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()
        handler.post(updater)
    }

    private fun buildNotification(): Notification {
        val ch = NotificationChannel("ovl", "System Service", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "ovl")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("System Service")
            .setContentText("Running")
            .build()
    }

    private fun showOverlay() {
        root = LayoutInflater.from(this).inflate(R.layout.overlay_menu, null)
        infoText = root.findViewById(R.id.infoText)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 60; y = 200
        }

        val header = root.findViewById<View>(R.id.overlayHeader)
        var dx = 0; var dy = 0
        header.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    dx = e.rawX.toInt() - params.x
                    dy = e.rawY.toInt() - params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = e.rawX.toInt() - dx
                    params.y = e.rawY.toInt() - dy
                    wm.updateViewLayout(root, params)
                    true
                }
                else -> false
            }
        }

        bind(R.id.btnPotatoOn) { PotatoModule.enable() }
        bind(R.id.btnPotatoOff) { PotatoModule.disable() }
        bind(R.id.btnReset) { PotatoModule.disable() }

        root.findViewById<Button>(R.id.btnVisuals).setOnClickListener {
            infoVisible = !infoVisible
            infoText.visibility = if (infoVisible) View.VISIBLE else View.GONE
        }

        root.findViewById<Button>(R.id.btnStealth).setOnClickListener {
            scope.launch(Dispatchers.IO) {
                val res = if (selfHidden) AntiBanModule.unhideSelf(packageName)
                          else AntiBanModule.hideSelf(packageName)
                selfHidden = !selfHidden
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        this@OverlayService,
                        res.getOrElse { it.message ?: "err" },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        wm.addView(root, params)
    }

    private fun bind(id: Int, action: () -> Result<String>) {
        root.findViewById<View>(id).setOnClickListener {
            scope.launch(Dispatchers.IO) {
                val res = action()
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        this@OverlayService,
                        res.getOrElse { it.message ?: "err" },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(updater)
        if (::root.isInitialized) runCatching { wm.removeView(root) }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
