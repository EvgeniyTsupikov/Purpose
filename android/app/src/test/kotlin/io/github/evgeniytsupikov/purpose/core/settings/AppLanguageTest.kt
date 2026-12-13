package io.github.evgeniytsupikov.purpose.core.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppLanguageTest {

    @Test
    fun `supported codes are accepted in any case and with spaces`() {
        assertEquals("ru", AppLanguage.parse("ru"))
        assertEquals("de", AppLanguage.parse(" DE "))
        assertEquals("uk", AppLanguage.parse("Uk"))
        assertEquals("en", AppLanguage.parse("en"))
    }

    @Test
    fun `unknown, empty or missing codes are refused`() {
        assertNull(AppLanguage.parse("fr"))
        assertNull(AppLanguage.parse(""))
        assertNull(AppLanguage.parse(null))
    }
}
