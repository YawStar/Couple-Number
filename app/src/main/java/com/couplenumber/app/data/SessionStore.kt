package com.couplenumber.app.data

import android.content.Context
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Session

/** Remembers the player's name and the room they're in (so the app can resume). */
class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("couple_number", Context.MODE_PRIVATE)

    var name: String
        get() = prefs.getString(KEY_NAME, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_NAME, value).apply()
        }

    /** Random id of this installation; lets a retried join recognise "this is me again". */
    val deviceId: String
        get() = prefs.getString(KEY_DEVICE_ID, null) ?: java.util.UUID.randomUUID().toString().also {
            prefs.edit().putString(KEY_DEVICE_ID, it).apply()
        }

    /** Index of the chosen profile picture. */
    var avatar: Int
        get() = prefs.getInt(KEY_AVATAR, 0)
        set(value) {
            prefs.edit().putInt(KEY_AVATAR, value).apply()
        }

    /** Last chosen seconds-per-turn for new rooms (0 = no limit). */
    var timeLimit: Int
        get() = prefs.getInt(KEY_TIME_LIMIT, 30)
        set(value) {
            prefs.edit().putInt(KEY_TIME_LIMIT, value).apply()
        }

    /** "en" or "my". First run follows the phone's language. */
    var language: String
        get() = prefs.getString(KEY_LANG, null)
            ?: if (java.util.Locale.getDefault().language == "my") "my" else "en"
        set(value) {
            prefs.edit().putString(KEY_LANG, value).apply()
        }

    /** Gender code (see Gender); 0 = not chosen. */
    var gender: Int
        get() = prefs.getInt(KEY_GENDER, 0)
        set(value) {
            prefs.edit().putInt(KEY_GENDER, value).apply()
        }

    /** True once the player pressed "Done" in the profile dialog (existing players with a name count as done). */
    var profileDone: Boolean
        get() = prefs.getBoolean(KEY_PROFILE_DONE, name.isNotBlank())
        set(value) {
            prefs.edit().putBoolean(KEY_PROFILE_DONE, value).apply()
        }

    var soundOn: Boolean
        get() = prefs.getBoolean(KEY_SOUND, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SOUND, value).apply()
        }

    var vibrationOn: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION, true)
        set(value) {
            prefs.edit().putBoolean(KEY_VIBRATION, value).apply()
        }

    fun loadSession(): Session? {
        val code = prefs.getString(KEY_CODE, null) ?: return null
        val role = Role.fromKey(prefs.getString(KEY_ROLE, null)) ?: return null
        return Session(code, role)
    }

    fun saveSession(session: Session) {
        prefs.edit()
            .putString(KEY_CODE, session.code)
            .putString(KEY_ROLE, session.role.key)
            .apply()
    }

    fun clearSession() {
        prefs.edit().remove(KEY_CODE).remove(KEY_ROLE).apply()
    }

    private companion object {
        const val KEY_DEVICE_ID = "device_id"
        const val KEY_NAME = "name"
        const val KEY_AVATAR = "avatar"
        const val KEY_LANG = "language"
        const val KEY_TIME_LIMIT = "time_limit"
        const val KEY_GENDER = "gender"
        const val KEY_PROFILE_DONE = "profile_done"
        const val KEY_SOUND = "sound_on"
        const val KEY_VIBRATION = "vibration_on"
        const val KEY_CODE = "room_code"
        const val KEY_ROLE = "room_role"
    }
}
