package io.droidnest.android_mvi.core.presentation.text

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.presentation.R
import org.junit.Test

class DataErrorUiTextMapperTest {

    @Test
    fun `given network error, when mapped, then uses network message`() {
        assertThat(DataError.Network.toUiText()).isEqualTo(UiText(R.string.common_error_network))
    }

    @Test
    fun `given not found error, when mapped, then uses not found message`() {
        assertThat(DataError.NotFound.toUiText()).isEqualTo(UiText(R.string.common_error_not_found))
    }

    @Test
    fun `given server error, when mapped, then uses server message with status code`() {
        assertThat(DataError.Server(500).toUiText()).isEqualTo(UiText(R.string.common_error_server, listOf(500)))
    }

    @Test
    fun `given serialization error, when mapped, then uses unexpected message`() {
        assertThat(DataError.Serialization.toUiText()).isEqualTo(UiText(R.string.common_error_unexpected))
    }
}
