package infrastructure

import domain.models.Player
import domain.ports.ClientConnection
import domain.ports.GameLogic
import domain.ports.NetworkServer
import java.net.ServerSocket
import kotlin.concurrent.thread

class TcpGameServerImpl(
    private val port: Int,
    private val game: GameLogic
) : NetworkServer {

    private val clients = mutableListOf<ClientConnection>()
    private var serverSocket: ServerSocket? = null
    private var isRunning = false
    private val rematchVotes = mutableSetOf<Player>()

    override fun start() {
        serverSocket = ServerSocket(port)
        isRunning = true

        println("\n[SERVIDOR] Ouvindo na porta $port...")
        println("[ESTADO] Fase 1/2: Aguardando Jogador X (Primeira Conexao)...")

        thread(start = true) {
            while (isRunning && clients.size < 2) {
                try {
                    val socket = serverSocket!!.accept()
                    val assignedPlayer = if (clients.isEmpty()) Player.X else Player.O

                    println("\n[CONEXAO] Novo cliente de ${socket.inetAddress.hostAddress}")
                    println("[ATRIBUICAO] Definido como jogador: '$assignedPlayer'")

                    val handler = ClientHandlerImpl(
                        socket = socket,
                        assignedPlayer = assignedPlayer,
                        onMoveReceived = { player, position ->
                            handleMove(player, position)
                        },
                        onRematchReceived = { player, wantsRematch ->
                            handleRematchVote(player, wantsRematch)
                        }
                    )
                    clients.add(handler)

                    if (clients.size == 1) {
                        println("[ESTADO] Fase 2/2: Jogador X conectado. Aguardando Jogador O...")
                        handler.sendMessage("WAITING|Aguardando o Jogador O conectar...")
                    } else if (clients.size == 2) {
                        println("[ESTADO] Pronto! Ambos os jogadores conectados.")
                        println("[STATUS] Iniciando partida...")

                        game.startGame()
                        broadcastState()
                    }
                } catch (e: Exception) {
                    if (isRunning) println("[ERRO SERVIDOR] Falha ao aceitar conexao: ${e.message}")
                }
            }
        }
    }

    override fun stop() {
        isRunning = false
        clients.forEach { it.disconnect() }
        serverSocket?.close()
        println("\n[SERVIDOR] Encerrado com seguranca.")
    }

    @Synchronized
    private fun handleMove(player: Player, position: Int) {
        println("[ACAO] Jogador $player escolheu a posicao: $position")
        if (game.playTurn(player, position)) {
            println("[VALIDACAO] Movimento aceito. Atualizando tabuleiro.")
            broadcastState()
        } else {
            println("[VALIDACAO] Movimento invalido ou fora de hora do Jogador $player.")
            clients.find { it.assignedPlayer == player }?.sendMessage("ERROR|Movimento Invalido")
        }
    }

    private fun broadcastState() {
        val stateMessage = "UPDATE|${game.currentState}|${game.board}|${game.currentTurn}"
        clients.forEach { it.sendMessage(stateMessage) }
    }

    @Synchronized
    fun handleRematchVote(player: Player, wantsRematch: Boolean) {
        if (!wantsRematch) {
            println("[SERVIDOR] Jogador $player recusou a revanche. Encerrando sessao.")
            clients.forEach { it.sendMessage("MESSAGE|O oponente recusou a revanche. Fim de jogo.") }
            stop() 
            return
        }

        println("[SERVIDOR] Jogador $player votou por revanche.")
        rematchVotes.add(player)

        clients.find { it.assignedPlayer == player }?.sendMessage("MESSAGE|Aguardando decisao do oponente...")

        if (rematchVotes.size == 2) {
            println("[SERVIDOR] Ambos aceitaram. Reiniciando partida!")
            rematchVotes.clear()
            game.resetGame()
            broadcastState()
        }
    }
}
