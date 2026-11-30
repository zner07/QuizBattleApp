
package com.quizbattle.app.network

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicBoolean

class TcpMultiplayerClient(
    private val onConnected: (String) -> Unit,
    private val onMessage: (JSONObject) -> Unit,
    private val onDisconnected: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private val outboundExecutor = Executors.newSingleThreadExecutor()
    private val running = AtomicBoolean(false)

    @Volatile
    private var socket: Socket? = null

    @Volatile
    private var writer: BufferedWriter? = null

    fun connect(hostIp: String, nickname: String) {
        if (!running.compareAndSet(false, true)) return

        executor.execute {
            try {
                val clientSocket = Socket()
                socket = clientSocket

                clientSocket.connect(
                    InetSocketAddress(hostIp, TcpMultiplayerHost.PORT),
                    8000
                )

                clientSocket.tcpNoDelay = true

                val input = BufferedReader(
                    InputStreamReader(
                        clientSocket.getInputStream(),
                        Charsets.UTF_8
                    )
                )

                val output = BufferedWriter(
                    OutputStreamWriter(
                        clientSocket.getOutputStream(),
                        Charsets.UTF_8
                    )
                )

                writer = output

                send(
                    JSONObject()
                        .put("type", "join")
                        .put("nickname", nickname.trim())
                )

                val welcomeLine = input.readLine()
                    ?: throw IOException("The host closed the connection.")

                val welcome = JSONObject(welcomeLine)

                if (welcome.optString("type") == "error") {
                    throw IOException(
                        welcome.optString("message", "Could not join room.")
                    )
                }

                if (welcome.optString("type") != "welcome") {
                    throw IOException("Invalid response from host.")
                }

                mainHandler.post {
                    onConnected(welcome.optString("nickname", nickname))
                }

                while (running.get()) {
                    val line = input.readLine() ?: break
                    val message = JSONObject(line)

                    mainHandler.post {
                        onMessage(message)
                    }
                }

                if (running.get()) {
                    throw IOException("Disconnected from the host.")
                }
            } catch (exception: Exception) {
                if (running.get()) {
                    mainHandler.post {
                        onDisconnected(
                            exception.message ?: "Could not connect to host."
                        )
                    }
                }
            } finally {
                running.set(false)

                try {
                    socket?.close()
                } catch (_: IOException) {
                }

                socket = null
                writer = null
            }
        }
    }

    fun send(message: JSONObject) {
        if (!running.get()) return

        try {
            outboundExecutor.execute {
                try {
                    val currentWriter = writer ?: return@execute

                    synchronized(currentWriter) {
                        currentWriter.write(message.toString())
                        currentWriter.newLine()
                        currentWriter.flush()
                    }
                } catch (exception: IOException) {
                    disconnect()
                }
            }
        } catch (_: RejectedExecutionException) {
        }
    }

    fun disconnect() {
        running.set(false)
        outboundExecutor.shutdownNow()
        executor.shutdownNow()

        try {
            socket?.close()
        } catch (_: IOException) {
        }

        socket = null
        writer = null
    }
}


