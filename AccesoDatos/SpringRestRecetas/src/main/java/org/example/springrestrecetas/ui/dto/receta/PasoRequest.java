package org.example.springrestrecetas.ui.dto.receta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PasoRequest(
        @NotNull @Positive Integer numero,
        @NotBlank @Size(max = 1000) String instruccion
) {
}
