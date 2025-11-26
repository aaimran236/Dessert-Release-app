package com.example.dessertrelease.data

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    private companion object{
        val IS_LINEAR_LAYOUT= booleanPreferencesKey("is_linear_layout")
        const val TAG = "UserPreferencesRepo"
    }

    /*
    You create and modify the values within a DataStore by passing a lambda to the edit()
    method. The lambda is passed an instance of MutablePreferences, which you can use to update
    values in the DataStore. All the updates inside this lambda are executed as a single
    transaction. Put another way, the update is atomic — it happens all at one time.
    This type of update prevents a situation in which some values update but others do not.
     */

    /*
    Note: The value does not exist in DataStore until this function is called and the
    value is set. By setting up the key-value pair in the edit() method, the value is
    defined and initialized until the app's cache or data is cleared.
     */
    suspend fun saveLayoutPreference(isLinearLayout: Boolean){
        dataStore.edit{
            preferences ->
            preferences[IS_LINEAR_LAYOUT]=isLinearLayout
        }
    }

    ///You can use the DataStore.data property to expose DataStore values.

    /*
    The data property is a Flow of Preferences objects. The Preferences object contains all the
    key-value pairs in the DataStore.

    Each time the data in the DataStore is updated, a new Preferences object is emitted into
    the Flow.
     */

    val isLinearLayout: Flow<Boolean> = dataStore.data
        /*
        Preferences DataStore throws an IOException when an error is encountered while
        reading data.
        */
        .catch {
            ///Using the is keyword to check data type
            if (it is IOException) {
                Log.e(TAG, "Error reading preferences.", it)
                emit(emptyPreferences())
            } else {
                throw it
            }
        }
        .map {

            /* map function accepts a lambda {} with the current Preferences object as a
            parameter. You can specify the key you previously defined to obtain the layout
            preference. Bear in mind that the value might not exist if saveLayoutPreference
            hasn't been called yet, so you must also supply a default value.
             */

                preferences ->
            preferences[IS_LINEAR_LAYOUT] ?: true
        }
}