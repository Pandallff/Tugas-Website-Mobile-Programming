package com.ravy.caltrack.presentation.profile


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ravy.caltrack.core.AppContainer

class ProfileViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(appContainer) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
