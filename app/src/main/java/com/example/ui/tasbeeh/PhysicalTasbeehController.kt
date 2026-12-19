package com.example.ui.tasbeeh

/**
 * Represents one entry in the rotating 6-Dhikr fresh-launch unlock sequence.
 */
data class RotatingDhikrItem(
    val index: Int,
    val id: String,
    val englishTitle: String,
    val arabicText: String,
    val urduText: String,
    val transliteration: String,
    val meaning: String
)

/**
 * Ordered catalog of the 6 rotating Islamic Dhikr phrases shown on fresh app launches.
 * After index 5 (La ilaha illallah), the sequence loops cleanly back to index 0 (SubhanAllah).
 */
object RotatingDhikrCatalog {
    const val TOTAL_COUNT = 6

    val items: List<RotatingDhikrItem> = listOf(
        RotatingDhikrItem(
            index = 0,
            id = "subhanallah",
            englishTitle = "SubhanAllah",
            arabicText = "سُبْحَانَ اللَّهِ",
            urduText = "سبحان اللہ",
            transliteration = "SubhanAllah",
            meaning = "Glory be to Allah"
        ),
        RotatingDhikrItem(
            index = 1,
            id = "durood_shareef",
            englishTitle = "Durood Shareef",
            arabicText = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ",
            urduText = "درود شریف",
            transliteration = "Allahumma Salli Ala Muhammad",
            meaning = "Peace and blessings upon Prophet Muhammad ﷺ"
        ),
        RotatingDhikrItem(
            index = 2,
            id = "alhamdulillah",
            englishTitle = "Alhamdulillah",
            arabicText = "الْحَمْدُ لِلَّهِ",
            urduText = "الحمدللہ",
            transliteration = "Alhamdulillah",
            meaning = "All praise and gratitude belong to Allah"
        ),
        RotatingDhikrItem(
            index = 3,
            id = "allahu_akbar",
            englishTitle = "Allahu Akbar",
            arabicText = "اللَّهُ أَكْبَرُ",
            urduText = "اللہ اکبر",
            transliteration = "Allahu Akbar",
            meaning = "Allah is the Greatest"
        ),
        RotatingDhikrItem(
            index = 4,
            id = "astaghfirullah",
            englishTitle = "Astaghfirullah",
            arabicText = "أَسْتَغْفِرُ اللَّهَ",
            urduText = "استغفراللہ",
            transliteration = "Astaghfirullah",
            meaning = "I seek forgiveness from Allah"
        ),
        RotatingDhikrItem(
            index = 5,
            id = "la_ilaha_illallah",
            englishTitle = "La ilaha illallah",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            urduText = "لا الٰہ الا اللہ",
            transliteration = "La ilaha illallah",
            meaning = "There is no god worthy of worship except Allah"
        )
    )

    /**
     * Computes the next Dhikr index to present on a fresh launch given the last completed index.
     * -1 (no previous completion) always starts at index 0 (SubhanAllah).
     * Index 5 wraps around to index 0.
     */
    fun nextIndexAfter(lastCompletedIndex: Int): Int {
        if (lastCompletedIndex < 0) return 0
        return (lastCompletedIndex + 1).mod(TOTAL_COUNT)
    }

    fun dhikrAt(index: Int): RotatingDhikrItem = items[index.mod(TOTAL_COUNT)]
}

/**
 * Pure state machine governing the 7-bead physical Tasbeeh unlock interaction.
 * Guarantees strictly one bead moves per valid tap and prevents accidental double counting.
 */
class PhysicalTasbeehController(
    initialCompletedCount: Int = 0
) {
    var completedCount: Int = initialCompletedCount.coerceIn(0, TOTAL_BEADS)
        private set

    var activeMovingBeadIndex: Int? = null
        private set

    val isAnimating: Boolean
        get() = activeMovingBeadIndex != null

    val isCompleted: Boolean
        get() = completedCount >= TOTAL_BEADS && activeMovingBeadIndex == null

    val progressLabel: String
        get() = "$completedCount/$TOTAL_BEADS"

    /**
     * Attempts to begin moving the next resting bead along the circular Tasbeeh string.
     * Returns the 0-based index of the bead to animate (0..6), or null if a bead is already
     * in motion or all 7 beads are already completed.
     */
    fun tryStartNextBead(): Int? {
        if (isAnimating || completedCount >= TOTAL_BEADS) {
            return null
        }
        val nextIndex = completedCount
        activeMovingBeadIndex = nextIndex
        return nextIndex
    }

    /**
     * Commits completion of the animated bead movement.
     * Returns true iff the 7th (final) bead just completed.
     */
    fun finishBeadMovement(beadIndex: Int): Boolean {
        if (activeMovingBeadIndex != beadIndex) return false
        completedCount = (beadIndex + 1).coerceIn(0, TOTAL_BEADS)
        activeMovingBeadIndex = null
        return completedCount == TOTAL_BEADS
    }

    /**
     * Restores persisted count from DataStore safely when idle.
     */
    fun restoreCount(savedCount: Int) {
        if (!isAnimating) {
            completedCount = savedCount.coerceIn(0, TOTAL_BEADS)
        }
    }

    fun reset() {
        completedCount = 0
        activeMovingBeadIndex = null
    }

    companion object {
        const val TOTAL_BEADS = 7

        // Resting angles (degrees, standard screen coords where 0=right, 90=bottom, 180=left, 270=top)
        const val TOP_SEPARATOR_DEG = 270f
        const val IMAM_BEAD_DEG = 90f
        private const val BEAD_STEP_DEG = 17.5f
        private const val FIRST_WAITING_DEG = 250f
        private const val FIRST_COUNTED_DEG = 393f // 33° (right-bottom near Imam)

        fun waitingAngleDeg(index: Int): Float =
            FIRST_WAITING_DEG - (index.coerceIn(0, TOTAL_BEADS - 1) * BEAD_STEP_DEG)

        fun countedAngleDeg(index: Int): Float =
            FIRST_COUNTED_DEG - (index.coerceIn(0, TOTAL_BEADS - 1) * BEAD_STEP_DEG)

        /**
         * Returns the exact circular string angle (degrees) for bead [index] given its animation
         * progress [0f = waiting stack on left, 1f = counted stack on right].
         * All beads travel smoothly clockwise across the top (270°) along the continuous cord.
         */
        fun beadAngleOnStringDeg(index: Int, progress: Float): Float {
            val clamped = progress.coerceIn(0f, 1f)
            val start = waitingAngleDeg(index)
            val end = countedAngleDeg(index)
            return start + (end - start) * clamped
        }
    }
}
