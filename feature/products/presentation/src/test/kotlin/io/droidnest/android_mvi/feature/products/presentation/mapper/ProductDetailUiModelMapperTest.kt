package io.droidnest.android_mvi.feature.products.presentation.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.presentation.R
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test

class ProductDetailUiModelMapperTest {

    private val moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" }

    @Test
    fun `given product in stock with a discount, when mapped, then shows stock count and rounded discount`() {
        val product = aProduct(
            id = 1, title = "Mascara", description = "Long", brand = "Essence", price = Money(999),
            discountPercentage = 10.48, rating = 2.56, stock = 99, imageUrls = listOf("a", "b"),
        )

        assertThat(product.toDetailUiModel(moneyTextFormatter)).isEqualTo(
            ProductDetailUiModel(
                id = 1,
                title = "Mascara",
                subtitle = "Essence",
                description = "Long",
                price = "$999c",
                discount = UiText(R.string.products_discount, listOf(10)),
                rating = "2.6",
                stock = UiText(R.string.products_in_stock, listOf(99)),
                isInStock = true,
                imageUrls = persistentListOf("a", "b"),
            ),
        )
    }

    @Test
    fun `given no units left, when mapped, then shows out of stock`() {
        val uiModel = aProduct(stock = 0).toDetailUiModel(moneyTextFormatter)

        assertThat(uiModel.stock).isEqualTo(UiText(R.string.products_out_of_stock))
        assertThat(uiModel.isInStock).isFalse()
    }

    @Test
    fun `given discount rounding to zero, when mapped, then no discount badge`() {
        assertThat(aProduct(discountPercentage = 0.4).toDetailUiModel(moneyTextFormatter).discount).isNull()
    }

    @Test
    fun `given product without images, when mapped, then falls back to the thumbnail`() {
        val uiModel = aProduct(imageUrls = emptyList(), thumbnailUrl = "thumb").toDetailUiModel(moneyTextFormatter)

        assertThat(uiModel.imageUrls).containsExactly("thumb")
    }
}
