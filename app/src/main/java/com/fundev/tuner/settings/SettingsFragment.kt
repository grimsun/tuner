package com.fundev.tuner.settings

import android.os.Bundle
import androidx.preference.ListPreference
import androidx.preference.PreferenceFragmentCompat
import com.fundev.tuner.Constants.TUNING_PREFERENCE_KEY
import com.fundev.tuner.R
import com.fundev.tuner.music.Tuning

class SettingsFragment : PreferenceFragmentCompat() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.settings, rootKey)

        findPreference<ListPreference>(TUNING_PREFERENCE_KEY)?.apply {
            val names = Tuning.ALL_TUNINGS.keys.toTypedArray()
            entries = names
            entryValues = names
            if (value == null) value = Tuning.DEFAULT.name
        }
    }
}
