package com.example.retrofitoejemplo.domain.useCases

import com.example.retrofitoejemplo.data.repositories.CosasRepository
import javax.inject.Inject

class GetCosasUseCase @Inject constructor(
    private val cosa: CosasRepository
){

    suspend operator fun invoke() = cosa.getCosas()
}