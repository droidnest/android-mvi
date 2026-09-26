package io.droidnest.android_mvi.core.domain

/** Outcome of a domain operation whose failures are expected and typed by [E]. */
sealed interface DomainResult<out D, out E> {
    data class Success<out D>(val data: D) : DomainResult<D, Nothing>
    data class Failure<out E>(val error: E) : DomainResult<Nothing, E>
}

inline fun <D, E, R> DomainResult<D, E>.map(transform: (D) -> R): DomainResult<R, E> = when (this) {
    is DomainResult.Success -> DomainResult.Success(transform(data))
    is DomainResult.Failure -> this
}
