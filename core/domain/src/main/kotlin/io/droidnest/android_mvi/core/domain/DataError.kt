package io.droidnest.android_mvi.core.domain

/** Expected failures when reading data from outside the app. */
sealed interface DataError {
    data object Network : DataError
    data object NotFound : DataError
    data class Server(val code: Int) : DataError
    data object Serialization : DataError
}
