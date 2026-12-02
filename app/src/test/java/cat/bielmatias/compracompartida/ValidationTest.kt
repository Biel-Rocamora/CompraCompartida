package cat.bielmatias.compracompartida

import cat.bielmatias.compracompartida.domain.Validation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ValidationTest {
    @Test fun trimsName() { assertEquals("Llet", Validation.name("  Llet  ", 100, "un nom")) }
    @Test fun rejectsBlankName() {
        for (value in listOf("", "   ", "\t", "\n", "\u2003")) {
            assertThrows(IllegalArgumentException::class.java) { Validation.name(value, 100, "un nom") }
        }
    }
    @Test fun rejectsMultilineName() {
        assertThrows(IllegalArgumentException::class.java) { Validation.name("Llet\nPa", 100, "un nom") }
    }
    @Test fun enforcesNameLimit() {
        assertEquals(40, Validation.name("a".repeat(40), 40, "un nom").length)
        assertThrows(IllegalArgumentException::class.java) { Validation.name("a".repeat(41), 40, "un nom") }
    }
    @Test fun preservesAccentsAndPunctuation() {
        assertEquals("Fruita d'estiu", Validation.name("Fruita d'estiu", 40, "un nom"))
        assertEquals("Làctics", Validation.name("Làctics", 40, "un nom"))
    }
    @Test fun validatesEmailWithoutChangingCase() {
        assertEquals("Biel@example.com", Validation.email(" Biel@example.com "))
        for (value in listOf("", "biel", "a@", "a@@b.cat", "a b@c.cat")) {
            assertThrows(IllegalArgumentException::class.java) { Validation.email(value) }
        }
    }
    @Test fun rejectsShortOrDifferentPasswords() {
        assertThrows(IllegalArgumentException::class.java) { Validation.registrationPassword("12345", "12345") }
        assertThrows(IllegalArgumentException::class.java) { Validation.registrationPassword("123456", "654321") }
        Validation.registrationPassword("abcdef", "abcdef")
    }
    @Test fun doesNotTrimPasswords() { Validation.registrationPassword(" abcd ", " abcd ") }
    @Test fun validatesUserCode() {
        assertEquals("abc-123", Validation.uid(" abc-123 "))
        assertEquals(128, Validation.uid("a".repeat(128)).length)
        for (uid in listOf("", " ", "ab/c", "ab c", "a\n", "a".repeat(129))) {
            assertThrows(IllegalArgumentException::class.java) { Validation.uid(uid) }
        }
    }
    @Test fun normalizesDuplicateTags() {
        assertEquals(listOf("Bonpreu", "Oferta"), Validation.tags(listOf(" Bonpreu ", "bonpreu", "Oferta")))
    }
    @Test fun validatesTagCountAndLength() {
        assertThrows(IllegalArgumentException::class.java) { Validation.tags((1..6).map { "Botiga $it" }) }
        assertThrows(IllegalArgumentException::class.java) { Validation.tags(listOf("a".repeat(31))) }
        assertThrows(IllegalArgumentException::class.java) { Validation.tags(listOf("   ")) }
        assertEquals(emptyList<String>(), Validation.tags(emptyList()))
    }
}

