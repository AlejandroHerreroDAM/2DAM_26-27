package org.example.springrestrecetas.ui.dto.receta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IngredienteRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 50) String cantidad
) {
}
