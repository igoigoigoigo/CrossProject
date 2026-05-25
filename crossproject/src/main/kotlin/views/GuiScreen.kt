package views

import java.awt.BorderLayout
import java.awt.Font
import java.awt.GridLayout
import javax.swing.BorderFactory
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.SwingConstants
import javax.swing.SwingUtilities

class GuiScreen : GameScreenView {
    override var assignedPlayer: String = "DESCONHECIDO"
    override var onMoveSelected: ((Int) -> Unit)? = null

    private val frame = JFrame("Jogo da Velha")
    private val buttons = Array(9) { JButton("") }
    private val statusLabel = JLabel("Conectando...", SwingConstants.CENTER)

    private var isMyTurn = false

    init {
        SwingUtilities.invokeLater {
            frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
            frame.setSize(400, 450)
            frame.layout = BorderLayout()
            frame.setLocationRelativeTo(null)

            statusLabel.font = Font("Arial", Font.BOLD, 16)
            statusLabel.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

            val boardPanel = JPanel(GridLayout(3, 3))
            for (i in 0..8) {
                buttons[i].font = Font("Arial", Font.BOLD, 80)
                buttons[i].isFocusPainted = false
                buttons[i].addActionListener {
                    if (isMyTurn && buttons[i].text.isBlank()) {
                        isMyTurn = false
                        onMoveSelected?.invoke(i)
                    }
                }
                boardPanel.add(buttons[i])
            }

            frame.add(statusLabel, BorderLayout.NORTH)
            frame.add(boardPanel, BorderLayout.CENTER)
            frame.isVisible = true
        }
    }

    override fun displayAssignment(player: String) {
        assignedPlayer = player
        updateStatus("Voce e o Jogador: $player")
    }

    override fun displayMessage(message: String) {
        updateStatus(message)
    }

    override fun displayError(error: String) {
        JOptionPane.showMessageDialog(frame, error, "Erro", JOptionPane.ERROR_MESSAGE)
    }

    override fun displayBoard(gameState: String, boardData: String, currentTurn: String) {
        val cells = boardData.split(",")

        SwingUtilities.invokeLater {
            for (i in 0..8) {
                buttons[i].text = if (cells[i] == "NONE") "" else cells[i]
            }

            when (gameState) {
                "IN_PROGRESS" -> {
                    if (currentTurn == assignedPlayer) {
                        updateStatus("Seu Turno ($assignedPlayer)!")
                    } else {
                        updateStatus("Turno do Oponente ($currentTurn)...")
                    }
                }
                "X_WON" -> updateStatus("Jogador X Venceu!")
                "O_WON" -> updateStatus("Jogador O Venceu!")
                "DRAW" -> updateStatus("Empate!")
                "WAITING_FOR_PLAYERS" -> updateStatus("Aguardando oponente...")
            }
        }
    }

    override fun requestMove() {
        isMyTurn = true
    }

    private fun updateStatus(text: String) {
        SwingUtilities.invokeLater {
            statusLabel.text = text
        }
    }

    override var onRematchSelected: ((Boolean) -> Unit)? = null

    override fun askForRematch() {
        SwingUtilities.invokeLater {
            val result = JOptionPane.showConfirmDialog(
                frame,
                "Fim de Jogo! Deseja jogar uma revanche?",
                "Revanche?",
                JOptionPane.YES_NO_OPTION
            )
            onRematchSelected?.invoke(result == JOptionPane.YES_OPTION)
        }
    }
}
