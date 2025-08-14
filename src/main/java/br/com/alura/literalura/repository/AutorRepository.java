package br.com.alura.literalura.repository;

import br.com.alura.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNomeIgnoreCase(String nome);

    @Query("""
        SELECT a FROM Autor a
        WHERE (:ano >= COALESCE(a.anoNascimento, :ano))
          AND (:ano <= COALESCE(a.anoFalecimento, :ano))
    """)
    List<Autor> findAutoresVivosNoAno(Integer ano);
}
