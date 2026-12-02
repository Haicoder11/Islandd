package com.haigat.hyperisland

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat

class MainActivity : AppCompatActivity() {

    private val channelId = "hyper_island_channel"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 200, 64, 64)
        }

        val btnStart = Button(this).apply {
            text = "⚡ BẬT ĐẢO TEST"
            setOnClickListener { checkPermissionAndPushIsland() }
        }

        val btnStop = Button(this).apply {
            text = "❌ TẮT ĐẢO"
            setOnClickListener {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(1001)
            }
        }

        layout.addView(btnStart)
        layout.addView(btnStop)
        setContentView(layout)

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            channelId,
            "HyperIsland Focus",
            NotificationManager.IMPORTANCE_HIGH
        )
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    private fun checkPermissionAndPushIsland() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
                return
            }
        }
        pushFocusNotification()
    }

    private fun pushFocusNotification() {
        val islandJson = """
        {
          "param_v2": {
            "protocol": 1,
            "business": "custom_island",
            "ticker": "Đang chạy",
            "island": {
              "islandProperty": 1,
              "bigIslandArea": {
                "imageTextInfoLeft": {
                  "type": 1,
                  "picInfo": {
                    "type": 1,
                    "pic": "icon_main"
                  },
                  "textInfo": {
                    "title": "Đang chạy",
                    "showHighlightColor": true
                  }
                }
              },
              "smallIslandArea": {
                "picInfo": {
                  "type": 1,
                  "pic": "icon_main"
                }
              }
            }
          }
        }
        """.trimIndent()

        val picsBundle = Bundle().apply {
            putParcelable(
                "miui.focus.pic_icon_main",
                Icon.createWithResource(this, android.R.drawable.ic_dialog_info)
            )
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("HyperIsland")
            .setContentText("Đang chạy 24/7")
            .setOngoing(true)
            .addExtras(Bundle().apply {
                putString("miui.focus.param", islandJson)
                putBundle("miui.focus.pics", picsBundle)
            })
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(1001, notification)
        Toast.makeText(this, "Đã gửi lệnh lên đảo!", Toast.LENGTH_SHORT).show()
    }
}
