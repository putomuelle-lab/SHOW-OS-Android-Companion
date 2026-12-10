package com.showos.companion

/**
 * Display-only capability catalogue shared with SHOW OS and Academy.
 * These are protocol families, not claims of installed or tested device drivers.
 */
object AgentCapabilityCatalog {
    val domains = linkedMapOf(
        "LX · Iluminación" to listOf("DMX512", "RDM", "Art-Net", "sACN", "OSC", "MIDI", "GDTF/MVR"),
        "SO · Sonido" to listOf("OSC", "MIDI", "AES70/OCA", "SNMP", "APIs oficiales de consolas/DSP"),
        "VÍDEO" to listOf("REST/HTTP", "PJLink", "VISCA", "NDI", "TCP/serie documentado", "APIs oficiales"),
        "INFRAESTRUCTURA" to listOf("SNMP", "SSH allowlist", "Modbus/TCP", "APIs oficiales")
    )

    const val protocol = "showos-agent/v1"
    const val status = "Catálogo informativo; drivers no verificados no ejecutan acciones."
}
