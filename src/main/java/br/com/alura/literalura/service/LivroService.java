package br.com.alura.literalura.service;

import br.com.alura.literalura.model.Autor;
import br.com.alura.literalura.model.Livro;
import br.com.alura.literalura.repository.AutorRepository;
import br.com.alura.literalura.repository.LivroRepository;
import br.com.alura.literalura.web.dto.GutendexAuthorDTO;
import br.com.alura.literalura.web.dto.GutendexBookDTO;
import br.com.alura.literalura.web.dto.GutendexResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class LivroService {

    private final RestTemplate restTemplate;
    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;

    public LivroService(RestTemplate restTemplate,
                        LivroRepository livroRepository,
                        AutorRepository autorRepository) {
        this.restTemplate = restTemplate;
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    /**
     * Busca o livro pelo título na Gutendex e salva no banco caso não exista.
     */
    public Livro buscarSalvarPorTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título não pode ser vazio.");
        }

        // Codifica o título para URL
        String encodedTitulo = UriUtils.encode(titulo, StandardCharsets.UTF_8);
        String url = "https://gutendex.com/books/?search=" + encodedTitulo;

        // Consulta a API Gutendex
        GutendexResponseDTO response = restTemplate.getForObject(url, GutendexResponseDTO.class);

        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            throw new IllegalStateException("Livro não encontrado na Gutendex.");
        }

        List<GutendexBookDTO> results = response.getResults();

        // Escolhe o primeiro livro disponível (ou título exato se houver)
        GutendexBookDTO escolhido = results.stream()
                .filter(b -> b.getTitle() != null && b.getTitle().trim().equalsIgnoreCase(titulo.trim()))
                .findFirst()
                .orElse(results.get(0));

        if (escolhido.getAuthors() == null || escolhido.getAuthors().isEmpty()) {
            throw new IllegalStateException("Resultado da Gutendex não possui autor.");
        }

        GutendexAuthorDTO autorDto = escolhido.getAuthors().get(0);

        // Localiza ou cria autor no banco
        Autor autor = autorRepository.findByNomeIgnoreCase(autorDto.getName())
                .orElseGet(() -> autorRepository.save(
                        new Autor(autorDto.getName(), autorDto.getBirth_year(), autorDto.getDeath_year())
                ));

        // Verifica se livro já existe no banco (pelo título e autor)
        Optional<Livro> existente = livroRepository.findByTituloIgnoreCase(titulo);
        if (existente.isPresent()) {
            return existente.get();
        }

        // Define idioma como lista
        List<String> idiomas = (escolhido.getLanguages() != null && !escolhido.getLanguages().isEmpty())
                ? Collections.singletonList(escolhido.getLanguages().get(0))
                : Collections.emptyList();

        // Cria livro e associa autor
        Livro livro = new Livro();
        livro.setTitulo(escolhido.getTitle());
        livro.setIdioma(idiomas);
        livro.setDownloads(escolhido.getDownload_count());
        livro.setAutor(autor);

        // Salva e retorna
        return livroRepository.save(livro);
    }
}
