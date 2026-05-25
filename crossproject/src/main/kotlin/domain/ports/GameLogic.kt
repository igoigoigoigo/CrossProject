package domain.ports

import domain.models.Board
import domain.models.GameState
import domain.models.Player

interface GameLogic {
    val board: Board
    val currentState: GameState
    val currentTurn: Player
    fun resetGame()
    fun startGame()
    fun playTurn(player: Player, position: Int): Boolean
}
