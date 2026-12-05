package com.asla.denge.util

import android.icu.text.Transliterator
import com.atilika.kuromoji.ipadic.Tokenizer

/**
 * Lightweight, 0-KB-dependency (for Korean/Kana/ICU) + Kuromoji (for Japanese Kanji) romanization utility.
 * - Japanese (Kanji + Kana): Kuromoji IPADIC morphological analyzer -> Hepburn Romaji.
 * - Korean Hangul: Pure Kotlin Revised Romanization with basic liaison (연음법칙).
 * - Other non-Latin scripts (Chinese, Cyrillic, Arabic, Thai, etc.): Built-in Android ICU Transliterator.
 */
object Romanizer {

    private val anyToLatin: Transliterator? by lazy {
        try {
            Transliterator.getInstance("Any-Latin; Latin-ASCII")
        } catch (_: Throwable) {
            null
        }
    }

    // Korean Jamo tables (Revised Romanization)
    private val INITIALS = arrayOf(
        "g", "kk", "n", "d", "tt", "r", "m", "b", "pp", "s", "ss", "",
        "j", "jj", "ch", "k", "t", "p", "h"
    )
    private val MEDIALS = arrayOf(
        "a", "ae", "ya", "yae", "eo", "e", "yeo", "ye", "o", "wa", "wae",
        "oe", "yo", "u", "wo", "we", "wi", "yu", "eu", "ui", "i"
    )
    private val FINALS = arrayOf(
        "", "k", "k", "k", "n", "n", "n", "t", "l", "l", "l", "l", "l", "l",
        "l", "l", "m", "p", "p", "t", "t", "ng", "t", "t", "k", "t", "p", "t"
    )
    // Liaison mapping when a Hangul final consonant is followed by silent initial ㅇ (index 11)
    private val FINAL_TO_LIAISON_INITIAL = mapOf(
        1 to "g", 2 to "kk", 4 to "n", 7 to "d", 8 to "r", 16 to "m",
        17 to "b", 19 to "s", 20 to "ss", 22 to "j", 23 to "ch",
        24 to "k", 25 to "t", 26 to "p", 27 to "h"
    )

    private val KANA_DIGRAPHS = mapOf(
        "きゃ" to "kya", "きゅ" to "kyu", "きょ" to "kyo",
        "しゃ" to "sha", "しゅ" to "shu", "しょ" to "sho",
        "ちゃ" to "cha", "ちゅ" to "chu", "ちょ" to "cho",
        "にゃ" to "nya", "にゅ" to "nyu", "にょ" to "nyo",
        "ひゃ" to "hya", "ひゅ" to "hyu", "ひょ" to "hyo",
        "みゃ" to "mya", "みゅ" to "myu", "みょ" to "myo",
        "りゃ" to "rya", "りゅ" to "ryu", "りょ" to "ryo",
        "ぎゃ" to "gya", "ぎゅ" to "gyu", "ぎょ" to "gyo",
        "じゃ" to "ja", "じゅ" to "ju", "じょ" to "jo",
        "びゃ" to "bya", "びゅ" to "byu", "びょ" to "byo",
        "ぴゃ" to "pya", "ぴゅ" to "pyu", "ぴょ" to "pyo",
        "キャ" to "kya", "キュ" to "kyu", "キョ" to "kyo",
        "シャ" to "sha", "シュ" to "shu", "ショ" to "sho",
        "チャ" to "cha", "チュ" to "chu", "チョ" to "cho",
        "ニャ" to "nya", "ニュ" to "nyu", "ニョ" to "nyo",
        "ヒャ" to "hya", "ヒュ" to "hyu", "ヒョ" to "hyo",
        "ミャ" to "mya", "ミュ" to "myu", "ミョ" to "myo",
        "リャ" to "rya", "リュ" to "ryu", "リョ" to "ryo",
        "ギャ" to "gya", "ギュ" to "gyu", "ギョ" to "gyo",
        "ジャ" to "ja", "ジュ" to "ju", "ジョ" to "jo",
        "ビャ" to "bya", "ビュ" to "byu", "ビョ" to "byo",
        "ピャ" to "pya", "ピュ" to "pyu", "ピョ" to "pyo",
        "ティ" to "ti", "ディ" to "di", "ファ" to "fa", "フィ" to "fi",
        "フェ" to "fe", "フォ" to "fo", "ウィ" to "wi", "ウェ" to "we", "ウォ" to "wo"
    )

