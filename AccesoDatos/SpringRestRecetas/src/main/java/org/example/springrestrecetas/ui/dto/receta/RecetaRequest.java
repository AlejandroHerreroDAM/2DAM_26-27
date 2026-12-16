package org.example.springrestrecetas.ui.dto.receta;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecetaRequest(
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 2000) String descripcion,
        @NotEmpty List<@Valid IngredienteRequest> ingredientes,
        @NotEmpty List<@Valid PasoRequest> pasos,
        @NotNull List<@NotBlank @Size(max = 40) String> etiquetas
) {
}
