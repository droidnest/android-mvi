package io.droidnest.android_mvi.feature.history.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.domain.time.FakeTimeProvider
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RecordProductViewUseCaseTest {

    private val historyRepository = FakeHistoryRepository()
    private val timeProvider = FakeTimeProvider(nowMillis = 5_000L)
    private lateinit var sut: RecordProductViewUseCase

    @Before
    fun setUp() {
        sut = RecordProductViewUseCase(historyRepository = historyRepository, timeProvider = timeProvider)
    }

    @Test
    fun `when invoked, then stores the product viewed at the current time`() = runTest {
        sut(productId = 7, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999))

        assertThat(historyRepository.storedViewedProducts)
            .containsExactly(aViewedProduct(productId = 7, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999), viewedAtMillis = 5_000L))
    }

    @Test
    fun `given product viewed before, when viewed again, then keeps a single entry at the latest time`() = runTest {
        // Given
        sut(productId = 7, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999))
        timeProvider.nowMillis = 9_000L

        // When
        sut(productId = 7, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999))

        // Then
        assertThat(historyRepository.storedViewedProducts.map { it.viewedAtMillis }).containsExactly(9_000L)
    }

    @Test
    fun `given history is full, when a new product is viewed, then drops the oldest entry`() = runTest {
        // Given
        repeat(RecordProductViewUseCase.MAX_ENTRIES) { index ->
            timeProvider.nowMillis = index.toLong()
            sut(productId = index + 1, title = "p", thumbnailUrl = "t", price = Money(1))
        }
        timeProvider.nowMillis = 10_000L

        // When
        sut(productId = 999, title = "new", thumbnailUrl = "t", price = Money(1))

        // Then
        val productIds = historyRepository.storedViewedProducts.map { it.productId }
        assertThat(productIds).hasSize(RecordProductViewUseCase.MAX_ENTRIES)
        assertThat(productIds.first()).isEqualTo(999)
        assertThat(productIds).doesNotContain(1)
    }
}