    private val KANA_SINGLE = mapOf(
        'あ' to "a", 'い' to "i", 'う' to "u", 'え' to "e", 'お' to "o",
        'か' to "ka", 'き' to "ki", 'く' to "ku", 'け' to "ke", 'こ' to "ko",
        'さ' to "sa", 'し' to "shi", 'す' to "su", 'せ' to "se", 'そ' to "so",
        'た' to "ta", 'ち' to "chi", 'つ' to "tsu", 'て' to "te", 'と' to "to",
        'な' to "na", 'に' to "ni", 'ぬ' to "nu", 'ね' to "ne", 'の' to "no",
        'は' to "ha", 'ひ' to "hi", 'ふ' to "fu", 'へ' to "he", 'ほ' to "ho",
        'ま' to "ma", 'み' to "mi", 'む' to "mu", 'め' to "me", 'も' to "mo",
        'や' to "ya", 'ゆ' to "yu", 'よ' to "yo",
        'ら' to "ra", 'り' to "ri", 'る' to "ru", 'れ' to "re", 'ろ' to "ro",
        'わ' to "wa", 'を' to "o", 'ん' to "n",
        'が' to "ga", 'ぎ' to "gi", 'ぐ' to "gu", 'げ' to "ge", 'ご' to "go",
        'ざ' to "za", 'じ' to "ji", 'ず' to "zu", 'ぜ' to "ze", 'ぞ' to "zo",
        'だ' to "da", 'ぢ' to "ji", 'づ' to "zu", 'で' to "de", 'ど' to "do",
        'ば' to "ba", 'び' to "bi", 'ぶ' to "bu", 'べ' to "be", 'ぼ' to "bo",
        'ぱ' to "pa", 'ぴ' to "pi", 'ぷ' to "pu", 'ぺ' to "pe", 'ぽ' to "po",
        'ぁ' to "a", 'ぃ' to "i", 'ぅ' to "u", 'ぇ' to "e", 'ぉ' to "o",
        'ア' to "a", 'イ' to "i", 'ウ' to "u", 'エ' to "e", 'オ' to "o",
        'カ' to "ka", 'キ' to "ki", 'ク' to "ku", 'ケ' to "ke", 'コ' to "ko",
        'サ' to "sa", 'シ' to "shi", 'ス' to "su", 'セ' to "se", 'ソ' to "so",
        'タ' to "ta", 'チ' to "chi", 'ツ' to "tsu", 'テ' to "te", 'ト' to "to",
        'ナ' to "na", 'ニ' to "ni", 'ヌ' to "nu", 'ネ' to "ne", 'ノ' to "no",
        'ハ' to "ha", 'ヒ' to "hi", 'フ' to "fu", 'ヘ' to "he", 'ホ' to "ho",
        'マ' to "ma", 'ミ' to "mi", 'ム' to "mu", 'メ' to "me", 'モ' to "mo",
        'ヤ' to "ya", 'ユ' to "yu", 'ヨ' to "yo",
        'ラ' to "ra", 'リ' to "ri", 'ル' to "ru", 'レ' to "re", 'ロ' to "ro",
        'ワ' to "wa", 'ヲ' to "o", 'ン' to "n",
        'ガ' to "ga", 'ギ' to "gi", 'グ' to "gu", 'ゲ' to "ge", 'ゴ' to "go",
        'ザ' to "za", 'ジ' to "ji", 'ズ' to "zu", 'ゼ' to "ze", 'ゾ' to "zo",
        'ダ' to "da", 'ヂ' to "ji", 'ヅ' to "zu", 'デ' to "de", 'ド' to "do",
        'バ' to "ba", 'ビ' to "bi", 'ブ' to "bu", 'ベ' to "be", 'ボ' to "bo",
        'パ' to "pa", 'ピ' to "pi", 'プ' to "pu", 'ペ' to "pe", 'ポ' to "po",
        'ァ' to "a", 'ィ' to "i", 'ゥ' to "u", 'ェ' to "e", 'ォ' to "o",
        'ヴ' to "vu", '　' to " "
    )

