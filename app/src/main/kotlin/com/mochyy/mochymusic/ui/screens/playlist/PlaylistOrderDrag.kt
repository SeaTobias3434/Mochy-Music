package com.mochyy.mochymusic.ui.screens.playlist

internal data class PlaylistOrderRow(val id: Int, val position: Int)

internal data class PlaylistOrderDrag(val originalRowIds: List<Int>, val movedRowId: Int) {
    /** Resolve a single visible drag against the complete, current playlist order. */
    fun resolve(finalRowIds: List<Int>, currentRows: List<PlaylistOrderRow>): Pair<Int, Int>? {
        val start = originalRowIds.indexOf(movedRowId)
        val finish = finalRowIds.indexOf(movedRowId)
        if (start < 0 || finish < 0 || start == finish || finalRowIds.size != originalRowIds.size) return null
        val expected = originalRowIds.toMutableList()
        expected.add(finish, expected.removeAt(start))
        if (expected != finalRowIds) return null

        val ids = originalRowIds.toHashSet()
        if (ids.size != originalRowIds.size) return null
        val ordered = currentRows.sortedBy { it.position }
        if (ordered.indices.any { ordered[it].position != it }) return null
        if (ordered.map { it.id }.filter { it in ids } != originalRowIds) return null

        val from = ordered.indexOfFirst { it.id == movedRowId }
        val to = ordered.indexOfFirst { it.id == originalRowIds[finish] }
        return if (from >= 0 && to >= 0 && from != to) from to to else null
    }
}
