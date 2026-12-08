package com.showos.companion

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = TextView(this).apply {
            text = "SHOW OS Companion"
            textSize = 24f
            gravity = Gravity.CENTER
        }
        val status = TextView(this).apply {
            text = "Prototipo inicial · sin control remoto activo"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(16, 24, 16, 24)
        }
        val permissionInfo = TextView(this).apply {
            text = "El servicio de accesibilidad es opcional. Android solicitará que lo actives manualmente en Ajustes. Esta versión todavía no ejecuta acciones."
            textSize = 14f
            setPadding(20, 12, 20, 20)
        }
        val settingsButton = Button(this).apply {
            text = "Revisar ajustes de accesibilidad"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 48, 24, 24)
            addView(title)
            addView(status)
            addView(permissionInfo)
            addView(settingsButton)
        }
        setContentView(layout)
    }
}
