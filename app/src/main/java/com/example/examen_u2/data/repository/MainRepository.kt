package com.example.examen_u2.data.repository

import com.example.examen_u2.data.datastore.ThemePreferences
import com.example.examen_u2.data.db.FormDao
import com.example.examen_u2.data.db.FormEntity

class MainRepository(
    private val themePrefs: ThemePreferences,
    private val formDao: FormDao
) {
    val isDarkMode = themePrefs.isDarkMode
    val allForms = formDao.getAll()

    suspend fun setDarkMode(enabled: Boolean) = themePrefs.setDarkMode(enabled)
    suspend fun saveForm(form: FormEntity) = formDao.insert(form)
}
