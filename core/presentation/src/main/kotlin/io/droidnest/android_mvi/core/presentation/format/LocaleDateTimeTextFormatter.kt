package io.droidnest.android_mvi.core.presentation.format

import java.text.DateFormat
import java.util.Date
import javax.inject.Inject

class LocaleDateTimeTextFormatter @Inject constructor() : DateTimeTextFormatter {
    override fun format(epochMillis: Long): String =
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMillis))
}
