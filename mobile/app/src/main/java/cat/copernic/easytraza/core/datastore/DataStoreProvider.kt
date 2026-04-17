package cat.copernic.easytraza.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/**
 * Extensió del Context per accedir al DataStore de forma singleton.
 */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")