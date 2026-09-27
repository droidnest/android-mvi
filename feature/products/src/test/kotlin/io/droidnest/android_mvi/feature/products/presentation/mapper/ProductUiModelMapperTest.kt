package io.droidnest.android_mvi.feature.products.presentation.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import org.junit.Test

class ProductUiModelMapperTest {

    private val moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" }

    @Test
    fun `given product, when mapped, then formats price and rounds rating to one decimal`() {
        val product = aProduct(id = 3, title = "Mascara", brand = "Essence", price = Money(999), rating = 4.56, thumbnailUrl = "thumb")

        assertThat(product.toUiModel(moneyTextFormatter))
            .isEqualTo(ProductUiModel(id = 3, title = "Mascara", subtitle = "Essence", price = "$999c", rating = "4.6", thumbnailUrl = "thumb"))
    }

    @Test
    fun `given product without brand, when mapped, then subtitle is the capitalized category`() {
        val uiModel = aProduct(brand = null, category = "groceries").toUiModel(moneyTextFormatter)

        assertThat(uiModel.subtitle).isEqualTo("Groceries")
    }

    @Test
    fun `given rating exactly between two tenths, when mapped, then rounds half up`() {
        assertThat(aProduct(rating = 2.25).toUiModel(moneyTextFormatter).rating).isEqualTo("2.3")
        assertThat(aProduct(rating = 5.0).toUiModel(moneyTextFormatter).rating).isEqualTo("5.0")
    }
}
