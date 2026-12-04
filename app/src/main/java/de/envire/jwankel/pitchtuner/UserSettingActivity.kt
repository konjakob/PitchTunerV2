package de.envire.jwankel.pitchtuner

import android.os.Bundle
import android.preference.PreferenceActivity
import android.preference.PreferenceFragment

@Suppress("DEPRECATION") // android.preference.* is deprecated, kept for NumberPickerPreference
class UserSettingActivity : PreferenceActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            fragmentManager.beginTransaction()
                .replace(android.R.id.content, MyPreferenceFragment())
                .commit()
        }
    }

    class MyPreferenceFragment : PreferenceFragment() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            addPreferencesFromResource(R.xml.settings)
        }
    }
}
