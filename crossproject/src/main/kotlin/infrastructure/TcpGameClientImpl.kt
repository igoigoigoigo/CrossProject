package infrastructure

import views.GameScreenView
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket
import kotlin.concurrent.thread

class TcpGameClientImpl(
    private val host: String,
    private val port: Int,
    private val screen: GameScreenView
) {
    private var socket: Socket? = null
    private var writer: PrintWriter? = null
    private var reader: BufferedReader? = null
    private var isRunning = false

    fun connect() {
        screen.onMoveSelected = { position ->
            sendMove(position)
        }

        screen.onRematchSelected = { wantsRematch ->
            writer?.println("REMATCH|$wantsRematch")
        }

        try {
            socket = Socket(host, port)
            writer = PrintWriter(socket!!.outputStream, true)
            reader = BufferedReader(InputStreamReader(socket!!.inputStream))
            isRunning = true

            screen.displayMessage("Conectado a $host:$port")

            thread(start = true) { listenToServer() }

            while (isRunning) {
                Thread.sleep(100)
            }
        } catch (e: Exception) {
            screen.displayError("Nao foi possivel conectar: \${e.message}")
        }
    }

    private fun listenToServer() {
        try {
            while (isRunning) {
                val message = reader?.readLine() ?: break
                handleServerMessage(message)
            }
        } catch (e: Exception) {
            if (isRunning) screen.displayError("Conexao perdida")
        } finally {
            disconnect()
        }
    }

    private fun handleServerMessage(message: String) {
        val parts = message.split("|")

        when (parts[0]) {
            "ASSIGNED" -> screen.displayAssignment(parts[1])
            "WAITING" -> screen.displayMessage(parts[1])
            "MESSAGE" -> screen.displayMessage(parts[1])
            "UPDATE" -> {
                if (parts.size >= 4) {
                    val gameState = parts[1]
                    val currentTurn = parts[3]

                    screen.displayBoard(gameState, parts[2], currentTurn)

                    if (gameState == "IN_PROGRESS" && currentTurn == screen.assignedPlayer) {
                        screen.requestMove()
                    } else if (gameState in listOf("X_WON", "O_WON", "DRAW")) {
                        screen.askForRematch()
                    }
                }
            }
            "ERROR" -> {
                screen.displayError(parts[1])
                screen.requestMove()
            }
        }
    }

    private fun sendMove(position: Int) {
        writer?.println("MOVE|$position")
    }

    private fun disconnect() {
        isRunning = false
        socket?.close()
        screen.displayMessage("Desconectado.")
    }
}
