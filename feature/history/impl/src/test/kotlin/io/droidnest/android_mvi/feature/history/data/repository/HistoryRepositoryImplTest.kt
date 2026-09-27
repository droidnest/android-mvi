package io.droidnest.android_mvi.feature.history.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.history.data.local.FakeHistoryDao
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class HistoryRepositoryImplTest {

    private val historyDao = FakeHistoryDao()
    private lateinit var sut: HistoryRepositoryImpl

    @Before
    fun setUp() {
        sut = HistoryRepositoryImpl(historyDao = historyDao)
    }

    @Test
    fun `given saved products, when observing, then emits them most recent first`() = runTest {
        // Given
        sut.saveViewedProduct(aViewedProduct(productId = 1, viewedAtMillis = 1L), keepLatest = 10)
        sut.saveViewedProduct(aViewedProduct(productId = 2, viewedAtMillis = 2L), keepLatest = 10)

        sut.observeViewedProducts().test {
            // Then
            assertThat(awaitItem().map { it.productId }).containsExactly(2, 1).inOrder()
        }
    }

    @Test
    fun `given more products than the limit, when saving, then keeps only the latest`() = runTest {
        // Given
        sut.saveViewedProduct(aViewedProduct(productId = 1, viewedAtMillis = 1L), keepLatest = 2)
        sut.saveViewedProduct(aViewedProduct(productId = 2, viewedAtMillis = 2L), keepLatest = 2)

        // When
        sut.saveViewedProduct(aViewedProduct(productId = 3, viewedAtMillis = 3L), keepLatest = 2)

        // Then
        assertThat(historyDao.storedRows.map { it.productId }).containsExactly(3, 2).inOrder()
    }

    @Test
    fun `given saved products, when deleting one, then only that one is removed`() = runTest {
        // Given
        sut.saveViewedProduct(aViewedProduct(productId = 1), keepLatest = 10)
        sut.saveViewedProduct(aViewedProduct(productId = 2), keepLatest = 10)

        // When
        sut.deleteViewedProduct(productId = 1)

        // Then
        assertThat(historyDao.storedRows.map { it.productId }).containsExactly(2)
    }

    @Test
    fun `given saved products, when deleting all, then history is empty`() = runTest {
        // Given
        sut.saveViewedProduct(aViewedProduct(productId = 1), keepLatest = 10)

        // When
        sut.deleteAll()

        // Then
        assertThat(historyDao.storedRows).isEmpty()
    }
}
