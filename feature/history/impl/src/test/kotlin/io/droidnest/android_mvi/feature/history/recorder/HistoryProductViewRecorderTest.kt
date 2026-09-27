package io.droidnest.android_mvi.feature.history.recorder

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.domain.time.FakeTimeProvider
import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import io.droidnest.android_mvi.feature.history.domain.usecase.RecordProductViewUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Test

class HistoryProductViewRecorderTest {

    private val historyRepository = FakeHistoryRepository()

    private val sut = HistoryProductViewRecorder(
        recordProductViewUseCase = RecordProductViewUseCase(
            historyRepository = historyRepository,
            timeProvider = FakeTimeProvider(nowMillis = 7_000L),
        ),
    )

    @Test
    fun `when a product view is recorded, then history stores a snapshot of it`() = runTest {
        // Given
        val productView = ProductView(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999))

        // When
        sut.recordView(productView)

        // Then
        assertThat(historyRepository.storedViewedProducts).containsExactly(
            aViewedProduct(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999), viewedAtMillis = 7_000L),
        )
    }
}
