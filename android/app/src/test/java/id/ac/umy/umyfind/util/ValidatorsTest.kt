package id.ac.umy.umyfind.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun emailRules() {
        assertNotNull(Validators.email(""))
        assertNotNull(Validators.email("student.umy.ac.id"))
        assertNull(Validators.email("mansoor@mail.umy.ac.id"))
    }

    @Test
    fun nimMustBeDigits() {
        assertNotNull(Validators.nim(""))
        assertNotNull(Validators.nim("2024abc145"))
        assertNull(Validators.nim("20240140145"))
    }

    @Test
    fun passwordNeedsLettersAndNumbers() {
        assertEquals("Password must be at least 8 characters", Validators.password("abc1"))
        assertEquals("Password must contain letters and numbers", Validators.password("abcdefgh"))
        assertEquals("Password must contain letters and numbers", Validators.password("12345678"))
        assertNull(Validators.password("Password1"))
    }

    @Test
    fun confirmPasswordMustMatch() {
        assertNotNull(Validators.confirmPassword("Password1", "Password2"))
        assertNull(Validators.confirmPassword("Password1", "Password1"))
    }

    @Test
    fun phoneIsOptional() {
        assertNull(Validators.phone(""))
        assertNull(Validators.phone("081234567890"))
        assertNotNull(Validators.phone("12ab"))
    }
}
