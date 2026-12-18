package org.example.springrestrecetas.data.repository;

import org.example.springrestrecetas.data.entity.RecetaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecetaRepository extends JpaRepository<RecetaEntity, Long> {
    @Override
    @EntityGraph(attributePaths = {"pasos", "ingredientes"})
    List<RecetaEntity> findAll();

    @EntityGraph(attributePaths = {"pasos", "ingredientes"})
    Optional<RecetaEntity> findWithPasosAndIngredientesById(Long id);
}
