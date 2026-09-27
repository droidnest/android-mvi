package io.droidnest.android_mvi.feature.history.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.history.data.local.entity.ViewedProductEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryDaoTest {

    private lateinit var historyDatabase: HistoryDatabase
    private lateinit var sut: HistoryDao

    @Before
    fun setUp() {
        historyDatabase = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), HistoryDatabase::class.java).build()
        sut = historyDatabase.historyDao()
    }

    @After
    fun tearDown() {
        historyDatabase.close()
    }

    private fun row(productId: Int, viewedAt: Long) =
        ViewedProductEntity(productId = productId, title = "p$productId", thumbnailUrl = "t", priceCents = 100, viewedAtMillis = viewedAt)

    @Test
    fun givenSameProductViewedTwice_whenObserving_thenOneRowAtLatestTime() = runTest {
        // Given
        sut.upsertAndTrim(row(productId = 1, viewedAt = 1L), keepLatest = 10)
        sut.upsertAndTrim(row(productId = 1, viewedAt = 5L), keepLatest = 10)

        sut.observeAll().test {
            // Then
            assertThat(awaitItem().map { it.viewedAtMillis }).containsExactly(5L)
        }
    }

    @Test
    fun givenLimitReached_whenUpsertAndTrim_thenOldestRowIsDeleted() = runTest {
        // Given
        sut.upsertAndTrim(row(productId = 1, viewedAt = 1L), keepLatest = 2)
        sut.upsertAndTrim(row(productId = 2, viewedAt = 2L), keepLatest = 2)

        // When
        sut.upsertAndTrim(row(productId = 3, viewedAt = 3L), keepLatest = 2)

        // Then
        sut.observeAll().test {
            assertThat(awaitItem().map { it.productId }).containsExactly(3, 2).inOrder()
        }
    }
}
