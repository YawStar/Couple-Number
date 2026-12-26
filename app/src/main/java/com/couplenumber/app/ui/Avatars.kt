package com.couplenumber.app.ui

import com.couplenumber.app.R

/**
 * The 20 profile pictures (res/drawable-nodpi/avatar_01.png ... avatar_20.png).
 * A player's choice is stored as the index (0..19) in the picture list.
 */
object Avatars {
    val ids: List<Int> = listOf(
        R.drawable.avatar_01, R.drawable.avatar_02, R.drawable.avatar_03, R.drawable.avatar_04,
        R.drawable.avatar_05, R.drawable.avatar_06, R.drawable.avatar_07, R.drawable.avatar_08,
        R.drawable.avatar_09, R.drawable.avatar_10, R.drawable.avatar_11, R.drawable.avatar_12,
        R.drawable.avatar_13, R.drawable.avatar_14, R.drawable.avatar_15, R.drawable.avatar_16,
        R.drawable.avatar_17, R.drawable.avatar_18, R.drawable.avatar_19, R.drawable.avatar_20,
    )

    fun resId(index: Int): Int = ids[index.coerceIn(0, ids.lastIndex)]
}
