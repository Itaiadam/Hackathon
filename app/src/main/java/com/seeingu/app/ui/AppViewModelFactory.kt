package com.seeingu.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.seeingu.app.prefs.AppPreferences

class AppViewModelFactory(
    private val prefs: AppPreferences,
    private val appContext: Context,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AppViewModel(prefs, appContext) as T
}
