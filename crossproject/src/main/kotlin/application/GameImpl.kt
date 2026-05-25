package application

import domain.models.Board
import domain.models.GameState
import domain.models.Player
import domain.ports.GameLogic

class GameImpl : GameLogic {
    override val board = Board()

    override var currentState = GameState.WAITING_FOR_PLAYERS
        private set

    override var currentTurn = Player.X
        private set

    override fun startGame() {
        currentState = GameState.IN_PROGRESS
    }

    override fun playTurn(player: Player, position: Int): Boolean {
        if (currentState != GameState.IN_PROGRESS || player != currentTurn) return false

        if (board.makeMove(position, player)) {
            val winner = board.checkWinner()
            currentState = when {
                winner == Player.X -> GameState.X_WON
                winner == Player.O -> GameState.O_WON
                board.isFull() -> GameState.DRAW
                else -> GameState.IN_PROGRESS
            }
            if (currentState == GameState.IN_PROGRESS) {
                currentTurn = currentTurn.opponent()
            }
            return true
        }
        return false
    }

    override fun resetGame() {
        board.clear()
        currentState = GameState.IN_PROGRESS
        currentTurn = Player.X
    }
}
