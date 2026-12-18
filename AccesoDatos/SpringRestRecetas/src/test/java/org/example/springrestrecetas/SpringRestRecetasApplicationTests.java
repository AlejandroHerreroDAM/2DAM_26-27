package org.example.springrestrecetas;

import org.example.springrestrecetas.data.repository.RecetaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SpringRestRecetasApplicationTests {

    @Autowired
    private RecetaRepository recetaRepository;

    @Test
    void loadsExampleRecipes() {
        assertThat(recetaRepository.count()).isEqualTo(3);
    }
}
