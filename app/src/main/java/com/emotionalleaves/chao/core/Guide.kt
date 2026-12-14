package com.emotionalleaves.chao.core

/** Reference material for the Guide tab. Each entry has something to hear. */
object Guide {
    data class Tone(val name: String, val mark: String, val how: String, val example: String, val meaning: String)
    data class Sound(val letters: String, val sayLike: String, val example: String, val meaning: String)
    data class Pronoun(val who: String, val callThem: String, val callYourself: String)
    data class Regional(val en: String, val north: String, val south: String)

    val tonesIntro = "Vietnamese has six tones. The same syllable with a different tone is a different word, " +
        "so \"ma\" can mean ghost, but, mother, grave, horse or rice seedling. Tap each one and copy the voice. " +
        "In the South, hỏi and ngã sound almost the same."

    val tones = listOf(
        Tone("ngang", "no mark", "Flat and level, middle of your voice. Like holding a note.", "ma", "ghost"),
        Tone("huyền", "à", "Low and falling gently, relaxed. Like a calm sigh.", "mà", "but"),
        Tone("sắc", "á", "High and rising sharply. Like a surprised \"huh?\"", "má", "mother (South), cheek"),
        Tone("hỏi", "ả", "Dips down then comes back up. Like a doubtful question.", "mả", "grave, tomb"),
        Tone("ngã", "ã", "Rises with a little catch or break in the middle.", "mã", "horse; code"),
        Tone("nặng", "ạ", "Low, heavy and cut off short. Like a quick drop.", "mạ", "rice seedling"),
    )

    val tonePairs = listOf(
        "bán" to "to sell", "bàn" to "table", "bạn" to "friend",
        "cá" to "fish", "cà" to "eggplant", "ca" to "to sing",
    )

    val soundsIntro = "Most letters sound close to English. These are the ones that trip people up. " +
        "Northern and Southern accents differ, and the app's voice is usually Northern."

    val sounds = listOf(
        Sound("đ", "a normal English d", "đi", "to go"),
        Sound("d, gi", "z in the North, y in the South", "dạ", "yes (polite)"),
        Sound("r", "z in the North, r in the South", "rau", "vegetables"),
        Sound("x", "s", "xa", "far"),
        Sound("s", "s, or sh in the South", "sáu", "six"),
        Sound("ch, tr", "ch (tr is a harder ch in the South)", "chợ", "market"),
        Sound("nh", "ny, like in canyon", "nhà", "house"),
        Sound("ng, ngh", "ng like in singer, even at the start", "ngon", "delicious"),
        Sound("kh", "a breathy k, like Scottish loch", "khỏe", "well, healthy"),
        Sound("ph", "f", "phở", "pho"),
        Sound("th", "t with a puff of air, never like \"the\"", "thích", "to like"),
        Sound("t", "t with no puff of air, like in \"stop\"", "tôi", "I, me"),
        Sound("ư", "oo with your lips spread in a smile", "những", "(plural marker)"),
        Sound("ơ", "uh, like in \"fur\" with no r", "cơm", "rice"),
        Sound("â", "a shorter ơ", "cần", "to need"),
        Sound("ô", "a pure o, like in \"go\" without the w", "tôi", "I, me"),
        Sound("o", "aw, like in \"law\"", "no", "full"),
        Sound("ê", "a pure ay, like in \"hey\" without the y", "mệt", "tired"),
        Sound("e", "eh, like in \"bed\" but more open", "em", "younger person"),
    )

    val pronounsIntro = "Vietnamese uses family words for \"you\" and \"I\", chosen by age. " +
        "It sounds complicated but it's mostly: older than me, younger than me, or same age. " +
        "If you're unsure, ask \"Tôi nên gọi bạn là gì?\" (What should I call you?). People appreciate it."

    val pronouns = listOf(
        Pronoun("A friend about your age", "bạn", "tôi or mình"),
        Pronoun("A man a little older than you", "anh", "em"),
        Pronoun("A woman a little older than you", "chị", "em"),
        Pronoun("Someone younger than you", "em", "anh (if you're a man) or chị (if you're a woman)"),
        Pronoun("A woman around your parents' age", "cô", "cháu"),
        Pronoun("A man younger than your parents", "chú", "cháu"),
        Pronoun("Someone older than your parents", "bác", "cháu"),
        Pronoun("An elderly man or woman", "ông or bà", "cháu"),
    )

    val regionalIntro = "Your friend may be from the North (Hà Nội) or the South (Sài Gòn). " +
        "Some everyday words differ. Both are correct, so use whichever your friend uses."

    val regional = listOf(
        Regional("yes (polite)", "vâng", "dạ"),
        Regional("dad", "bố", "ba"),
        Regional("pork", "thịt lợn", "thịt heo"),
        Regional("thousand", "nghìn", "ngàn"),
        Regional("expensive", "đắt", "mắc"),
        Regional("bowl", "bát", "chén"),
        Regional("spoon", "thìa", "muỗng"),
        Regional("how, why", "thế nào", "sao"),
        Regional("to be sick", "ốm", "bệnh"),
        Regional("pineapple", "dứa", "thơm"),
    )
}
