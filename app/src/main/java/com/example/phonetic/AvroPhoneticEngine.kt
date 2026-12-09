package com.example.phonetic

/**
 * Offline Avro-Style Bangla Phonetic Transliteration Engine (অভ্র ফোনেটিক).
 *
 * Converts Romanized QWERTY input (e.g., "ami", "kemon", "bangla", "valobashi", "dhonnobad",
 * "kkh", "ng", "nd", "st") into Bengali Unicode script in real time without network access,
 * returning ranked conversion candidates plus the raw Roman input so users can commit with
 * Space or candidate tap.
 */
object AvroPhoneticEngine {

    private data class PhoneticToken(
        val latin: String,
        val bengali: String,
        val kar: String? = null,
        val isVowel: Boolean = false,
        val isConsonant: Boolean = false,
        val isModifier: Boolean = false
    )

    // Ordered longest-first when scanned at runtime
    private val tokens = listOf(
        // 4-char & 3-char tokens
        PhoneticToken("chch", "চ্ছ", isConsonant = true),
        PhoneticToken("cch", "চ্ছ", isConsonant = true),
        PhoneticToken("kkh", "ক্ষ", isConsonant = true),
        PhoneticToken("kSh", "ক্ষ", isConsonant = true),
        PhoneticToken("ksh", "ক্ষ", isConsonant = true),
        PhoneticToken("rri", "ঋ", kar = "ৃ", isVowel = true),
        PhoneticToken("ngk", "ঙ্ক", isConsonant = true),
        PhoneticToken("ngg", "ঙ্গ", isConsonant = true),
        PhoneticToken("ngh", "ঙ্ঘ", isConsonant = true),
        PhoneticToken("ndh", "ন্ধ", isConsonant = true),
        PhoneticToken("nth", "ন্থ", isConsonant = true),
        PhoneticToken("sht", "ষ্ট", isConsonant = true),
        PhoneticToken("ShT", "ষ্ট", isConsonant = true),
        PhoneticToken("shT", "ষ্ট", isConsonant = true),
        PhoneticToken("chh", "ছ", isConsonant = true),
        PhoneticToken("Chh", "ছ", isConsonant = true),
        PhoneticToken("tth", "ত্থ", isConsonant = true),
        PhoneticToken("ddh", "দ্ধ", isConsonant = true),
        PhoneticToken("nch", "ঞ্চ", isConsonant = true),
        PhoneticToken("njh", "ঞ্ঝ", isConsonant = true),
        PhoneticToken("mbh", "ম্ভ", isConsonant = true),
        PhoneticToken("str", "স্ত্র", isConsonant = true),
        PhoneticToken("ndr", "ন্দ্র", isConsonant = true),

        // 2-char vowels
        PhoneticToken("aa", "আ", kar = "া", isVowel = true),
        PhoneticToken("ee", "ঈ", kar = "ী", isVowel = true),
        PhoneticToken("ii", "ঈ", kar = "ী", isVowel = true),
        PhoneticToken("oo", "উ", kar = "ু", isVowel = true),
        PhoneticToken("uu", "ঊ", kar = "ূ", isVowel = true),
        PhoneticToken("OI", "ঐ", kar = "ৈ", isVowel = true),
        PhoneticToken("oi", "ঐ", kar = "ৈ", isVowel = true),
        PhoneticToken("OU", "ঔ", kar = "ৌ", isVowel = true),
        PhoneticToken("ou", "ঔ", kar = "ৌ", isVowel = true),
        PhoneticToken("au", "ঔ", kar = "ৌ", isVowel = true),

        // 2-char consonants & conjuncts
        PhoneticToken("kh", "খ", isConsonant = true),
        PhoneticToken("gh", "ঘ", isConsonant = true),
        PhoneticToken("Ng", "ঙ", isConsonant = true),
        PhoneticToken("NG", "ঞ", isConsonant = true),
        PhoneticToken("ch", "চ", isConsonant = true),
        PhoneticToken("jh", "ঝ", isConsonant = true),
        PhoneticToken("Th", "ঠ", isConsonant = true),
        PhoneticToken("Dh", "ঢ", isConsonant = true),
        PhoneticToken("th", "থ", isConsonant = true),
        PhoneticToken("dh", "ধ", isConsonant = true),
        PhoneticToken("ph", "ফ", isConsonant = true),
        PhoneticToken("bh", "ভ", isConsonant = true),
        PhoneticToken("sh", "শ", isConsonant = true),
        PhoneticToken("Sh", "ষ", isConsonant = true),
        PhoneticToken("Rh", "ঢ়", isConsonant = true),
        PhoneticToken("ng", "ং", isModifier = true),
        PhoneticToken("nd", "ন্দ", isConsonant = true),
        PhoneticToken("nt", "ন্ত", isConsonant = true),
        PhoneticToken("st", "স্ত", isConsonant = true),
        PhoneticToken("sk", "স্ক", isConsonant = true),
        PhoneticToken("sp", "স্প", isConsonant = true),
        PhoneticToken("sm", "স্ম", isConsonant = true),
        PhoneticToken("sn", "স্ন", isConsonant = true),
        PhoneticToken("sw", "স্ব", isConsonant = true),
        PhoneticToken("kt", "ক্ত", isConsonant = true),
        PhoneticToken("bd", "ব্দ", isConsonant = true),
        PhoneticToken("mb", "ম্ব", isConsonant = true),
        PhoneticToken("mp", "ম্প", isConsonant = true),
        PhoneticToken("nk", "ঙ্ক", isConsonant = true),
        PhoneticToken("jn", "জ্ঞ", isConsonant = true),
        PhoneticToken("gg", "জ্ঞ", isConsonant = true),
        PhoneticToken("hm", "হ্ম", isConsonant = true),
        PhoneticToken("hn", "হ্ণ", isConsonant = true),
        PhoneticToken("t``", "ৎ", isModifier = true),

        // 1-char vowels
        PhoneticToken("o", "অ", kar = "", isVowel = true),
        PhoneticToken("a", "আ", kar = "া", isVowel = true),
        PhoneticToken("i", "ই", kar = "ি", isVowel = true),
        PhoneticToken("I", "ঈ", kar = "ী", isVowel = true),
        PhoneticToken("u", "উ", kar = "ু", isVowel = true),
        PhoneticToken("U", "ঊ", kar = "ূ", isVowel = true),
        PhoneticToken("e", "এ", kar = "ে", isVowel = true),
        PhoneticToken("E", "এ", kar = "ে", isVowel = true),
        PhoneticToken("O", "ও", kar = "ো", isVowel = true),
        PhoneticToken("A", "আ", kar = "া", isVowel = true),

        // 1-char consonants
        PhoneticToken("k", "ক", isConsonant = true),
        PhoneticToken("K", "ক", isConsonant = true),
        PhoneticToken("g", "গ", isConsonant = true),
        PhoneticToken("G", "গ", isConsonant = true),
        PhoneticToken("c", "চ", isConsonant = true),
        PhoneticToken("C", "ছ", isConsonant = true),
        PhoneticToken("j", "জ", isConsonant = true),
        PhoneticToken("J", "ঝ", isConsonant = true),
        PhoneticToken("T", "ট", isConsonant = true),
        PhoneticToken("D", "ড", isConsonant = true),
        PhoneticToken("N", "ণ", isConsonant = true),
        PhoneticToken("t", "ত", isConsonant = true),
        PhoneticToken("d", "দ", isConsonant = true),
        PhoneticToken("n", "ন", isConsonant = true),
        PhoneticToken("p", "প", isConsonant = true),
        PhoneticToken("P", "প", isConsonant = true),
        PhoneticToken("f", "ফ", isConsonant = true),
        PhoneticToken("F", "ফ", isConsonant = true),
        PhoneticToken("b", "ব", isConsonant = true),
        PhoneticToken("B", "ব", isConsonant = true),
        PhoneticToken("v", "ভ", isConsonant = true),
        PhoneticToken("V", "ভ", isConsonant = true),
        PhoneticToken("m", "ম", isConsonant = true),
        PhoneticToken("M", "ম", isConsonant = true),
        PhoneticToken("z", "য", isConsonant = true),
        PhoneticToken("Z", "য", isConsonant = true),
        PhoneticToken("r", "র", isConsonant = true),
        PhoneticToken("R", "ড়", isConsonant = true),
        PhoneticToken("l", "ল", isConsonant = true),
        PhoneticToken("L", "ল", isConsonant = true),
        PhoneticToken("S", "ষ", isConsonant = true),
        PhoneticToken("s", "স", isConsonant = true),
        PhoneticToken("h", "হ", isConsonant = true),
        PhoneticToken("H", "হ", isConsonant = true),
        PhoneticToken("y", "য়", isConsonant = true),
        PhoneticToken("Y", "য়", isConsonant = true),
        PhoneticToken("w", "ও", isConsonant = false, isVowel = true),

        // Modifiers & Digits
        PhoneticToken("^", "ঁ", isModifier = true),
        PhoneticToken(":", "ঃ", isModifier = true),
        PhoneticToken("0", "০"),
        PhoneticToken("1", "১"),
        PhoneticToken("2", "২"),
        PhoneticToken("3", "৩"),
        PhoneticToken("4", "৪"),
        PhoneticToken("5", "৫"),
        PhoneticToken("6", "৬"),
        PhoneticToken("7", "৭"),
        PhoneticToken("8", "৮"),
        PhoneticToken("9", "৯")
    ).sortedByDescending { it.latin.length }

