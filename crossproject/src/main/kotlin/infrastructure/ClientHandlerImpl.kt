package infrastructure

import domain.models.Player
import domain.ports.ClientConnection
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket
import kotlin.concurrent.thread

class ClientHandlerImpl(
    private val socket: Socket,
    override val assignedPlayer: Player,
    private val onMoveReceived: (Player, Int) -> Unit,
    private val onRematchReceived: (Player, Boolean) -> Unit
) : ClientConnection {

    private val reader = BufferedReader(InputStreamReader(socket.inputStream))
    private val writer = PrintWriter(socket.outputStream, true)
    private var isRunning = true

    init {
        thread(start = true) { listenForMessages() }
    }

    private fun listenForMessages() {
        try {
            sendMessage("ASSIGNED|$assignedPlayer")

            while (isRunning) {
                val message = reader.readLine() ?: break
                val parts = message.split("|")
                if (parts[0] == "MOVE" && parts.size == 2) {
                    parts[1].toIntOrNull()?.let { position ->
                        onMoveReceived(assignedPlayer, position)
                    }
                } else if (parts[0] == "REMATCH" && parts.size == 2) {
                    val wantsRematch = parts[1].toBoolean()
                    this.onRematchReceived.invoke(assignedPlayer, wantsRematch)
                }
            }
        } catch (e: Exception) {
            println("Cliente $assignedPlayer desconectado: ${e.message}")
        } finally {
            disconnect()
        }
    }

    override fun sendMessage(msg: String) {
        if (isRunning) {
            writer.println(msg)
        }
    }

    override fun disconnect() {
        isRunning = false
        try {
            socket.close()
        } catch (e: Exception) {
            // Log failure to close
        }
    }
}
