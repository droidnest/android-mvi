package io.droidnest.android_mvi.core.data.time

import io.droidnest.android_mvi.core.domain.time.TimeProvider
import javax.inject.Inject

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun nowMillis(): Long = System.currentTimeMillis()
}
