
package com.quizbattle.app.network

import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.util.Collections
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class TcpMultiplayerHost(
    private val onHostReady: (String, Int) -> Unit,
    private val onPlayersChanged: (List<String>) -> Unit,
    private val onError: (String) -> Unit,
    private val onClientMessage: (String, JSONObject) -> Unit = { _, _ -> }
) {
    companion object {
        const val PORT = 47821
        const val MAX_CLIENTS = 3
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newCachedThreadPool()
    private val outboundExecutor = Executors.newSingleThreadExecutor()
    private val running = AtomicBoolean(false)

    @Volatile
    private var serverSocket: ServerSocket? = null

    private data class ClientConnection(
        val id: String,
        val nickname: String,
        val socket: Socket,
        val reader: BufferedReader,
        val writer: BufferedWriter
    )

    private val clients =
        Collections.synchronizedMap(
            LinkedHashMap<String, ClientConnection>()
        )

    fun start() {
        if (!running.compareAndSet(false, true)) return

        executor.execute {
            try {
                val server = ServerSocket()
                server.reuseAddress = true
                server.bind(
                    InetSocketAddress(
                        InetAddress.getByName("0.0.0.0"),
                        PORT
                    ),
                    4
                )

                serverSocket = server

                val ipAddress = findLocalIpv4Address()
                    ?: throw IOException("Could not find the host IP address.")

                mainHandler.post {
                    onHostReady(ipAddress, PORT)
                }

                while (running.get()) {
                    val socket = server.accept()

                    executor.execute {
                        handleClient(socket)
                    }
                }
            } catch (exception: Exception) {
                if (running.get()) {
                    mainHandler.post {
                        onError(
                            exception.message ?: "Could not start host server."
                        )
                    }
                }
            }
        }
    }

    private fun handleClient(socket: Socket) {
        var connection: ClientConnection? = null

        try {
            socket.tcpNoDelay = true
            socket.soTimeout = 15000

            val reader = BufferedReader(
                InputStreamReader(socket.getInputStream(), Charsets.UTF_8)
            )

            val writer = BufferedWriter(
                OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8)
            )

            val firstMessage = reader.readLine()
                ?: throw IOException("Client disconnected.")

            val joinMessage = JSONObject(firstMessage)

            if (joinMessage.optString("type") != "join") {
                throw IOException("Invalid join request.")
            }

            val requestedName = joinMessage
                .optString("nickname")
                .trim()
                .take(16)

            if (requestedName.isBlank()) {
                sendMessage(
                    writer,
                    JSONObject()
                        .put("type", "error")
                        .put("message", "Please enter a nickname.")
                )
                return
            }

            socket.soTimeout = 0

            synchronized(clients) {
                if (clients.size >= MAX_CLIENTS) {
                    sendMessage(
                        writer,
                        JSONObject()
                            .put("type", "error")
                            .put("message", "The room is full.")
                    )
                    return
                }

                val finalName = makeUniqueName(requestedName)

                connection = ClientConnection(
                    id = UUID.randomUUID().toString(),
                    nickname = finalName,
                    socket = socket,
                    reader = reader,
                    writer = writer
                )

                clients[connection!!.id] = connection!!
            }

            val accepted = connection!!

            sendMessage(
                accepted.writer,
                JSONObject()
                    .put("type", "welcome")
                    .put("nickname", accepted.nickname)
            )

            notifyPlayersChanged()
            broadcastLobbyUpdate()

            while (running.get()) {
                val line = accepted.reader.readLine() ?: break

                if (line.isBlank()) continue

                try {
                    val message = JSONObject(line)

                    mainHandler.post {
                        onClientMessage(accepted.nickname, message)
                    }
                } catch (_: Exception) {
                    // Ignore malformed messages from a client.
                }
            }
        } catch (_: Exception) {
            // Disconnected or invalid client.
        } finally {
            if (connection != null) {
                clients.remove(connection!!.id)
                notifyPlayersChanged()
                broadcastLobbyUpdate()
            }

            try {
                socket.close()
            } catch (_: IOException) {
            }
        }
    }

    private fun makeUniqueName(name: String): String {
        val existingNames = (clients.values.map { it.nickname } + "Host")
            .map { it.lowercase() }
            .toSet()

        if (name.lowercase() !in existingNames) return name

        var suffix = 2
        while (true) {
            val suffixText = " $suffix"
            val candidate = name.take(20 - suffixText.length) + suffixText

            if (candidate.lowercase() !in existingNames) {
                return candidate
            }

            suffix++
        }
    }

    private fun notifyPlayersChanged() {
        val names = synchronized(clients) {
            clients.values.map { it.nickname }
        }

        mainHandler.post {
            onPlayersChanged(names)
        }
    }

    private fun broadcastLobbyUpdate() {
        val names = synchronized(clients) {
            clients.values.map { it.nickname }
        }

        broadcastToAll(
            JSONObject()
                .put("type", "lobby_update")
                .put("players", JSONArray(names))
        )
    }

    fun broadcastToAll(message: JSONObject) {
        val currentClients = synchronized(clients) {
            clients.values.toList()
        }

        try {
            outboundExecutor.execute {
                currentClients.forEach { client ->
                    try {
                        synchronized(client.writer) {
                            sendMessage(client.writer, message)
                        }
                    } catch (_: IOException) {
                        // Disconnection cleanup happens in the client handler.
                    }
                }
            }
        } catch (_: java.util.concurrent.RejectedExecutionException) {
            // Ignore sends after the host has stopped.
        }
    }
    fun sendToPlayer(nickname: String, message: JSONObject) {
        val client = synchronized(clients) {
            clients.values.firstOrNull { it.nickname == nickname }
        } ?: return

        try {
            outboundExecutor.execute {
                try {
                    synchronized(client.writer) {
                        sendMessage(client.writer, message)
                    }
                } catch (_: IOException) {
                    // Disconnection cleanup happens in the client handler.
                }
            }
        } catch (_: java.util.concurrent.RejectedExecutionException) {
            // Ignore sends after the host has stopped.
        }
    }
    private fun sendMessage(
        writer: BufferedWriter,
        message: JSONObject
    ) {
        writer.write(message.toString())
        writer.newLine()
        writer.flush()
    }

    private fun findLocalIpv4Address(): String? {
        val interfaces = Collections.list(
            NetworkInterface.getNetworkInterfaces()
        )

        val candidates = mutableListOf<Pair<Int, String>>()

        for (networkInterface in interfaces) {
            try {
                if (!networkInterface.isUp || networkInterface.isLoopback) {
                    continue
                }

                val interfaceName = networkInterface.name.lowercase()

                val priority =
                    if (
                        interfaceName.contains("wlan") ||
                        interfaceName.contains("wifi") ||
                        interfaceName.contains("ap")
                    ) 0 else 1

                val addresses = Collections.list(
                    networkInterface.inetAddresses
                )

                for (address in addresses) {
                    if (
                        address is Inet4Address &&
                        address.isSiteLocalAddress &&
                        !address.isLoopbackAddress
                    ) {
                        candidates.add(priority to address.hostAddress!!)
                    }
                }
            } catch (_: SocketException) {
                // Skip unavailable network interfaces.
            }
        }

        return candidates
            .sortedBy { it.first }
            .firstOrNull()
            ?.second
    }

    fun stop() {
        running.set(false)

        try {
            serverSocket?.close()
        } catch (_: IOException) {
        }

        val currentClients = synchronized(clients) {
            clients.values.toList()
        }

        currentClients.forEach {
            try {
                it.socket.close()
            } catch (_: IOException) {
            }
        }

        clients.clear()
        notifyPlayersChanged()

        outboundExecutor.shutdownNow()
        executor.shutdownNow()
        serverSocket = null
    }
}