    fun hasNonLatinScript(text: String): Boolean {
        for (ch in text) {
            val code = ch.code
            if (code <= 0x024F) continue
            if (Character.isLetter(ch)) return true
        }
        return false
    }

    /**
     * Batch-romanizes all lines of a track at once.
     * For Japanese tracks, creates a temporary Kuromoji Tokenizer for the batch and releases it
     * immediately after so the ~50MB dictionary is never retained in RAM.
     */
    fun romanizeBatch(lines: List<String>, preferJapanese: Boolean = false): List<String?> {
        if (lines.isEmpty()) return emptyList()
        val needsJapanese = preferJapanese || lines.any { line -> line.any { it in '\u3040'..'\u30FF' } }
        val localTokenizer: Tokenizer? = if (needsJapanese) {
            try {
                Tokenizer()
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }
        return lines.map { line ->
            romanizeInternal(line, preferJapanese = needsJapanese, tokenizer = localTokenizer)
        }
    }

    fun romanize(text: String, preferJapanese: Boolean = false): String? {
        val needsJapanese = preferJapanese || text.any { it in '\u3040'..'\u30FF' }
        val localTokenizer: Tokenizer? = if (needsJapanese && hasNonLatinScript(text)) {
            try {
                Tokenizer()
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }
        return romanizeInternal(text, preferJapanese = needsJapanese, tokenizer = localTokenizer)
    }

    private fun romanizeInternal(
        text: String,
        preferJapanese: Boolean,
        tokenizer: Tokenizer?,
    ): String? {
        val trimmed = text.trim()
        if (trimmed.isBlank() || !hasNonLatinScript(trimmed)) return null

        val hasHangul = trimmed.any { it.code in 0xAC00..0xD7A3 }
        if (hasHangul) {
            val hangulStep = romanizeHangul(trimmed)
            val finalStr = if (hasNonLatinScript(hangulStep)) {
                anyToLatin?.transliterate(hangulStep) ?: hangulStep
            } else {
                hangulStep
            }
            val cleaned = finalStr.replace(Regex("\\s+"), " ").trim()
            return if (cleaned.isBlank() || cleaned.equals(trimmed, ignoreCase = true)) null else cleaned
        }

        val hasKana = trimmed.any { it in '\u3040'..'\u30FF' }
        if (hasKana || preferJapanese) {
            val jaRomaji = romanizeJapanese(trimmed, tokenizer)
            if (!jaRomaji.isNullOrBlank()) {
                return jaRomaji
            }
        }

        val transliterated = anyToLatin?.transliterate(trimmed) ?: trimmed
        val cleaned = transliterated
            .replace(Regex("\\s+"), " ")
            .trim()

        return if (cleaned.isBlank() || cleaned.equals(trimmed, ignoreCase = true)) {
            null
        } else {
            cleaned
        }
    }

    private fun romanizeJapanese(input: String, tokenizer: Tokenizer?): String? {
        if (tokenizer == null) {
            val fallback = romanizeKana(input)
            return fallback.takeIf { it.isNotBlank() && !it.equals(input, ignoreCase = true) }
        }

        val tokens = tokenizer.tokenize(input)
        val sb = StringBuilder(input.length * 2)

        for (token in tokens) {
            val surface = token.surface ?: continue
            if (surface.isBlank()) continue

            val romajiPart = when {
                token.partOfSpeechLevel1 == "助詞" && surface == "は" -> "wa"
                token.partOfSpeechLevel1 == "助詞" && surface == "へ" -> "e"
                else -> {
                    val reading = token.reading
                    val kanaSource = if (!reading.isNullOrBlank() && reading != "*") reading else surface
                    val converted = romanizeKana(kanaSource)
                    if (hasNonLatinScript(converted)) {
                        anyToLatin?.transliterate(converted) ?: converted
                    } else {
                        converted
                    }
                }
            }.trim()

            if (romajiPart.isEmpty()) continue

            val isPunctuation = romajiPart.length == 1 && !romajiPart[0].isLetterOrDigit()
            if (sb.isNotEmpty() && !isPunctuation) {
                sb.append(' ')
            }
            sb.append(romajiPart)
        }

        val result = sb.toString().replace(Regex("\\s+"), " ").trim()
        return if (result.isBlank() || result.equals(input, ignoreCase = true)) null else result
    }

    private fun romanizeHangul(input: String): String {
        val sb = StringBuilder(input.length * 2)
        var carryLiaison: String? = null

        for (i in input.indices) {
            val ch = input[i]
            val code = ch.code
            if (code in 0xAC00..0xD7A3) {
                val base = code - 0xAC00
                val initialIdx = base / (21 * 28)
                val medialIdx = (base % (21 * 28)) / 28
                val finalIdx = base % 28

                // Use carried liaison consonant if this syllable starts with silent ㅇ (11)
                val initialStr = if (carryLiaison != null && initialIdx == 11) {
                    carryLiaison
                } else {
                    INITIALS[initialIdx]
                }
                carryLiaison = null

                sb.append(initialStr)
                sb.append(MEDIALS[medialIdx])

                if (finalIdx != 0) {
                    val nextChar = input.getOrNull(i + 1)
                    val nextIsSilentInitial = nextChar != null &&
                        nextChar.code in 0xAC00..0xD7A3 &&
                        ((nextChar.code - 0xAC00) / (21 * 28)) == 11

                    val liaison = FINAL_TO_LIAISON_INITIAL[finalIdx]
                    if (nextIsSilentInitial && liaison != null) {
                        carryLiaison = liaison
                    } else {
                        sb.append(FINALS[finalIdx])
                    }
                }
            } else {
                carryLiaison = null
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun romanizeKana(input: String): String {
        val sb = StringBuilder(input.length * 2)
        var i = 0
        var doubleNextConsonant = false

        while (i < input.length) {
            val ch = input[i]
            if (ch == 'っ' || ch == 'ッ') {
                doubleNextConsonant = true
                i++
                continue
            }
            if (ch == 'ー') {
                val lastVowel = sb.lastOrNull()
                if (lastVowel != null && lastVowel in "aeiou") {
                    sb.append(lastVowel)
                }
                i++
                continue
            }

            val twoChars = if (i + 1 < input.length) input.substring(i, i + 2) else null
            val digraph = twoChars?.let { KANA_DIGRAPHS[it] }
            if (digraph != null) {
                if (doubleNextConsonant && digraph.isNotEmpty() && digraph[0] !in "aeiou") {
                    sb.append(if (digraph.startsWith("ch")) 't' else digraph[0])
                }
                doubleNextConsonant = false
                sb.append(digraph)
                i += 2
                continue
            }

            val single = KANA_SINGLE[ch]
            if (single != null) {
                if (doubleNextConsonant && single.isNotEmpty() && single[0] !in "aeiou") {
                    sb.append(if (single.startsWith("ch")) 't' else single[0])
                }
                doubleNextConsonant = false
                sb.append(single)
                i++
                continue
            }

            doubleNextConsonant = false
            sb.append(ch)
            i++
        }
        return sb.toString()
    }
}
