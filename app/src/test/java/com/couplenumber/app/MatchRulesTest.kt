package com.couplenumber.app

import com.couplenumber.app.model.MatchRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchRulesTest {
    // Every board starts with "2" and ends with "3" so those two are not "first and last" of a pair under test.
    private fun board(vararg rows: String) = rows.joinToString("")

    @Test fun equalAndSumTenNeighbours() {
        val b = board("255378xxx", "xxxxxxxx3")
        assertTrue(MatchRules.canMatch(b, 1, 2)) // 5 5
        assertFalse(MatchRules.canMatch(b, 2, 3)) // 5 3
        assertTrue(MatchRules.canMatch(b, 3, 4)) // 3 7
    }

    @Test fun emptyCellsBetweenAreFineButNumbersBlock() {
        assertTrue(MatchRules.canMatch(board("25xx5xxx2", "xxxxxxxx3"), 1, 4))
        assertFalse(MatchRules.canMatch(board("25x15xxx2", "xxxxxxxx3"), 1, 4))
    }

    @Test fun verticalAndDiagonal() {
        val col = board("25xxxxxxx", "xxxxxxxxx", "x5xxxxxx3")
        assertTrue(MatchRules.canMatch(col, 1, 19))
        val colBlocked = board("25xxxxxxx", "x4xxxxxxx", "x5xxxxxx3")
        assertFalse(MatchRules.canMatch(colBlocked, 1, 19))
        val diag = board("25xxxxxxx", "xxxxxxxxx", "xxx5xxxx3")
        assertTrue(MatchRules.canMatch(diag, 1, 21))
        val diagBlocked = board("25xxxxxxx", "xx4xxxxxx", "xxx5xxxx3")
        assertFalse(MatchRules.canMatch(diagBlocked, 1, 21))
    }

    @Test fun rowWrapAndFirstLast() {
        val w = board("2xxxxxxx4", "6xxxxxxx3")
        assertTrue(MatchRules.canMatch(w, 8, 9))
        val fl = board("1xxxxxxxx", "x23xxxxxx", "xxxxxxxx1")
        assertTrue(MatchRules.canMatch(fl, 0, 26)) // first and last on the board
        assertFalse(MatchRules.canMatch(fl, 10, 26))
    }

    @Test fun addCopiesRemainingNumbers() {
        assertEquals("1x3" + "13", MatchRules.addNumbers("1x3"))
    }
}
