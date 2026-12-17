package com.example.retrofitoejemplo.ui.main

import androidx.lifecycle.ViewModel
import javax.inject.Inject

class MainViewModel @Inject constructor(
    private val jsonUseCase: GetCosasUseCase,

    ): ViewModel() {
}