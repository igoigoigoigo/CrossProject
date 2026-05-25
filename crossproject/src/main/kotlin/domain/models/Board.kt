package domain.models

class Board {
    private val grid = Array(9) { Player.NONE }

    fun makeMove(position: Int, player: Player): Boolean {
        if (position !in 0..8 || grid[position] != Player.NONE) return false
        grid[position] = player
        return true
    }

    fun checkWinner(): Player {
        val winningCombinations = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (combo in winningCombinations) {
            val (a, b, c) = combo
            if (grid[a] != Player.NONE && grid[a] == grid[b] && grid[a] == grid[c]) {
                return grid[a]
            }
        }
        return Player.NONE
    }

    fun isFull(): Boolean = grid.none { it == Player.NONE }

    fun clear() {
        for (i in 0..8) {
            grid[i] = Player.NONE
        }
    }

    override fun toString(): String = grid.joinToString(",") { it.name }
}
