package io.droidnest.android_mvi.feature.products.presentation.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.products.domain.aProduct
import org.junit.Test

class ProductViewMapperTest {

    @Test
    fun `toProductView keeps the id, title, thumbnail and price`() {
        val product = aProduct(id = 3, title = "Lamp", price = Money(1_999), thumbnailUrl = "thumb")

        val productView = product.toProductView()

        assertThat(productView).isEqualTo(ProductView(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999)))
    }
}
