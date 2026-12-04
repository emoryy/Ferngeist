package com.tamimarafat.ferngeist.feature.serverlist.ui.cards

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Every home card's corner: the theme's 6 dp surface radius. */
internal val cardCornerRadius = 6.dp

/** The sheet's top corners, the same small radius as the cards. */
internal val sheetCornerRadius = cardCornerRadius

/** The facing corners of a pair: a third of [cardCornerRadius], so they read as a seam. */
private val tilePinchRadius = 2.dp

/** The overflow row's inset around its leading icon chip: one value on all three edges, so the chip nests. */
internal val overflowIconInset = 10.dp

/** The overflow row's icon chip: the theme's 4 dp control radius. */
internal val overflowIconShape = RoundedCornerShape(4.dp)

internal fun sheetShape(): RoundedCornerShape =
    RoundedCornerShape(topStart = sheetCornerRadius, topEnd = sheetCornerRadius)

/**
 * Shape for tile [index] of a two-up row of [count]: the inner bottom corners pinch toward each
 * other, marking the pair as one row split in two.
 */
internal fun tileShape(
    index: Int,
    count: Int,
): RoundedCornerShape =
    when {
        count == 1 -> RoundedCornerShape(cardCornerRadius)
        index == 0 -> RoundedCornerShape(cardCornerRadius, cardCornerRadius, tilePinchRadius, cardCornerRadius)
        else -> RoundedCornerShape(cardCornerRadius, cardCornerRadius, cardCornerRadius, tilePinchRadius)
    }
