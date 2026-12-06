package com.neerukudi.reminder

import kotlin.random.Random

/**
 * Kannada reminder lines. {name} is replaced with the user's name.
 * Edit, add or remove lines freely — or add your own from the app screen.
 */
object Messages {

    enum class Slot { FIRST, MIDDLE, LAST }

    private const val DEFAULT_NAME = "ಗೆಳೆಯರೇ"

    /** First reminder of the day. */
    private val MORNING = listOf(
        "ಶುಭೋದಯ {name}! ಹೊಸ ದಿನ, ಹೊಸ ಹುರುಪು. ಮೊದಲು ಒಂದು ಲೋಟ ನೀರು ಕುಡಿದು ದಿನ ಶುರು ಮಾಡೋಣ!",
        "ಎದ್ದೇಳಿ {name}! ಸೂರ್ಯ ಕೂಡ ಎದ್ದಿದ್ದಾನೆ, ನಿಮ್ಮ ಹೊಟ್ಟೆ ನೀರು ಕೇಳ್ತಿದೆ. ಒಂದು ಲೋಟ ನೀರು ಪ್ಲೀಸ್!",
        "ಗುಡ್ ಮಾರ್ನಿಂಗ್ {name}! ಕಾಫಿಗಿಂತ ಮುಂಚೆ ಒಂದು ಲೋಟ ನೀರು. ಇವತ್ತು ನೀವೇ ಸೂಪರ್ ಸ್ಟಾರ್!"
    )

    /** Last reminder of the day. */
    private val NIGHT = listOf(
        "{name}, ಇದು ಇವತ್ತಿನ ಕೊನೆಯ ನೀರಿನ ಕರೆ! ಒಂದು ಲೋಟ ಕುಡಿದು, ಸಿಹಿ ಕನಸು ಕಾಣಿ. ಶುಭ ರಾತ್ರಿ!",
        "ಶಭಾಷ್ {name}! ಇವತ್ತು ಚೆನ್ನಾಗಿ ನೀರು ಕುಡಿದಿದ್ದೀರಿ. ಕೊನೆಯ ಒಂದು ಲೋಟ, ಆಮೇಲೆ ಆರಾಮಾಗಿ ನಿದ್ದೆ!"
    )

