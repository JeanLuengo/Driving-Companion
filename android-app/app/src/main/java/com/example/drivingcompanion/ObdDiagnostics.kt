package com.example.drivingcompanion

sealed interface DiagnosticValue<out T> {
    data class Available<T>(val value: T) : DiagnosticValue<T>
    data class Unavailable(val reason: ReadingUnavailableReason) : DiagnosticValue<Nothing>
}

data class ObdMonitorStatus(val milOn: Boolean, val storedCodeCount: Int)

data class ObdDiagnosticReport(
    val monitor: DiagnosticValue<ObdMonitorStatus>,
    val confirmedCodes: DiagnosticValue<List<String>>,
    val observedAtElapsedRealtimeMs: Long,
    val observedAtEpochMs: Long
)

object ObdDiagnostics {
    fun parseMonitor(response: String): DiagnosticValue<ObdMonitorStatus> {
        if (response.length > MAX_RESPONSE) return invalid()
        return when (val parsed = ObdMode01.parse(1, 4, response)) {
            is Mode01Response.Data -> {
                val a = parsed.bytes[0]
                DiagnosticValue.Available(ObdMonitorStatus(a and 0x80 != 0, a and 0x7f))
            }
            Mode01Response.NoData -> DiagnosticValue.Unavailable(ReadingUnavailableReason.NO_SAMPLE)
            Mode01Response.Invalid -> DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID)
            Mode01Response.AdapterError -> DiagnosticValue.Unavailable(ReadingUnavailableReason.ERROR)
        }
    }

    fun parseConfirmedCodes(protocolResponse: String, response: String): DiagnosticValue<List<String>> {
        if (response.length > MAX_RESPONSE || protocolResponse.length > MAX_RESPONSE) return invalid()
        val protocol = protocolResponse.filterNot(Char::isWhitespace).uppercase()
        if (!PROTOCOL.matches(protocol)) return DiagnosticValue.Unavailable(ReadingUnavailableReason.UNSUPPORTED)
        val number = protocol.removePrefix("A").toInt()
        val can = number in 6..9
        if (number !in 1..9) return DiagnosticValue.Unavailable(ReadingUnavailableReason.UNSUPPORTED)

        val lines = response.lines().map { it.filterNot(Char::isWhitespace).uppercase() }.filter(String::isNotEmpty)
        if (lines.isEmpty()) return invalid()
        if (lines.any { it in ERROR_LINES }) return DiagnosticValue.Unavailable(ReadingUnavailableReason.ERROR)
        if (lines.any { it == "NODATA" }) {
            return if (lines.size == 1) DiagnosticValue.Unavailable(ReadingUnavailableReason.NO_SAMPLE) else invalid()
        }
        if (lines.any { !it.all(Char::isDiagnosticHexDigit) || it.length % 2 != 0 }) return invalid()

        val isIsoTp = lines.any { line ->
            val firstByte = line.take(2).toIntOrNull(16)
            firstByte != null && firstByte ushr 4 in 0..2
        }
        val payloads: List<List<Int>> = if (isIsoTp) {
            if (!can) return invalid()
            listOf(assembleIsoTp(lines) ?: return invalid())
        } else {
            val responses = mutableListOf<List<Int>>()
            for (line in lines) {
                val bytes = hexBytes(line) ?: return invalid()
                // A response line is a complete header-off payload, never a fragment of a neighboring line.
                if (bytes.firstOrNull() != 0x43) return invalid()
                if (can) {
                    if (bytes.size < 2) return invalid()
                    val count = bytes[1]
                    if (count > MAX_CODES || bytes.size < 2 + count * 2) return invalid()
                    val padding = bytes.drop(2 + count * 2)
                    if (padding.any { it != 0 }) return invalid()
                }
                responses += bytes
            }
            responses
        }
        val codes = mutableListOf<String>()
        for (payload in payloads) {
            if (payload.isEmpty() || payload.first() != 0x43) return invalid()
            val codeBytes: List<Int>
            if (can) {
                if (payload.size < 2) return invalid()
                val count = payload[1]
                if (count > MAX_CODES || payload.size < 2 + count * 2) return invalid()
                codeBytes = payload.subList(2, 2 + count * 2)
                if (payload.drop(2 + count * 2).any { it != 0 }) return invalid()
                if (codeBytes.chunked(2).any { it == listOf(0, 0) }) return invalid()
            } else {
                if ((payload.size - 1) % 2 != 0 || (payload.size - 1) / 2 > MAX_CODES) return invalid()
                codeBytes = payload.drop(1)
                var padding = false
                for (pair in codeBytes.chunked(2)) {
                    if (pair == listOf(0, 0)) padding = true else if (padding) return invalid()
                }
            }
            codes += codeBytes.chunked(2).filterNot { it == listOf(0, 0) }.map { (a, b) ->
                val family = "PCBU"[(a ushr 6) and 3]
                val d1 = (a ushr 4) and 3
                "$family$d1${(a and 15).toString(16).uppercase()}${(b ushr 4).toString(16).uppercase()}${(b and 15).toString(16).uppercase()}"
            }
        }
        return DiagnosticValue.Available(codes.distinct())
    }

    private fun assembleIsoTp(lines: List<String>): List<Int>? {
        if (lines.any { it.length < 2 }) return null
        val frames = lines.map { hexBytes(it) ?: return null }
        val first = frames.first()
        if (first[0] ushr 4 == 0) {
            if (frames.size != 1) return null
            val length = first[0] and 15
            if (length == 0 || length > first.size - 1 || first.size > 8) return null
            if (first.drop(length + 1).any { it != 0 }) return null
            return first.subList(1, length + 1)
        }
        if (first[0] ushr 4 != 1 || first.size < 3) return null
        val length = ((first[0] and 15) shl 8) or first[1]
        if (length !in 8..MAX_ISOTP_PAYLOAD) return null
        val initialBytes = minOf(6, length)
        if (first.size < 2 + initialBytes || first.size > 8) return null
        val result = first.subList(2, 2 + initialBytes).toMutableList()
        if (first.drop(2 + initialBytes).any { it != 0 }) return null
        var sequence = 1
        var frameIndex = 1
        while (result.size < length) {
            if (frameIndex >= frames.size) return null
            val frame = frames[frameIndex++]
            if (frame.size !in 2..8 || frame[0] ushr 4 != 2 || (frame[0] and 15) != sequence) return null
            sequence = (sequence + 1) and 15
            val take = minOf(7, length - result.size)
            if (frame.size < take + 1 || frame.drop(take + 1).any { it != 0 }) return null
            result.addAll(frame.subList(1, take + 1))
        }
        if (frameIndex != frames.size) return null
        return result
    }

    private fun hexBytes(hex: String): List<Int>? {
        if (hex.isEmpty() || hex.length % 2 != 0 || !hex.all(Char::isDiagnosticHexDigit)) return null
        return hex.chunked(2).map { it.toInt(16) }
    }

    private fun invalid() = DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID)
    private const val MAX_RESPONSE = 4096
    private const val MAX_CODES = 127
    private const val MAX_ISOTP_PAYLOAD = 4096
    private val PROTOCOL = Regex("A?[1-9]")
    private val ERROR_LINES = setOf("?", "ERROR", "STOPPED", "UNABLETOCONNECT", "BUSERROR")
}

private fun Char.isDiagnosticHexDigit(): Boolean = this in '0'..'9' || this in 'A'..'F'

class ObdDiagnosticsReader(
    private val client: Elm327Client,
    private val elapsedRealtimeMs: () -> Long,
    private val epochMs: () -> Long
) {
    suspend fun read(): ObdDiagnosticReport {
        val monitorResponse = client.request("0101")
        val protocolResponse = client.request("ATDPN")
        val codeResponse = client.request("03")
        val monitor = ObdDiagnostics.parseMonitor(monitorResponse)
        val codes = ObdDiagnostics.parseConfirmedCodes(protocolResponse, codeResponse)
        return ObdDiagnosticReport(monitor, codes, elapsedRealtimeMs(), epochMs())
    }
}
