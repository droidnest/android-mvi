package io.droidnest.android_mvi.core.data

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class SafeApiCallTest {

    @Test
    fun `given block succeeds, when called, then returns success with its value`() = runTest {
        val result = safeApiCall { 42 }

        assertThat(result).isEqualTo(DomainResult.Success(42))
    }

    @Test
    fun `given IOException, when called, then returns network error`() = runTest {
        val result = safeApiCall<Int> { throw IOException("offline") }

        assertThat(result).isEqualTo(DomainResult.Failure(DataError.Network))
    }

    @Test
    fun `given HttpException, when called, then returns server error with status code`() = runTest {
        // Given
        val httpException = HttpException(Response.error<Int>(503, "".toResponseBody()))

        // When
        val result = safeApiCall<Int> { throw httpException }

        // Then
        assertThat(result).isEqualTo(DomainResult.Failure(DataError.Server(503)))
    }

    @Test
    fun `given HttpException 404, when called, then returns not found error`() = runTest {
        // Given
        val httpException = HttpException(Response.error<Int>(404, "".toResponseBody()))

        // When
        val result = safeApiCall<Int> { throw httpException }

        // Then
        assertThat(result).isEqualTo(DomainResult.Failure(DataError.NotFound))
    }

    @Test
    fun `given SerializationException, when called, then returns serialization error`() = runTest {
        val result = safeApiCall<Int> { throw SerializationException("bad json") }

        assertThat(result).isEqualTo(DomainResult.Failure(DataError.Serialization))
    }

    @Test
    fun `given CancellationException, when called, then rethrows it`() = runTest {
        // Given
        val cancellation = CancellationException("cancelled")

        // When
        val thrown = try {
            safeApiCall<Int> { throw cancellation }
            null
        } catch (e: CancellationException) {
            e
        }

        // Then
        assertThat(thrown).isSameInstanceAs(cancellation)
    }
}
