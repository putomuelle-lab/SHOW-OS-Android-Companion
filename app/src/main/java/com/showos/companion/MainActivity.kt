package com.showos.companion

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var tokenInput: EditText
    private lateinit var status: TextView
    private lateinit var connectButton: Button
    private lateinit var disconnectButton: Button
    private var connectionGeneration = 0

    // Deliberately fixed to loopback: the app never accepts a remote agent URL.
    private val healthUrl = "http://127.0.0.1:8789/v1/health"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = TextView(this).apply {
            text = "SHOW OS Companion"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Conexión local con SHOW OS Native Agent"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 20)
        }
        val endpoint = TextView(this).apply {
            text = "Agente: 127.0.0.1:8789"
            textSize = 14f
            setPadding(4, 8, 4, 8)
        }
        tokenInput = EditText(this).apply {
            hint = "Pega aquí el token maestro local de Termux"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            isSingleLine = true
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
        }
        val privacy = TextView(this).apply {
            text = "El token solo se mantiene en memoria mientras esta pantalla está abierta. Esta versión únicamente consulta el estado; no ejecuta acciones. No se envían capturas ni contenido de pantalla."
            textSize = 13f
            setPadding(4, 8, 4, 16)
        }
        status = TextView(this).apply {
            text = "Estado: sin comprobar"
            textSize = 15f
            setPadding(12, 18, 12, 18)
        }
        connectButton = Button(this).apply {
            text = "Comprobar conexión"
            setOnClickListener { checkAgent() }
        }
        disconnectButton = Button(this).apply {
            text = "Desconectar y borrar token"
            setOnClickListener {
                connectionGeneration += 1
                tokenInput.setText("")
                status.text = "Estado: desconectado. Token borrado de memoria."
                connectButton.isEnabled = true
            }
        }
        val accessibilityDisclosure = TextView(this).apply {
            text = "Accesibilidad es opcional y permanece desactivada hasta que tú la habilites en Ajustes de Android. La versión actual no lee texto de otras apps, no pulsa controles, no escribe y no captura pantalla. No actives el servicio si no quieres conceder esos permisos."
            textSize = 13f
            setPadding(4, 12, 4, 8)
        }
        val settingsButton = Button(this).apply {
            text = "Revisar permisos de accesibilidad (opcional)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 24)
            addView(title, matchWrap())
            addView(subtitle, matchWrap())
            addView(endpoint, matchWrap())
            addView(tokenInput, matchWrap())
            addView(privacy, matchWrap())
            val capabilities = TextView(this@MainActivity).apply {
                text = buildString {
                    append("SHOW OS TINYFISH · BY MUELLE\n")
                    append("Protocolo compartido: ${AgentCapabilityCatalog.protocol}\n\n")
                    AgentCapabilityCatalog.domains.forEach { (domain, protocols) ->
                        append(domain).append("\n")
                        append(protocols.joinToString(" · ")).append("\n\n")
                    }
                    append(AgentCapabilityCatalog.status)
                }
                textSize = 13f
                setPadding(12, 16, 12, 16)
                setBackgroundColor(0xFFEFEFEF.toInt())
            }
            addView(capabilities, matchWrap())
            addView(connectButton, matchWrap())
            addView(status, matchWrap())
            addView(disconnectButton, matchWrap())
            addView(accessibilityDisclosure, matchWrap())
            addView(settingsButton, matchWrap())
        }
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun checkAgent() {
        val token = tokenInput.text.toString().trim()
        if (token.isEmpty()) {
            status.text = "Estado: introduce el token generado por Termux."
            return
        }

        connectionGeneration += 1
        val requestGeneration = connectionGeneration
        connectButton.isEnabled = false
        status.text = "Estado: comprobando agente local…"
        executor.execute {
            var connection: HttpURLConnection? = null
            val result = try {
                connection = (URL(healthUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 4000
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Accept", "application/json")
                    useCaches = false
                }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                if (code == 200) {
                    val json = JSONObject(body)
                    if (json.optBoolean("ok")) {
                        val capabilityArray = json.optJSONArray("capabilities")
                        val capabilities = if (capabilityArray == null) "no declaradas" else
                            (0 until capabilityArray.length()).joinToString(" · ") { capabilityArray.optString(it) }
                        "CONEXIÓN CORRECTA\\nAgente: ${json.optString("agent", "SHOW OS Agent")}\\nVersión: ${json.optString("version", "desconocida")}\\nPlataforma: ${json.optString("platform", "desconocida")}\\nCapacidades: $capabilities\\nControl de escritorio: ${if (json.optBoolean("desktop_control")) "disponible" else "no disponible"}\\n\\nDiagnóstico únicamente. No se han ejecutado acciones."
                    } else {
                        "Respuesta inesperada del agente."
                    }
                } else if (code == 401) {
                    "Token incorrecto. Comprueba el token de Termux."
                } else {
                    "El agente respondió HTTP $code.\n$body"
                }
            } catch (e: Exception) {
                "No se pudo conectar con 127.0.0.1:8789.\n${e.javaClass.simpleName}: ${e.message ?: "sin detalles"}\n\nComprueba que SHOW OS Native Agent está activo en Termux (puerto 8789)."
            } finally {
                connection?.disconnect()
            }
            runOnUiThread {
                if (requestGeneration == connectionGeneration) {
                    status.text = result
                    connectButton.isEnabled = true
                }
            }
        }
    }

    override fun onDestroy() {
        connectionGeneration += 1
        executor.shutdownNow()
        tokenInput.setText("")
        super.onDestroy()
    }
}
