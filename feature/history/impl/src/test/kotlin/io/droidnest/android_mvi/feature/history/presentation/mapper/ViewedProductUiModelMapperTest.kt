package io.droidnest.android_mvi.feature.history.presentation.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import org.junit.Test

class ViewedProductUiModelMapperTest {

    @Test
    fun `given viewed product, when mapped, then formats price and view time`() {
        val viewedProduct = aViewedProduct(productId = 4, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999), viewedAtMillis = 42L)

        val uiModel = viewedProduct.toUiModel(
            moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
            dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" },
        )

        assertThat(uiModel).isEqualTo(ViewedProductUiModel(productId = 4, title = "Lamp", thumbnailUrl = "thumb", price = "$1999c", viewedAt = "at 42"))
    }
}
