package com.couplenumber.app.model

/**
 * Rules of the "Tens" mode. The board is a string of [ROWS] x [COLS] cells, read row by row.
 * Each char is a digit 1-9, or 'x' for a cleared cell. On your turn you drag a rectangle; if the
 * numbers inside add up to exactly 10 they are cleared. The game ends when no rectangle adds up to 10.
 */
object TensRules {
    const val COLS = 8
    const val ROWS = 8
    const val HINTS = 2          // hints each player gets per game
    const val MIN_TIME_SEC = 30  // Tens always has a turn timer; points = seconds left
    const val TARGET = 10
    const val EMPTY = 'x'

    /** A rectangle of cells, corners inclusive. */
    data class Rect(val r1: Int, val c1: Int, val r2: Int, val c2: Int) {
        fun normalized() = Rect(minOf(r1, r2), minOf(c1, c2), maxOf(r1, r2), maxOf(c1, c2))
        fun encode() = "$r1,$c1,$r2,$c2"

        companion object {
            fun decode(s: String): Rect? {
                val p = s.split(",").mapNotNull { it.toIntOrNull() }
                return if (p.size == 4) Rect(p[0], p[1], p[2], p[3]) else null
            }
        }
    }

    private fun value(board: String, r: Int, c: Int): Int {
        val ch = board.getOrNull(r * COLS + c) ?: return 0
        return if (ch == EMPTY) 0 else ch - '0'
    }

    fun sum(board: String, rect: Rect): Int {
        val q = rect.normalized()
        var total = 0
        for (r in q.r1..q.r2) for (c in q.c1..q.c2) total += value(board, r, c)
        return total
    }

    /** Number of numbers (not empty cells) inside the rectangle. */
    fun count(board: String, rect: Rect): Int {
        val q = rect.normalized()
        var n = 0
        for (r in q.r1..q.r2) for (c in q.c1..q.c2) if (value(board, r, c) > 0) n++
        return n
    }

    fun isValid(board: String, rect: Rect): Boolean {
        val q = rect.normalized()
        if (q.r1 < 0 || q.c1 < 0 || q.r2 >= ROWS || q.c2 >= COLS) return false
        return sum(board, q) == TARGET
    }

    /** Points for a move made with [remainingMs] left on the turn timer: whole seconds left, at least 1. */
    fun points(remainingMs: Long, limitSec: Int): Int =
        ((remainingMs + 999) / 1000).toInt().coerceIn(1, maxOf(limitSec, 1))

    /** A random rectangle that adds up to 10 (for hints), or null if there is none. */
    fun findMove(board: String): Rect? {
        val found = ArrayList<Rect>()
        for (r1 in 0 until ROWS) for (r2 in r1 until ROWS) for (c1 in 0 until COLS) for (c2 in c1 until COLS) {
            val q = Rect(r1, c1, r2, c2)
            if (sum(board, q) == TARGET && count(board, q) > 0) found += q
        }
        return if (found.isEmpty()) null else found.random()
    }

    fun remove(board: String, rect: Rect): String {
        val q = rect.normalized()
        val sb = StringBuilder(board)
        for (r in q.r1..q.r2) for (c in q.c1..q.c2) sb[r * COLS + c] = EMPTY
        return sb.toString()
    }

    /** True if some rectangle adds up to 10 (checked with a 2D prefix sum). */
    fun hasMove(board: String): Boolean {
        val p = Array(ROWS + 1) { IntArray(COLS + 1) }
        for (r in 0 until ROWS) for (c in 0 until COLS) {
            p[r + 1][c + 1] = p[r][c + 1] + p[r + 1][c] - p[r][c] + value(board, r, c)
        }
        for (r1 in 0 until ROWS) for (r2 in r1 until ROWS) for (c1 in 0 until COLS) for (c2 in c1 until COLS) {
            if (p[r2 + 1][c2 + 1] - p[r1][c2 + 1] - p[r2 + 1][c1] + p[r1][c1] == TARGET) return true
        }
        return false
    }

    fun initialBoard(): String =
        (1..ROWS * COLS).map { kotlin.random.Random.nextInt(1, 10) }.joinToString("")
}