    /** Every other reminder: joyful, funny, healthy. */
    private val REGULAR = listOf(
        "ನಮಸ್ಕಾರ {name}! ನೀರು ಕುಡಿಯುವ ಸಮಯ ಆಯ್ತು. ಒಂದು ಲೋಟ ನೀರು ಕುಡಿದು ಫ್ರೆಶ್ ಆಗಿ!",
        "ಹಲೋ {name}! ನಿಮ್ಮ ಕಿಡ್ನಿ ಈಗಷ್ಟೇ ಫೋನ್ ಮಾಡಿತ್ತು. ಅರ್ಜೆಂಟ್ ಆಗಿ ಒಂದು ಲೋಟ ನೀರು ಬೇಕಂತೆ!",
        "{name}, ನೀವು ಒಣಗಿದ ಹಪ್ಪಳ ಆಗೋದು ಬೇಡ! ಬೇಗ ಒಂದು ಲೋಟ ನೀರು ಕುಡಿಯಿರಿ.",
        "ಅಯ್ಯಯ್ಯೋ {name}! ಒಂಟೆ ಕೂಡ ನಿಮಗಿಂತ ಜಾಸ್ತಿ ನೀರು ಕುಡಿಯುತ್ತೆ ಅಂತ ಸುದ್ದಿ. ಬನ್ನಿ, ಒಂದು ಲೋಟ ಕುಡಿದು ಒಂಟೆಯನ್ನು ಸೋಲಿಸೋಣ!",
        "ಡಿಂಗ್ ಡಾಂಗ್! {name}, ನೀರಿನ ಡೆಲಿವರಿ ಬಂದಿದೆ. ಸಹಿ ಬೇಡ, ಒಂದು ಲೋಟ ಕುಡಿದರೆ ಸಾಕು!",
        "ಓಯ್ {name}! ಮೊಬೈಲ್‌ಗೆ ದಿನಾ ಚಾರ್ಜ್ ಮಾಡ್ತೀರಿ, ನಿಮ್ಮನ್ನ ಯಾರು ಚಾರ್ಜ್ ಮಾಡೋದು? ಒಂದು ಲೋಟ ನೀರು, ನೂರು ಪರ್ಸೆಂಟ್ ಚಾರ್ಜ್!",
        "ಬ್ರೇಕಿಂಗ್ ನ್ಯೂಸ್! {name} ಇನ್ನೂ ನೀರು ಕುಡಿದಿಲ್ಲ ಅಂತ ಮಾಹಿತಿ ಬಂದಿದೆ. ತಕ್ಷಣ ಒಂದು ಲೋಟ ಕುಡಿದು ಈ ಸುದ್ದಿ ಸುಳ್ಳು ಮಾಡಿ!",
        "{name}, ಗಿಡಕ್ಕೆ ನೀರು ಹಾಕಿದರೆ ಹೂ ಅರಳುತ್ತೆ. ನೀವು ನೀರು ಕುಡಿದರೆ ನಗು ಅರಳುತ್ತೆ! ಒಂದು ಲೋಟ ಆಗಲಿ.",
        "ಶುಭ ಸಮಾಚಾರ {name}! ಒಂದು ಲೋಟ ನೀರಿಗೆ ಜಿ ಎಸ್ ಟಿ ಇಲ್ಲ, ಬಿಲ್ ಇಲ್ಲ. ಉಚಿತ ಆರೋಗ್ಯ, ಈಗಲೇ ಕುಡಿಯಿರಿ!",
        "{name}, ಮೀನು ನೀರಲ್ಲೇ ಖುಷಿಯಾಗಿರುತ್ತೆ. ನೀವು ನೀರು ಕುಡಿದು ಖುಷಿಯಾಗಿರಿ! ಒಂದು ಲೋಟ, ಒಂದು ನಗು.",
        "ಹೇ {name}! ಒಂದು ಲೋಟ ನೀರು ಕುಡಿಯಿರಿ, ಆಮೇಲೆ ಒಂದು ದೊಡ್ಡ ನಗು ಕೊಡಿ. ಡಬಲ್ ಆರೋಗ್ಯ ಗ್ಯಾರಂಟಿ!",
        "{name}, ಕಾಫಿ ಟೀ ಎಲ್ಲಾ ಆಮೇಲೆ. ಮೊದಲು ನೀರು, ಆಮೇಲೆ ಜೋರು!",
        "ಗಮನಿಸಿ {name}! ನಿಮ್ಮ ಮೆದುಳಿನಲ್ಲಿ ತುಂಬಾ ನೀರಿದೆ. ಐಡಿಯಾಗಳು ಒಣಗಿ ಹೋಗೋ ಮುಂಚೆ ಒಂದು ಲೋಟ ಕುಡಿಯಿರಿ!",
        "{name}, ನೀರು ಕುಡಿದರೆ ಹೀರೋ, ಮರೆತರೆ ಜೀರೋ! ನೀವು ಹೀರೋ ತಾನೆ? ಒಂದು ಲೋಟ ಕುಡಿಯಿರಿ.",
        "ಟ್ರಿಣ್ ಟ್ರಿಣ್! {name}, ಇದು ನಿಮ್ಮ ಆರೋಗ್ಯದ ಕರೆ. ಒಂದು ಲೋಟ ನೀರು ಕುಡಿದು ಕಾಲ್ ಕಟ್ ಮಾಡಿ!",
        "{name}, ಒಂದು ಲೋಟ ನೀರು ಕುಡಿದರೆ ಮುಖ ಹೊಳೆಯುತ್ತೆ, ಮನಸ್ಸು ಕುಣಿಯುತ್ತೆ. ಇನ್ನೇಕೆ ತಡ?",
        "ಏನ್ {name}, ಕೆಲಸದಲ್ಲಿ ಮುಳುಗಿ ನೀರು ಮರೆತುಬಿಟ್ರಾ? ಕೆಲಸ ಕಾಯುತ್ತೆ, ನೀರು ಕಾಯಲ್ಲ! ಒಂದು ಲೋಟ ಕುಡಿಯಿರಿ.",
        "{name}, ನಿಮ್ಮ ಲೋಟ ಬೇಜಾರಲ್ಲಿದೆ, ಯಾರೂ ಅದನ್ನ ಬಳಸ್ತಿಲ್ಲ ಅಂತ. ಪಾಪ, ಒಂದು ಸಲ ತುಂಬಿಸಿ ಕುಡಿಯಿರಿ!",
        "ಹೊಸ ಸಂಶೋಧನೆ {name}! ನೀರು ಕುಡಿದವರು ಹತ್ತು ಪಟ್ಟು ಚೆನ್ನಾಗಿ ಕಾಣ್ತಾರಂತೆ. ಸುಮ್ಮನೆ ತಮಾಷೆ, ಆದರೂ ಕುಡಿದು ನೋಡಿ!",
        "{name}, ಬಾಯಾರಿಕೆ ಆಗೋವರೆಗೂ ಕಾಯಬೇಡಿ. ನೀರು ಕುಡಿಯೋದು ಟ್ರೆಂಡ್, ಆರೋಗ್ಯವೇ ನಿಮ್ಮ ಬೆಸ್ಟ್ ಫ್ರೆಂಡ್!"
    )

    fun slotFor(p: Prefs, minuteOfDay: Int): Slot {
        val half = p.intervalMin / 2
        return when {
            minuteOfDay < p.startMin + half -> Slot.FIRST
            minuteOfDay > p.endMin - half -> Slot.LAST
            else -> Slot.MIDDLE
        }
    }

    fun build(p: Prefs, slot: Slot): String {
        val pool = when (slot) {
            Slot.FIRST -> MORNING
            Slot.LAST -> NIGHT
            Slot.MIDDLE -> REGULAR + custom(p.customMessages)
        }
        var idx = Random.nextInt(pool.size)
        if (slot == Slot.MIDDLE) {
            if (pool.size > 1 && idx == p.lastMessageIndex) idx = (idx + 1) % pool.size
            p.lastMessageIndex = idx
        }
        return fill(pool[idx], p.name)
    }

    /** A random line for the "Test voice" button, using what's currently typed on screen. */
    fun preview(name: String, customText: String): String {
        val pool = REGULAR + custom(customText)
        return fill(pool[Random.nextInt(pool.size)], name)
    }

    private fun custom(text: String): List<String> =
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }
            .map { if (it.contains("{name}")) it else "{name}, $it" }

    private fun fill(template: String, name: String): String =
        template.replace("{name}", name.trim().ifBlank { DEFAULT_NAME })
}
