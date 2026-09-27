package io.droidnest.android_mvi.core.data

import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Runs a network [block] and maps infrastructure exceptions to [DataError].
 * Cancellation is rethrown; unexpected exceptions (programming errors) propagate.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): DomainResult<T, DataError> = try {
    DomainResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    DomainResult.Failure(e.toDataError())
} catch (e: IOException) {
    DomainResult.Failure(DataError.Network)
} catch (e: SerializationException) {
    DomainResult.Failure(DataError.Serialization)
}

private const val HTTP_NOT_FOUND = 404

private fun HttpException.toDataError(): DataError =
    if (code() == HTTP_NOT_FOUND) DataError.NotFound else DataError.Server(code())
