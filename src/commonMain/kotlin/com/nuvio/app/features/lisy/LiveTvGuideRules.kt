package com.nuvio.app.features.lisy

import kotlinx.serialization.Serializable

@Serializable
data class LiveTvProgram(
    val name: String,
    val start: Long,
    val end: Long,
    val description: String = "",
    val category: String? = null,
    val imageUrl: String? = null,
    val portalStartTime: String? = null,
)

@Serializable
data class LiveTvGuideFocus(
    val start: Long,
    val end: Long,
    val stationIds: Set<String>,
)

/**
 * Updates only changed station lists. The requested day is retained before older broadcasts;
 * whole stations outside the viewport are evicted first when the shared budget is reached.
 */
fun mergeLiveTvGuide(
    previous: Map<String, List<LiveTvProgram>>,
    updates: Map<String, List<LiveTvProgram>>,
    now: Long,
    focus: LiveTvGuideFocus? = null,
    maxPrograms: Int = 30_000,
): Map<String, List<LiveTvProgram>> {
    require(maxPrograms > 0)
    val merged = previous.toMutableMap()
    for ((id, incoming) in updates) {
        if (incoming.isEmpty()) continue
        val broadcasts = (merged[id].orEmpty() + incoming).associateBy { it.start }.values
        val selected = if (broadcasts.size <= 750) {
            broadcasts.sortedBy { it.start }
        } else {
            val focusedStation = id in focus?.stationIds.orEmpty()
            broadcasts.sortedWith(
                compareByDescending<LiveTvProgram> {
                    focusedStation && focus != null && it.start < focus.end && it.end > focus.start
                }.thenBy {
                    kotlin.math.abs(it.start - if (focusedStation && focus != null) focus.start else now)
                },
            ).take(750).sortedBy { it.start }
        }
        // Preserve the insertion order as a station-level recency list.
        merged.remove(id)
        merged[id] = selected
    }
    var total = merged.values.sumOf { it.size }
    if (total <= maxPrograms) return merged
    for (id in merged.keys.toList()) {
        if (total <= maxPrograms) break
        if (id !in focus?.stationIds.orEmpty()) {
            total -= merged.remove(id).orEmpty().size
        }
    }
    // Normally at most 24 visible stations hold at most 750 programmes each.
    // Drop broadcasts outside their selected day before touching anything displayed.
    if (total > maxPrograms && focus != null) {
        for (id in focus.stationIds) {
            if (total <= maxPrograms) break
            val programs = merged[id] ?: continue
            val kept = programs.filter { it.start < focus.end && it.end > focus.start }
            total -= programs.size - kept.size
            merged[id] = kept
        }
    }
    return merged
}


fun coversGuideWindow(programs: List<LiveTvProgram>, start: Long, end: Long): Boolean {
    if (end <= start) return true
    var coveredUntil = start
    for (program in programs.filter { it.end > start && it.start < end }.sortedBy { it.start }) {
        if (program.start > coveredUntil) return false
        coveredUntil = maxOf(coveredUntil, program.end)
        if (coveredUntil >= end) return true
    }
    return false
}
