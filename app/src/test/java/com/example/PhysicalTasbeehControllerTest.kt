package com.example

import com.example.ui.tasbeeh.PhysicalTasbeehController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicalTasbeehControllerTest {

    @Test
    fun allSevenBeadMovementsAdvanceSequentiallyAndComplete() {
        val controller = PhysicalTasbeehController()
        assertEquals("0/7", controller.progressLabel)
        assertFalse(controller.isCompleted)

        for (step in 0 until 7) {
            val moving = controller.tryStartNextBead()
            assertEquals("Expected bead index $step on tap ${step + 1}", step, moving)
            assertTrue(controller.isAnimating)

            // Double taps while bead is moving must be ignored
            assertNull("Accidental repeat tap should be ignored", controller.tryStartNextBead())

            val finishedAll = controller.finishBeadMovement(step)
            assertEquals("${step + 1}/7", controller.progressLabel)
            assertFalse(controller.isAnimating)
            assertEquals(step == 6, finishedAll)
        }

        assertTrue(controller.isCompleted)
        assertEquals(7, controller.completedCount)
        assertNull("Extra tap after completion must be ignored", controller.tryStartNextBead())
    }

    @Test
    fun beadAnglesMoveMonotonicallyClockwiseAcrossTopString() {
        for (index in 0 until PhysicalTasbeehController.TOTAL_BEADS) {
            val start = PhysicalTasbeehController.beadAngleOnStringDeg(index, 0f)
            val mid = PhysicalTasbeehController.beadAngleOnStringDeg(index, 0.5f)
            val end = PhysicalTasbeehController.beadAngleOnStringDeg(index, 1f)
            assertTrue("Bead $index should move clockwise", start < mid && mid < end)
        }
    }

    @Test
    fun restoreIntermediateProgressResumesAtNextBead() {
        val controller = PhysicalTasbeehController()
        controller.restoreCount(3)
        assertEquals("3/7", controller.progressLabel)
        assertEquals(3, controller.tryStartNextBead())
    }

    @Test
    fun resetClearsBackToZero() {
        val controller = PhysicalTasbeehController(initialCompletedCount = 7)
        assertTrue(controller.isCompleted)
        controller.reset()
        assertEquals("0/7", controller.progressLabel)
        assertFalse(controller.isCompleted)
        assertEquals(0, controller.tryStartNextBead())
    }

    @Test
    fun rotatingDhikrCatalogContainsExactSixOrderedEntries() {
        val items = com.example.ui.tasbeeh.RotatingDhikrCatalog.items
        assertEquals(6, items.size)
        assertEquals(
            listOf(
                "SubhanAllah",
                "Durood Shareef",
                "Alhamdulillah",
                "Allahu Akbar",
                "Astaghfirullah",
                "La ilaha illallah"
            ),
            items.map { it.englishTitle }
        )
        assertEquals(
            listOf(
                "سبحان اللہ",
                "درود شریف",
                "الحمدللہ",
                "اللہ اکبر",
                "استغفراللہ",
                "لا الٰہ الا اللہ"
            ),
            items.map { it.urduText }
        )
        items.forEachIndexed { idx, item ->
            assertEquals(idx, item.index)
            assertTrue(item.arabicText.isNotBlank())
            assertTrue(item.meaning.isNotBlank())
        }
    }

    @Test
    fun rotatingDhikrSequenceStartsAtZeroAndWrapsAfterSixth() {
        val catalog = com.example.ui.tasbeeh.RotatingDhikrCatalog
        assertEquals(0, catalog.nextIndexAfter(-1)) // Very first launch -> SubhanAllah
        assertEquals(1, catalog.nextIndexAfter(0))  // -> Durood Shareef
        assertEquals(2, catalog.nextIndexAfter(1))  // -> Alhamdulillah
        assertEquals(3, catalog.nextIndexAfter(2))  // -> Allahu Akbar
        assertEquals(4, catalog.nextIndexAfter(3))  // -> Astaghfirullah
        assertEquals(5, catalog.nextIndexAfter(4))  // -> La ilaha illallah
        assertEquals(0, catalog.nextIndexAfter(5))  // -> Loops back to SubhanAllah
    }

    @Test
    fun finishingWrongOrDuplicateBeadIndexIsIgnored() {
        val controller = PhysicalTasbeehController()
        val moving = controller.tryStartNextBead()
        assertEquals(0, moving)
        // Wrong bead index cannot advance state
        assertFalse(controller.finishBeadMovement(1))
        assertEquals(0, controller.completedCount)
        assertTrue(controller.isAnimating)
        // Correct bead index advances exactly once
        assertFalse(controller.finishBeadMovement(0))
        assertEquals(1, controller.completedCount)
        // Replaying completion for same bead index cannot double count
        assertFalse(controller.finishBeadMovement(0))
        assertEquals(1, controller.completedCount)
    }
}
