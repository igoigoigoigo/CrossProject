package domain.ports

import domain.models.Player

interface ClientConnection {
    val assignedPlayer: Player
    fun sendMessage(msg: String)
    fun disconnect()
}
