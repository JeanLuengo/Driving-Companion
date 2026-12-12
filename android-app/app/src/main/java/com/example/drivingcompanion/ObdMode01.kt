package com.example.drivingcompanion

/** Parsed Mode 01 response. NO DATA is not proof that a PID is unsupported. */
sealed interface Mode01Response {
    data class Data(val bytes: List<Int>) : Mode01Response
    data object NoData : Mode01Response
    data object Invalid : Mode01Response
    data object AdapterError : Mode01Response
}

/** ELM327 is configured with echo, spaces and headers disabled. */
object ObdMode01 {
    fun parse(pid: Int, dataBytes: Int, response: String): Mode01Response {
        require(pid in 0..255 && dataBytes in 1..4)
        val lines = response.lines().map { it.filterNot(Char::isWhitespace).uppercase() }.filter(String::isNotEmpty)
        if (lines.any { it == "?" || it == "ERROR" || it == "STOPPED" || it == "UNABLETOCONNECT" || it == "BUSERROR" }) {
            return Mode01Response.AdapterError
        }
        val prefix = "41" + pid.toString(16).uppercase().padStart(2, '0')
        val matching = lines.filter { it.startsWith(prefix) }
        if (matching.isEmpty()) return if (lines.any { it == "NODATA" }) Mode01Response.NoData else Mode01Response.Invalid
        if ("NODATA" in lines) return Mode01Response.Invalid
        if (matching.any { it.length != prefix.length + 2 * dataBytes || !it.all(Char::isHexDigit) }) {
            return Mode01Response.Invalid
        }
        val values = matching.map { line ->
            line.drop(prefix.length).chunked(2).map { it.toInt(16) }
        }.distinct()
        return if (values.size == 1) Mode01Response.Data(values.single()) else Mode01Response.Invalid
    }

    /** A response to 0100, 0120 or 0140 maps its 32 bits to the following PIDs. */
    fun supportedPids(pageBase: Int, response: String): Set<Int>? {
        require(pageBase in listOf(0x00, 0x20, 0x40))
        val data = (parse(pageBase, 4, response) as? Mode01Response.Data)?.bytes ?: return null
        return (1..32).filterTo(mutableSetOf()) { offset ->
            val byte = data[(offset - 1) / 8]
            byte and (1 shl (7 - (offset - 1) % 8)) != 0
        }.mapTo(mutableSetOf()) { pageBase + it }
    }

    /** Only standardized quantities used by the prototype; 0142 is ECU voltage, not battery state-of-charge. */
    fun decode(pid: Int, response: String): Double? {
        val width = when (pid) {
            0x0C, 0x42 -> 2
            0x05, 0x0B, 0x0D, 0x2F, 0x33, 0x46, 0x5C -> 1
            else -> return null
        }
        val bytes = (parse(pid, width, response) as? Mode01Response.Data)?.bytes ?: return null
        val a = bytes[0]
        return when (pid) {
            0x0C -> (a * 256 + bytes[1]) / 4.0 // engine RPM
            0x42 -> (a * 256 + bytes[1]) / 1000.0 // control-module voltage
            0x0D -> a.toDouble() // vehicle speed
            0x2F -> a * 100.0 / 255.0 // fuel tank level
            0x46 -> (a - 40).toDouble() // ambient air temperature
            0x05, 0x5C -> (a - 40).toDouble() // coolant/oil temperature
            0x0B, 0x33 -> a.toDouble() // manifold/barometric absolute pressure
            else -> null
        }
    }
}

private fun Char.isHexDigit(): Boolean = this in '0'..'9' || this in 'A'..'F'
