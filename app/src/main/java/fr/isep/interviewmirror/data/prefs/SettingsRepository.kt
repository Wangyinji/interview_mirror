package fr.isep.interviewmirror.data.prefs

import android.content.SharedPreferences
import fr.isep.interviewmirror.core.model.AppLanguage
import javax.inject.Inject

// User settings saved with SharedPreferences
class SettingsRepository @Inject constructor(private val prefs: SharedPreferences) {

    fun getLanguage(): AppLanguage {
        return AppLanguage.fromCode(prefs.getString("interview_language", "en"))
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString("interview_language", language.code).apply()
    }

    fun getTargetJob(): String {
        return prefs.getString("target_job", "") ?: ""
    }

    fun saveTargetJob(job: String) {
        prefs.edit().putString("target_job", job).apply()
    }
}
