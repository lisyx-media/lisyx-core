package com.nuvio.app.features.lisy

private val yearInTitle = Regex("\\b(?:19|20)\\d{2}\\b")
private val decorations = Regex("\\b(?:2160p|1080p|720p|4k|uhd|fhd|multi|vostfr|vf|bluray|web-dl)\\b", RegexOption.IGNORE_CASE)

fun matchesLisyTitle(entry: LisyEntry, id: String, titles: List<String>, year: String?): Boolean {
    entry.tmdbId?.toLongOrNull()?.takeIf { it > 0 }?.let { return it.toString() == id }
    val entryYear = entry.year?.take(4) ?: yearInTitle.find(entry.title)?.value
    if (year == null || entryYear != year) return false
    fun normalized(title: String): String = title
        .replace(Regex("^[A-Z]{2}\\s*[^\\p{L}\\p{N}\\s]+\\s*"), "")
        .replace(Regex("\\[.*?]"), "")
        .replace(yearInTitle, "")
        .replace(decorations, "")
        .lowercase()
        .foldLisyAccents()
        .filter(Char::isLetterOrDigit)
    val candidate = normalized(entry.title)
    return candidate.isNotBlank() && titles.any { normalized(it) == candidate }
}

fun String.foldLisyAccents(): String = map { c ->
    when (c) {
        in "àáâãäå" -> 'a'
        in "èéêë" -> 'e'
        in "ìíîï" -> 'i'
        in "òóôõö" -> 'o'
        in "ùúûü" -> 'u'
        in "ýÿ" -> 'y'
        'ç' -> 'c'
        'ñ' -> 'n'
        else -> c
    }
}.joinToString("")
