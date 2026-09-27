package io.droidnest.android_mvi.core.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyTest {

    @Test
    fun `given zero or positive cents, when created, then keeps the value`() {
        assertThat(Money(0).cents).isEqualTo(0)
        assertThat(Money(999).cents).isEqualTo(999)
    }

    @Test
    fun `given negative cents, when created, then fails fast`() {
        assertThrows(IllegalArgumentException::class.java) { Money(-1) }
    }
}