    private val tokenMap: Map<String, PhoneticToken> = tokens.associateBy { it.latin }

    /**
     * High-frequency everyday Banglish words mapped to preferred natural Bengali spellings,
     * resolving inherent-'o' vs 'ো'-kar and double-consonant ambiguities instantaneously.
     */
    private val curatedLexicon: Map<String, List<String>> = mapOf(
        "ami" to listOf("আমি", "অমি", "আমী"),
        "amar" to listOf("আমার", "অমর"),
        "amra" to listOf("আমরা"),
        "amader" to listOf("আমাদের"),
        "tumi" to listOf("তুমি"),
        "tomar" to listOf("তোমার"),
        "tomra" to listOf("তোমরা"),
        "tomader" to listOf("তোমাদের"),
        "apni" to listOf("আপনি"),
        "apnar" to listOf("আপনার"),
        "apnara" to listOf("আপনারা"),
        "kemon" to listOf("কেমন", "কেমোন"),
        "aso" to listOf("আছো", "আসো", "আছ"),
        "acho" to listOf("আছো", "আছ"),
        "achho" to listOf("আছো", "আছ"),
        "achi" to listOf("আছি"),
        "achhi" to listOf("আছি"),
        "bhalo" to listOf("ভালো", "ভাল"),
        "valo" to listOf("ভালো", "ভাল"),
        "valobashi" to listOf("ভালোবাসি", "ভালবাসি", "ভালোবাসী"),
        "bhalobashi" to listOf("ভালোবাসি", "ভালবাসি"),
        "valobasha" to listOf("ভালোবাসা", "ভালবাসা"),
        "bhalobasha" to listOf("ভালোবাসা", "ভালবাসা"),
        "bangla" to listOf("বাংলা", "বাঙলা", "বাঙ্গলা"),
        "bangladesh" to listOf("বাংলাদেশ"),
        "dhonnobad" to listOf("ধন্যবাদ", "ধন্নবাদ"),
        "dhonyobad" to listOf("ধন্যবাদ"),
        "khobor" to listOf("খবর"),
        "ki" to listOf("কি", "কী"),
        "keno" to listOf("কেন", "কেনো"),
        "kothay" to listOf("কোথায়", "কোথায়"),
        "kotha" to listOf("কথা", "কোথা"),
        "ekhon" to listOf("এখন"),
        "bondhu" to listOf("বন্ধু"),
        "sundor" to listOf("সুন্দর"),
        "shuvo" to listOf("শুভ"),
        "shubho" to listOf("শুভ"),
        "sokal" to listOf("সকাল"),
        "rat" to listOf("রাত"),
        "ratri" to listOf("রাত্রি"),
        "bikel" to listOf("বিকেল"),
        "dupur" to listOf("দুপুর"),
        "desh" to listOf("দেশ"),
        "mon" to listOf("মন"),
        "pran" to listOf("প্রাণ"),
        "haan" to listOf("হ্যাঁ"),
        "hya" to listOf("হ্যাঁ"),
        "ha" to listOf("হ্যাঁ", "হা"),
        "ji" to listOf("জি", "জী"),
        "na" to listOf("না"),
        "onek" to listOf("অনেক"),
        "koro" to listOf("করো", "কর"),
        "korchi" to listOf("করছি"),
        "korchhi" to listOf("করছি"),
        "jabo" to listOf("যাবো", "যাব"),
        "ashbo" to listOf("আসবো", "আসব"),
        "chai" to listOf("চাই"),
        "pari" to listOf("পারি"),
        "jani" to listOf("জানি"),
        "bujhi" to listOf("বুঝি"),
        "dekhi" to listOf("দেখি"),
        "shuni" to listOf("শুনি"),
        "khai" to listOf("খাই"),
        "chol" to listOf("চল", "চলো"),
        "cholo" to listOf("চলো", "চল"),
        "bari" to listOf("বাড়ি", "বাড়ি"),
        "ghor" to listOf("ঘর"),
        "akash" to listOf("আকাশ"),
        "nodi" to listOf("নদী"),
        "jol" to listOf("জল"),
        "pani" to listOf("পানি"),
        "boi" to listOf("বই"),
        "gaan" to listOf("গান"),
        "gan" to listOf("গান"),
        "kobita" to listOf("কবিতা"),
        "shomoy" to listOf("সময়", "সময়"),
        "somoy" to listOf("সময়", "সময়"),
        "din" to listOf("দিন"),
        "aj" to listOf("আজ"),
        "ajke" to listOf("আজকে"),
        "kal" to listOf("কাল"),
        "kalke" to listOf("কালকে"),
        "porikkhya" to listOf("পরীক্ষা"),
        "porikkha" to listOf("পরীক্ষা"),
        "shikkha" to listOf("শিক্ষা"),
        "bhasha" to listOf("ভাষা"),
        "vasa" to listOf("ভাষা"),
        "ma" to listOf("মা"),
        "baba" to listOf("বাবা"),
        "bhai" to listOf("ভাই"),
        "vai" to listOf("ভাই"),
        "bon" to listOf("বোন"),
        "chele" to listOf("ছেলে"),
        "meye" to listOf("মেয়ে", "মেয়ে"),
        "manush" to listOf("মানুষ"),
        "jibon" to listOf("জীবন"),
        "shopno" to listOf("স্বপ্ন"),
        "sopno" to listOf("স্বপ্ন"),
        "khushi" to listOf("খুশি"),
        "dukkho" to listOf("দুঃখ"),
        "sotti" to listOf("সত্যি"),
        "kosto" to listOf("কষ্ট"),
        "onurodh" to listOf("অনুরোধ"),
        "shagotom" to listOf("স্বাগতম")
    )

