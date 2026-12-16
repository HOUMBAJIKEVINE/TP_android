package com.example.labible.util

import java.text.Normalizer

/** Splits a TSV line while honoring the escaping used by tools/build_bible_assets.py. */
fun splitTsv(line: String): List<String> {
    val result = mutableListOf<String>()
    val current = StringBuilder()
    var i = 0
    while (i < line.length) {
        when (val c = line[i]) {
            '\\' -> {
                if (i + 1 < line.length) {
                    when (line[i + 1]) {
                        't' -> current.append('\t')
                        'n' -> current.append('\n')
                        '\\' -> current.append('\\')
                        else -> {
                            current.append(c)
                            current.append(line[i + 1])
                        }
                    }
                    i += 2
                } else {
                    current.append(c)
                    i++
                }
            }
            '\t' -> {
                result.add(current.toString())
                current.setLength(0)
                i++
            }
            else -> {
                current.append(c)
                i++
            }
        }
    }
    result.add(current.toString())
    return result
}

/** Lowercase, remove diacritics, fold ligatures. Used only for offline search matching. */
fun foldForSearch(value: String): String {
    val normalized = Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
    val withoutMarks = normalized.replace(Regex("\\p{Mn}+"), "")
    return withoutMarks.replace("œ", "oe").replace("æ", "ae").replace(Regex("\\s+"), " ").trim()
}
