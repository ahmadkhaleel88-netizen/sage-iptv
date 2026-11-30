package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * SageIPTV quick start: a small snapshot (up to 150 titles: Continue watching, favourites, My list) so the home screen
 * shows these rows within a second of a cold start, while the full playlist is still being read.
 * The snapshot is only shown, never merged into the playlist: nothing is saved or cleaned up from it.
 * Format: the playlist cache format ([PlaylistCacheIO]) with its own file per profile and playlist.
 */
object QuickStart {
    private const val TAG_URL = "sage-quick-start"

    /** Titles of the snapshot, empty when there is none (or after the full list is shown). */
    var items by mutableStateOf<List<Item>>(emptyList())
        private set

    private fun file(c: Context): File? {
        val u = PlaylistStore.savedUrl(c) ?: return null
        return File(c.filesDir, run { Profiles.init(c); QuickStartLogic.fileName(Profiles.active, PlaylistStore.key(u)) })
    }

    /** Reads the snapshot (call from a background thread at start). Any problem: no snapshot. */
    fun load(c: Context) {
        try {
            val f = file(c) ?: return
            if (!f.exists() || f.length() > 4L shl 20) return
            val r = BufferedInputStream(FileInputStream(f), 1 shl 14).use { PlaylistCacheIO.read(it, TAG_URL, emptySet()) } ?: return
            items = r.items
        } catch (e: Throwable) {
            items = emptyList()
        }
    }

    /** Writes the snapshot from the full list (background). Writes to a temporary file first, so a cut-off write is never read. */
    fun save(c: Context, list: List<Item>) {
        try {
            val f = file(c) ?: return
            if (list.isEmpty()) { f.delete(); return }
            val tmp = File(f.path + ".tmp")
            BufferedOutputStream(FileOutputStream(tmp), 1 shl 14).use { PlaylistCacheIO.write(it, TAG_URL, list, emptyList(), emptyMap()) }
            if (!tmp.renameTo(f)) tmp.delete()
        } catch (e: Throwable) { }
    }

    /** The full list is on screen: the snapshot is no longer needed in memory. */
    fun drop() { if (items.isNotEmpty()) items = emptyList() }
}