    data class ConversionResult(
        val primary: String,
        val candidates: List<String>
    )

    fun convert(rawRoman: String): ConversionResult {
        if (rawRoman.isEmpty()) {
            return ConversionResult(primary = "", candidates = emptyList())
        }

        val normalizedLower = rawRoman.lowercase()
        val ordered = LinkedHashSet<String>()

        // 1. Curated everyday Banglish dictionary exact match
        curatedLexicon[normalizedLower]?.forEach { ordered.add(it) }

        // 2. Standard rule-based Avro phonetic transliteration
        val standard = transliterateRuleBased(rawRoman, oAsKar = false, ngAsAnusvara = true)
        if (standard.isNotEmpty()) ordered.add(standard)

        // 3. Natural Banglish 'o' -> 'ো'-kar variant (e.g., valo -> ভালো, cholo -> চলো)
        val oKarVariant = transliterateRuleBased(rawRoman, oAsKar = true, ngAsAnusvara = true)
        if (oKarVariant.isNotEmpty()) ordered.add(oKarVariant)

        // 4. Conjunct / 'ং' vs 'ঙ' / 'ঙ্গ' variants if applicable
        if (normalizedLower.contains("ng")) {
            val ngVariant = transliterateRuleBased(rawRoman, oAsKar = false, ngAsAnusvara = false)
            if (ngVariant.isNotEmpty()) ordered.add(ngVariant)
        }
        if (normalizedLower.contains("oo")) {
            val ooVariant = transliterateRuleBased(rawRoman.replace("oo", "uu"), oAsKar = false, ngAsAnusvara = true)
            if (ooVariant.isNotEmpty()) ordered.add(ooVariant)
        }
        if (normalizedLower.contains("t") || normalizedLower.contains("d")) {
            val swapped = rawRoman
                .replace('t', 'T')
                .replace('d', 'D')
            val retroVariant = transliterateRuleBased(swapped, oAsKar = false, ngAsAnusvara = true)
            if (retroVariant.isNotEmpty()) ordered.add(retroVariant)
        }

        // 5. Prefix-assisted hints while the user is mid-word
        if (ordered.size < 4 && normalizedLower.length >= 2) {
            curatedLexicon.entries
                .asSequence()
                .filter { it.key.startsWith(normalizedLower) && it.key != normalizedLower }
                .take(3)
                .forEach { entry ->
                    entry.value.firstOrNull()?.let { ordered.add(it) }
                }
        }

        // Always keep raw Roman input as the final escape-hatch candidate
        val topBengali = ordered.take(5)
        val candidates = (topBengali + rawRoman).distinct()
        val primary = candidates.firstOrNull() ?: rawRoman
        return ConversionResult(primary = primary, candidates = candidates)
    }

