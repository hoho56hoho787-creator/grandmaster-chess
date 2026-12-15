package com.grandmasterchess.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter

class StockfishEngine(private val engineBinary: File?) {

    private var process: Process? = null
    private var writer: BufferedWriter? = null
    private var reader: BufferedReader? = null

    suspend fun isAvailable(): Boolean = withContext(Dispatchers.IO) {
        engineBinary != null && engineBinary.exists() && engineBinary.canExecute()
    }

    suspend fun getBestMove(fen: String, moveTimeMs: Int = 600): String? = withContext(Dispatchers.IO) {
        if (!isAvailable()) return@withContext null

        try {
            if (process == null) {
                process = ProcessBuilder(engineBinary!!.absolutePath)
                    .redirectErrorStream(true)
                    .start()
                writer = BufferedWriter(OutputStreamWriter(process!!.outputStream))
                reader = BufferedReader(InputStreamReader(process!!.inputStream))

                sendCommand("uci")
                waitForToken("uciok")
                sendCommand("isready")
                waitForToken("readyok")
            }

            sendCommand("position fen $fen")
            sendCommand("go movetime $moveTimeMs")

            var line: String?
            while (reader?.readLine().also { line = it } != null) {
                val current = line ?: continue
                if (current.startsWith("bestmove ")) {
                    val parts = current.split(" ")
                    if (parts.size >= 2 && parts[1] != "(none)") {
                        return@withContext parts[1]
                    }
                    return@withContext null
                }
            }
        } catch (_: Exception) {
            stop()
        }
        null
    }

    private fun sendCommand(command: String) {
        writer?.apply {
            write("$command\n")
            flush()
        }
    }

    private fun waitForToken(token: String) {
        var line: String?
        while (reader?.readLine().also { line = it } != null) {
            if (line?.trim() == token) break
        }
    }

    fun stop() {
        try {
            sendCommand("quit")
        } catch (_: Exception) {
        }
        try {
            writer?.close()
            reader?.close()
            process?.destroy()
        } catch (_: Exception) {
        }
        writer = null
        reader = null
        process = null
    }
}
