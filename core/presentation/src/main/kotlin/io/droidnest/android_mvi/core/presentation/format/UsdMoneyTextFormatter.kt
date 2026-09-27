package io.droidnest.android_mvi.core.presentation.format

import io.droidnest.android_mvi.core.domain.Money
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

/** Catalogue prices are US dollars; the symbol and separators follow the device locale. */
class UsdMoneyTextFormatter @Inject constructor() : MoneyTextFormatter {
    override fun format(money: Money): String =
        NumberFormat.getCurrencyInstance(Locale.getDefault())
            .apply { currency = Currency.getInstance("USD") }
            .format(BigDecimal.valueOf(money.cents, 2))
}
