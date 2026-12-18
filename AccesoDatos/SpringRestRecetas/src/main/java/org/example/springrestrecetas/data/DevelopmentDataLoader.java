package org.example.springrestrecetas.data;

import org.example.springrestrecetas.data.entity.IngredienteEntity;
import org.example.springrestrecetas.data.entity.PasoEntity;
import org.example.springrestrecetas.data.entity.RecetaEntity;
import org.example.springrestrecetas.data.repository.RecetaRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DevelopmentDataLoader {

    @Bean
    ApplicationRunner loadRecipes(RecetaRepository recetaRepository) {
        return args -> {
            if (recetaRepository.count() > 0) {
                return;
            }

            recetaRepository.saveAll(List.of(
                    createTortilla(),
                    createPasta(),
                    createPancakes()
            ));
        };
    }

    private RecetaEntity createTortilla() {
        RecetaEntity receta = new RecetaEntity(
                "Tortilla de patatas",
                "Tortilla casera de patata y cebolla para compartir."
        );
        receta.addIngrediente(new IngredienteEntity("Patatas", "600 g"));
        receta.addIngrediente(new IngredienteEntity("Huevos", "6 unidades"));
        receta.addIngrediente(new IngredienteEntity("Cebolla", "1 unidad"));
        receta.addIngrediente(new IngredienteEntity("Aceite de oliva", "cantidad necesaria"));
        receta.addPaso(new PasoEntity(1, "Pela las patatas y córtalas en rodajas finas."));
        receta.addPaso(new PasoEntity(2, "Cocina las patatas y la cebolla en una sartén con aceite."));
        receta.addPaso(new PasoEntity(3, "Mezcla con los huevos batidos y cuaja la tortilla por ambos lados."));
        receta.getEtiquetas().addAll(List.of("tradicional", "principal"));
        return receta;
    }

    private RecetaEntity createPasta() {
        RecetaEntity receta = new RecetaEntity(
                "Pasta con tomate",
                "Plato sencillo de pasta con salsa de tomate y albahaca."
        );
        receta.addIngrediente(new IngredienteEntity("Pasta", "200 g"));
        receta.addIngrediente(new IngredienteEntity("Tomate triturado", "250 g"));
        receta.addIngrediente(new IngredienteEntity("Albahaca", "unas hojas"));
        receta.addPaso(new PasoEntity(1, "Cuece la pasta en agua con sal siguiendo el tiempo del paquete."));
        receta.addPaso(new PasoEntity(2, "Calienta el tomate y añade la albahaca."));
        receta.addPaso(new PasoEntity(3, "Escurre la pasta y mézclala con la salsa."));
        receta.getEtiquetas().addAll(List.of("pasta", "vegetariana"));
        return receta;
    }

    private RecetaEntity createPancakes() {
        RecetaEntity receta = new RecetaEntity(
                "Tortitas",
                "Tortitas esponjosas ideales para el desayuno."
        );
        receta.addIngrediente(new IngredienteEntity("Harina", "150 g"));
        receta.addIngrediente(new IngredienteEntity("Leche", "200 ml"));
        receta.addIngrediente(new IngredienteEntity("Huevo", "1 unidad"));
        receta.addIngrediente(new IngredienteEntity("Levadura química", "1 cucharadita"));
        receta.addPaso(new PasoEntity(1, "Mezcla la harina, la leche, el huevo y la levadura."));
        receta.addPaso(new PasoEntity(2, "Vierte pequeñas porciones de masa en una sartén caliente."));
        receta.addPaso(new PasoEntity(3, "Dales la vuelta cuando aparezcan burbujas y cocina el otro lado."));
        receta.getEtiquetas().addAll(List.of("desayuno", "dulce"));
        return receta;
    }
}
