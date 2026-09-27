package io.droidnest.android_mvi.buildlogic

/**
 * One product flavor per MVI style. A style joins the build by being listed here, so every
 * variant that exists has its source sets written.
 */
enum class MviFlavor(val flavorName: String, val isDefault: Boolean = false) {
    UDF("udf", isDefault = true),
    REDUCER("reducer"),
    EFFECT("effect"),
    ORBIT("orbit"),
    MOLECULE("molecule"),
    ;

    companion object {
        const val DIMENSION = "mvi"
    }
}
