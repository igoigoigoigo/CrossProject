import application.GameImpl
import infrastructure.TcpGameClientImpl
import infrastructure.TcpGameServerImpl
import views.ConsoleScreen
import views.GameScreenView
import views.GuiScreen
import java.net.NetworkInterface

fun main() {
    val port = 9999

    println("=====================================")
    println("      JOGO DA VELHA REDE TCP         ")
    println("=====================================")
    println("1. Hospedar um jogo (Server e Jogar)")
    println("2. Entrar em um jogo (Conectar)")
    println("3. Apenas Servidor (Modo dedicado)")
    print("Escolha uma opcao (1, 2 ou 3): ")

    val choice = readlnOrNull()

    if (choice == "1") {
        val localIp = getLocalIpAddress()
        println("\nIniciando Servidor...")
        println("IP para o oponente: $localIp")
        println("--------------------------------------------------")

        val gameLogic = GameImpl()
        val server = TcpGameServerImpl(port, gameLogic)
        server.start()

        println("\nConectando voce ao seu jogo...")
        startClient("127.0.0.1", port)

    } else if (choice == "2") {
        print("\nDigite o IP do Host: ")
        val hostIp = readlnOrNull() ?: "127.0.0.1"

        println("\nConectando ao servidor em $hostIp...")
        startClient(hostIp, port)

    } else if (choice == "3") {
        val localIp = getLocalIpAddress()
        println("\nIniciando Servidor Dedicado...")
        println("IP para conexao: $localIp")
        println("Porta: $port")
        println("--------------------------------------------------")

        val gameLogic = GameImpl()
        val server = TcpGameServerImpl(port, gameLogic)
        server.start()

        println("Servidor rodando. Digite 'sair' para encerrar.")
        while (true) {
            val input = readlnOrNull()?.lowercase()
            if (input == "sair") {
                server.stop()
                println("Servidor encerrado.")
                break
            }
        }
    } else {
        println("Opcao invalida. Saindo.")
    }
}

fun startClient(ip: String, port: Int) {
    println("\nEscolha sua interface:")
    println("1. Console Terminal")
    println("2. GUI Desktop (Janela)")
    print("Selecao (1 ou 2): ")

    val input = readlnOrNull()
    val screen: GameScreenView = if (input == "2") GuiScreen() else ConsoleScreen()

    val clientNetwork = TcpGameClientImpl(ip, port, screen)
    clientNetwork.connect()
}

fun getLocalIpAddress(): String {
    try {
        val interfaces = NetworkInterface.getNetworkInterfaces()
        for (intf in interfaces) {
            if (intf.isLoopback || !intf.isUp) continue
            for (addr in intf.inetAddresses) {
                if (!addr.isLoopbackAddress && addr.hostAddress.indexOf(':') == -1) {
                    return addr.hostAddress
                }
            }
        }
    } catch (e: Exception) {
        println("Nao foi possivel detectar o IP: \${e.message}")
    }
    return "127.0.0.1"
}
