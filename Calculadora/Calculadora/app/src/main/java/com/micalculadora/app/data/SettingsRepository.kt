package com.micalculadora.app.data

import android.content.Context
import com.micalculadora.app.domain.AngleMode

interface SettingsRepository {
    /** null mientras el usuario no elija un tema: se usa el del sistema. */
    var darkTheme: Boolean?
    var angleMode: AngleMode
}

class PreferencesSettingsRepository(context: Context) : SettingsRepository {
    private val preferences = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    override var darkTheme: Boolean?
        get() = if (preferences.contains(DARK)) preferences.getBoolean(DARK, false) else null
        set(value) {
            val editor = preferences.edit()
            if (value == null) editor.remove(DARK) else editor.putBoolean(DARK, value)
            editor.apply()
        }

    override var angleMode: AngleMode
        get() = if (preferences.getBoolean(RADIANS, false)) AngleMode.RAD else AngleMode.DEG
        set(value) {
            preferences.edit().putBoolean(RADIANS, value == AngleMode.RAD).apply()
        }

    private companion object {
        const val DARK = "tema_oscuro"
        const val RADIANS = "radianes"
    }
}
