package org.example.springrestrecetas.ui.dto.receta;

import java.util.List;

public record RecetaResponse(
        Long id,
        String titulo,
        String descripcion,
        List<IngredienteResponse> ingredientes,
        List<PasoResponse> pasos,
        List<String> etiquetas
) {
}
