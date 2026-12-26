package com.couplenumber.app.model

import kotlin.math.abs

/**
 * Rules of the "Number Match" mode. The board is one string read left-to-right, top-to-bottom,
 * [COLS] cells per row. Each char is a digit 1-9, or 'x' for a cleared cell.
 */
object MatchRules {
    const val COLS = 9
    const val START_CELLS = 27
    const val ADDS = 3
    const val PAIR_POINTS = 10
    const val EMPTY = 'x'

    /** Two cells pair up if they are equal or add up to 10. */
    fun canPair(a: Char, b: Char): Boolean =
        a != EMPTY && b != EMPTY && (a == b || (a - '0') + (b - '0') == 10)

    /**
     * True if cells [a] and [b] can be removed together: equal / sum 10 and
     *  - next to each other in reading order (same row, or end of a row -> start of the next),
     *  - or the same column, or the same diagonal (only cleared cells in between),
     *  - or they are the first and the last remaining numbers on the board.
     */
    fun canMatch(board: String, a: Int, b: Int): Boolean {
        if (a == b || a !in board.indices || b !in board.indices) return false
        val i = minOf(a, b)
        val j = maxOf(a, b)
        if (!canPair(board[i], board[j])) return false

        if ((i + 1 until j).all { board[it] == EMPTY }) return true

        val ri = i / COLS
        val ci = i % COLS
        val rj = j / COLS
        val cj = j % COLS
        val dr = rj - ri
        val dc = cj - ci

        if (dc == 0 && (1 until dr).all { board[(ri + it) * COLS + ci] == EMPTY }) return true

        if (dr == abs(dc)) {
            val step = if (dc > 0) 1 else -1
            if ((1 until dr).all { board[(ri + it) * COLS + ci + step * it] == EMPTY }) return true
        }

        return i == board.indexOfFirst { it != EMPTY } && j == board.indexOfLast { it != EMPTY }
    }

    fun hasMove(board: String): Boolean {
        for (i in board.indices) {
            if (board[i] == EMPTY) continue
            for (j in i + 1 until board.length) {
                if (canMatch(board, i, j)) return true
            }
        }
        return false
    }

    fun isCleared(board: String): Boolean = board.all { it == EMPTY }

    /** "+" button: appends a copy of all remaining numbers, in the same order. */
    fun addNumbers(board: String): String = board + board.filter { it != EMPTY }

    fun remove(board: String, a: Int, b: Int): String =
        StringBuilder(board).also { it[a] = EMPTY; it[b] = EMPTY }.toString()

    fun initialBoard(): String {
        repeat(50) {
            val board = (1..START_CELLS).map { kotlin.random.Random.nextInt(1, 10) }.joinToString("")
            if (hasMove(board)) return board
        }
        return "123456789987654321123456789"
    }
}
