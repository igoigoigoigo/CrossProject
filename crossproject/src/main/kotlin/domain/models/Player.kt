package domain.models

enum class Player {
    X, O, NONE;

    fun opponent(): Player = when (this) {
        X -> O
        O -> X
        NONE -> NONE
    }
}
