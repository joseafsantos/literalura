package br.com.alura.literalura.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "livros", indexes = {
        @Index(name = "idx_livro_titulo", columnList = "titulo")
})
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 220)
    private String titulo;

    @ElementCollection(fetch = FetchType.EAGER) // ← Corrigido: carrega idiomas junto com livro
    private List<String> idioma = new ArrayList<>();

    private Integer downloads;

    @ManyToOne(fetch = FetchType.EAGER) // também podemos garantir carregamento do autor
    @JoinColumn(name = "autor_id", nullable = false)
    private Autor autor;

    public Livro() {}

    // Getters e Setters

    public Long getId() { return id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public List<String> getIdioma() { return idioma; }
    public void setIdioma(List<String> idioma) { this.idioma = idioma; }

    public Integer getDownloads() { return downloads; }
    public void setDownloads(Integer downloads) { this.downloads = downloads; }

    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }
}
