package io.droidnest.android_mvi.core.data.network

import javax.inject.Qualifier

/** Root URL of the backend, provided by `:app` per product flavour so `:core:data` stays environment-agnostic. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class BaseUrl
