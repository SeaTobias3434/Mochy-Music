package com.mochyy.mochymusic.ui.screens.playlist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class PlaylistOrderDragTest {
    private fun rows(vararg ids: Int) = ids.mapIndexed { position, id -> PlaylistOrderRow(id, position) }

    @Test fun hiddenRowUpward() {
        assertEquals(3 to 0, PlaylistOrderDrag(listOf(1, 3, 4), 4)
            .resolve(listOf(4, 1, 3), rows(1, 2, 3, 4)))
    }

    @Test fun hiddenRowDownward() {
        assertEquals(0 to 3, PlaylistOrderDrag(listOf(1, 3, 4), 1)
            .resolve(listOf(3, 4, 1), rows(1, 2, 3, 4)))
    }

    @Test fun noOp() {
        assertNull(PlaylistOrderDrag(listOf(1, 3, 4), 4).resolve(listOf(1, 3, 4), rows(1, 2, 3, 4)))
    }

    @Test fun deletedOrReorderedDuringDrag() {
        val drag = PlaylistOrderDrag(listOf(1, 3, 4), 4)
        assertNull(drag.resolve(listOf(4, 1, 3), rows(1, 2, 4)))
        assertNull(drag.resolve(listOf(4, 1, 3), rows(3, 2, 1, 4)))
    }

    @Test fun gapsAndUnexpectedUiChanges() {
        val drag = PlaylistOrderDrag(listOf(1, 3, 4), 4)
        assertNull(drag.resolve(listOf(4, 1, 3), listOf(PlaylistOrderRow(1, 0), PlaylistOrderRow(3, 2), PlaylistOrderRow(4, 3))))
        assertNull(drag.resolve(listOf(4, 3, 1), rows(1, 2, 3, 4)))
    }

    @Test fun insertionWhileDragging() {
        assertEquals(4 to 0, PlaylistOrderDrag(listOf(1, 3, 4), 4)
            .resolve(listOf(4, 1, 3), rows(1, 2, 9, 3, 4)))
    }

    @Test fun randomFilteredMoves() {
        val random = Random(649)
        repeat(500) {
            val full = (1..random.nextInt(5, 81)).toList()
            val visible = full.filter { random.nextBoolean() }
            if (visible.size >= 2) {
                val from = random.nextInt(visible.size)
                val to = (visible.indices - from).random(random)
                val final = visible.toMutableList().apply { add(to, removeAt(from)) }
                val positions = PlaylistOrderDrag(visible, visible[from])
                    .resolve(final, rows(*full.toIntArray()))!!
                val updated = full.toMutableList().apply { add(positions.second, removeAt(positions.first)) }
                assertEquals(final, updated.filter { it in visible })
            }
        }
    }
}
