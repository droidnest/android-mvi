package io.droidnest.android_mvi.feature.products.data.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.feature.products.data.aProductDto
import io.droidnest.android_mvi.feature.products.domain.aProduct
import org.junit.Test

class ProductDtoMapperTest {

    @Test
    fun `given dto, when mapped, then copies every field into the domain product`() {
        val dto = aProductDto(id = 7, price = 12.5)

        assertThat(dto.toDomain()).isEqualTo(aProduct(id = 7, price = Money(1_250)))
    }

    @Test
    fun `given price with cents, when mapped, then converts dollars to exact cents`() {
        assertThat(aProductDto(price = 9.99).toDomain().price).isEqualTo(Money(999))
        assertThat(aProductDto(price = 1899.99).toDomain().price).isEqualTo(Money(189_999))
        assertThat(aProductDto(price = 0.1).toDomain().price).isEqualTo(Money(10))
    }

    @Test
    fun `given price with more than two decimals, when mapped, then rounds half up`() {
        assertThat(aProductDto(price = 2.345).toDomain().price).isEqualTo(Money(235))
    }

    @Test
    fun `given missing or blank brand, when mapped, then brand is null`() {
        assertThat(aProductDto(brand = null).toDomain().brand).isNull()
        assertThat(aProductDto(brand = " ").toDomain().brand).isNull()
    }
}
