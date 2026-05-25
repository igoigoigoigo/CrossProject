package views

interface GameScreenView {
    var assignedPlayer: String
    var onMoveSelected: ((Int) -> Unit)?
    var onRematchSelected: ((Boolean) -> Unit)?
    fun askForRematch()
    fun displayAssignment(player: String)
    fun displayMessage(message: String)
    fun displayError(error: String)
    fun displayBoard(gameState: String, boardData: String, currentTurn: String)
    fun requestMove()
}