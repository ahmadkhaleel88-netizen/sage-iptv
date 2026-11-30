package com.ipvio.stream

/**
 * SageIPTV quick start (without Android, testable): which titles the small start snapshot keeps.
 * Continue watching first, then favourites, then My list; each title once, at most [cap].
 */
object QuickStartLogic {
    const val CAP = 150

    fun pick(byId: Map<String, Item>, resumeIds: List<String>, favIds: List<String>, watchIds: List<String>, cap: Int = CAP): List<Item> {
        val seen = HashSet<String>()
        val out = ArrayList<Item>()
        for (id in resumeIds + favIds + watchIds) {
            if (out.size >= cap) break
            val it = byId[id] ?: continue
            if (seen.add(it.id)) out += it
        }
        return out
    }

    /** File name of the snapshot for one profile and playlist (another playlist or profile never shows a foreign snapshot). */
    fun fileName(profile: Int, playlistKey: Int): String = "quick_home_p${profile}_${playlistKey}.bin"
}