    /**
     * Core Avro finite-state longest-match transliterator with kar attachment and
     * automatic hosonto (`্`) conjunct synthesis between adjacent consonants.
     */
    fun transliterateRuleBased(
        input: String,
        oAsKar: Boolean = false,
        ngAsAnusvara: Boolean = true
    ): String {
        val sb = StringBuilder()
        var i = 0
        var prevWasConsonant = false
        var prevEndedWithVowel = false

        while (i < input.length) {
            val match = findLongestToken(input, i)
            if (match == null) {
                val ch = input[i]
                sb.append(ch)
                prevWasConsonant = false
                prevEndedWithVowel = false
                i++
                continue
            }

            when {
                match.isVowel -> {
                    when {
                        match.latin == "o" && prevWasConsonant -> {
                            if (oAsKar && i + 1 <= input.length) {
                                sb.append("ো")
                            }
                            // else inherent vowel: omit kar
                        }
                        match.latin == "a" && i == 0 -> {
                            sb.append("আ")
                        }
                        match.latin == "a" && prevEndedWithVowel -> {
                            sb.append("আ")
                        }
                        prevWasConsonant -> {
                            sb.append(match.kar ?: match.bengali)
                        }
                        else -> {
                            sb.append(match.bengali)
                        }
                    }
                    prevWasConsonant = false
                    prevEndedWithVowel = true
                }

                match.isConsonant -> {
                    val isJophola = (match.latin == "y" || match.latin == "Y" || match.latin == "Z")
                    val isRefOrRophola = match.latin == "r"
                    val isBophola = match.latin == "w"

                    if (prevWasConsonant) {
                        when {
                            isJophola -> {
                                sb.append("্য")
                            }
                            isRefOrRophola -> {
                                sb.append("্র")
                            }
                            isBophola -> {
                                sb.append("্ব")
                            }
                            else -> {
                                sb.append("্")
                                sb.append(match.bengali)
                            }
                        }
                    } else {
                        sb.append(match.bengali)
                    }
                    prevWasConsonant = true
                    prevEndedWithVowel = false
                }

                match.latin == "ng" -> {
                    if (ngAsAnusvara) {
                        sb.append("ং")
                        prevWasConsonant = false
                    } else {
                        if (prevWasConsonant) sb.append("্")
                        sb.append("ঙ")
                        prevWasConsonant = true
                    }
                    prevEndedWithVowel = false
                }

                else -> {
                    sb.append(match.bengali)
                    prevWasConsonant = false
                    prevEndedWithVowel = false
                }
            }

            i += match.latin.length
        }

        return sb.toString()
    }

    private fun findLongestToken(input: String, startIndex: Int): PhoneticToken? {
        val maxLen = minOf(4, input.length - startIndex)
        for (len in maxLen downTo 1) {
            val slice = input.substring(startIndex, startIndex + len)
            val exact = tokenMap[slice]
            if (exact != null) return exact
            if (len > 1) {
                val lower = tokenMap[slice.lowercase()]
                if (lower != null) return lower
            }
        }
        return null
    }
}
