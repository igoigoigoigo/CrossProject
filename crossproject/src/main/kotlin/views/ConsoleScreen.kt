package views

import kotlin.concurrent.thread

class ConsoleScreen : GameScreenView {

    override var assignedPlayer: String = "DESCONHECIDO"
    override var onMoveSelected: ((Int) -> Unit)? = null

    override fun displayAssignment(player: String) {
        assignedPlayer = player
        println("\n==================================")
        println("Voce e o Jogador: $player")
        println("==================================\n")
    }

    override fun displayMessage(message: String) {
        println(">> $message")
    }

    override fun displayError(error: String) {
        println("ERRO: $error")
    }

    override fun displayBoard(gameState: String, boardData: String, currentTurn: String) {
        val cells = boardData.split(",")

        println("\n--- Tabuleiro ---")
        println(" ${formatCell(cells[0])} | ${formatCell(cells[1])} | ${formatCell(cells[2])} ")
        println("---+---+---")
        println(" ${formatCell(cells[3])} | ${formatCell(cells[4])} | ${formatCell(cells[5])} ")
        println("---+---+---")
        println(" ${formatCell(cells[6])} | ${formatCell(cells[7])} | ${formatCell(cells[8])} ")
        println("---------------------")

        when (gameState) {
            "IN_PROGRESS" -> {
                if (currentTurn == assignedPlayer) {
                    println("Seu turno ($assignedPlayer)!")
                } else {
                    println("Aguardando oponente ($currentTurn)...")
                }
            }
            "X_WON" -> println("VITORIA DO JOGADOR X!")
            "O_WON" -> println("VITORIA DO JOGADOR O!")
            "DRAW" -> println("EMPATE!")
            "WAITING_FOR_PLAYERS" -> println("Aguardando jogadores...")
        }
    }

    override fun requestMove() {
        thread {
            var move: Int? = null
            while (move == null || move !in 0..8) {
                print("Escolha sua posicao (0-8): ")
                move = readlnOrNull()?.toIntOrNull()
                if (move == null || move !in 0..8) {
                    println("Posicao invalida. Escolha entre 0 e 8.")
                }
            }
            onMoveSelected?.invoke(move)
        }
    }

    private fun formatCell(cell: String): String {
        return if (cell == "NONE") " " else cell
    }

    override var onRematchSelected: ((Boolean) -> Unit)? = null

    override fun askForRematch() {
        thread {
            var answered = false
            while (!answered) {
                print("\nDeseja jogar novamente? (s/n): ")
                val input = readlnOrNull()?.trim()?.lowercase()
                if (input == "s" || input == "sim") {
                    onRematchSelected?.invoke(true)
                    answered = true
                } else if (input == "n" || input == "nao") {
                    onRematchSelected?.invoke(false)
                    answered = true
                } else {
                    println("Responda com 's' ou 'n'.")
                }
            }
        }
    }
}
