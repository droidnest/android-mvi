package io.droidnest.android_mvi.feature.products.domain.model

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.products.domain.aProduct
import org.junit.Test

class ProductTest {

    @Test
    fun `given units left, when checking stock, then product is in stock`() {
        assertThat(aProduct(stock = 1).isInStock).isTrue()
    }

    @Test
    fun `given no units left, when checking stock, then product is out of stock`() {
        assertThat(aProduct(stock = 0).isInStock).isFalse()
    }
}
