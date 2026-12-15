package com.ravy.caltrack

import com.ravy.caltrack.core.formatAmount
import com.ravy.caltrack.core.isValidDateTime
import com.ravy.caltrack.core.toDecimalOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputUtilsTest {

    @Test
    fun `decimal accepts comma and dot`() {
        assertEquals(1.5, "1,5".toDecimalOrNull()!!, 0.0)
        assertEquals(1.5, " 1.5 ".toDecimalOrNull()!!, 0.0)
    }

    @Test
    fun `decimal rejects text and infinity`() {
        assertNull("abc".toDecimalOrNull())
        assertNull("".toDecimalOrNull())
        assertNull("Infinity".toDecimalOrNull())
    }

    @Test
    fun `date time must be ISO with two digit hour`() {
        assertTrue(isValidDateTime("2026-12-14T08:30"))
        assertTrue(isValidDateTime("2026-12-14T08:30:15"))
        assertFalse(isValidDateTime("2026-12-14T9:00"))
        assertFalse(isValidDateTime("2026-12-14 08:30"))
        assertFalse(isValidDateTime("kemarin"))
    }

    @Test
    fun `amount drops trailing zero only for whole numbers`() {
        assertEquals("1", 1.0.formatAmount())
        assertEquals("170", 170.0.formatAmount())
        assertEquals("1.5", 1.5.formatAmount())
    }
}
