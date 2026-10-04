package com.example.drivingcompanion

import java.io.Closeable

/** One command at a time; the transport waits for the adapter's '>' prompt. */
interface ObdCommandTransport : Closeable {
    suspend fun exchange(command: String): String
}

data class Elm327Identity(val reportedVersion: String)

class Elm327Client(private val transport: ObdCommandTransport) : Closeable {
    suspend fun initialize(): Elm327Identity {
        val identity = Elm327Response.clean("ATI", transport.exchange("ATI"))
        require(identity.isNotBlank() && identity != "?" && identity != "ERROR") {
            "O adaptador não respondeu à identificação ELM327"
        }
        for (command in listOf("ATE0", "ATL0", "ATS0", "ATH0", "ATSP0")) {
            val response = Elm327Response.clean(command, transport.exchange(command))
            require(response == "OK") { "Falha na configuração ${command}" }
        }
        return Elm327Identity(identity)
    }

    suspend fun request(command: String): String = Elm327Response.clean(command, transport.exchange(command))

    override fun close() = transport.close()
}

object Elm327Response {
    fun clean(command: String, raw: String): String {
        val normalizedCommand = command.filterNot(Char::isWhitespace).uppercase()
        return raw.replace('>', ' ').split('\r', '\n')
            .map(String::trim)
            .filter(String::isNotEmpty)
            .filterNot { it.filterNot(Char::isWhitespace).uppercase() == normalizedCommand }
            .joinToString("\n")
            .trim()
    }
}
