package com.sisarasa.app.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sisarasa.app.SisaRasaApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(sisarasaApplication().container.repository) }
        initializer { HomeViewModel(sisarasaApplication().container.repository) }
        initializer { MyResepViewModel(sisarasaApplication().container.repository) }
        initializer { ResepDetailViewModel(sisarasaApplication().container.repository) }
        initializer { ResepFormViewModel(sisarasaApplication().container.repository) }
    }
}

fun CreationExtras.sisarasaApplication(): SisaRasaApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SisaRasaApplication)