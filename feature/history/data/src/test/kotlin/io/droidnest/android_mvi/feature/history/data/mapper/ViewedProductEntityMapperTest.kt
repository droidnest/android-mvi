package io.droidnest.android_mvi.feature.history.data.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.feature.history.data.aViewedProductEntity
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import org.junit.Test

class ViewedProductEntityMapperTest {

    @Test
    fun `given entity, when mapped to domain, then price cents become Money`() {
        val entity = aViewedProductEntity(productId = 4, priceCents = 1_999, viewedAtMillis = 42L)

        assertThat(entity.toDomain()).isEqualTo(aViewedProduct(productId = 4, price = Money(1_999), viewedAtMillis = 42L))
    }

    @Test
    fun `given domain model, when mapped to entity and back, then nothing is lost`() {
        val viewedProduct = aViewedProduct(productId = 9, title = "Lamp", price = Money(12_345))

        assertThat(viewedProduct.toEntity().toDomain()).isEqualTo(viewedProduct)
    }
}
