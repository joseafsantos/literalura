package br.com.alura.literalura;

//import br.com.alura.literalura.model.Autor;
import br.com.alura.literalura.model.Livro;
import br.com.alura.literalura.repository.AutorRepository;
import br.com.alura.literalura.repository.LivroRepository;
import br.com.alura.literalura.service.LivroService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Locale;
import java.util.Scanner;
import java.util.stream.Collectors;

@SpringBootApplication
public class LiterAluraApplication implements CommandLineRunner {

    private final LivroService livroService;
    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;

    public LiterAluraApplication(LivroService livroService,
                                 LivroRepository livroRepository,
                                 AutorRepository autorRepository) {
        this.livroService = livroService;
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    public static void main(String[] args) {
        SpringApplication.run(LiterAluraApplication.class, args);
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("""
                ========== LiterAlura ==========
                1 - Buscar livro pelo título (API Gutendex) e salvar
                2 - Listar livros registrados
                3 - Listar autores registrados
                4 - Listar autores vivos em determinado ano
                5 - Listar livros por idioma (ES, EN, FR, PT)
                0 - Sair
            """);
            System.out.print("Escolha: ");
            String opcaoStr = sc.nextLine().trim();
            int opcao;
            try {
                opcao = Integer.parseInt(opcaoStr);
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida.\n");
                continue;
            }

            try {
                switch (opcao) {
                    case 1 -> {
                        System.out.print("Informe o título: ");
                        String titulo = sc.nextLine().trim();
                        Livro salvo = livroService.buscarSalvarPorTitulo(titulo);
                        System.out.printf("OK! Salvo: \"%s\" — %s (%s) downloads=%d%n%n",
                                salvo.getTitulo(),
                                salvo.getAutor().getNome(),
                                salvo.getIdioma().stream().collect(Collectors.joining(", ")),
                                salvo.getDownloads() != null ? salvo.getDownloads() : 0);
                    }
                    case 2 -> {
                        var livros = livroRepository.findAll();
                        if (livros.isEmpty()) {
                            System.out.println("Nenhum livro cadastrado.\n");
                        } else {
                            System.out.println("=== Livros cadastrados ===");
                            livros.forEach(l -> {
                                // força carregamento do autor e idiomas
                                String idiomas = l.getIdioma() != null
                                        ? String.join(", ", l.getIdioma())
                                        : "";
                                String autorNome = l.getAutor() != null ? l.getAutor().getNome() : "Desconhecido";
                                int downloads = l.getDownloads() != null ? l.getDownloads() : 0;

                                System.out.printf("- %s — %s [%s] downloads=%d%n",
                                        l.getTitulo(), autorNome, idiomas, downloads);
                            });
                            System.out.println();
                        }
                    }
                    case 3 -> {
                        var autores = autorRepository.findAll();
                        if (autores.isEmpty()) {
                            System.out.println("Nenhum autor cadastrado.\n");
                        } else {
                            System.out.println("=== Autores cadastrados ===");
                            autores.forEach(a -> {
                                System.out.printf("- %s (%s - %s)%n",
                                        a.getNome(),
                                        a.getAnoNascimento() != null ? a.getAnoNascimento() : "?",
                                        a.getAnoFalecimento() != null ? a.getAnoFalecimento() : "?");
                                a.getLivros().forEach(l -> System.out.println("   * " + l.getTitulo()));
                            });
                            System.out.println();
                        }
                    }
                    case 4 -> {
                        System.out.print("Informe o ano (ex: 1800): ");
                        int ano = Integer.parseInt(sc.nextLine().trim());
                        var autores = autorRepository.findAutoresVivosNoAno(ano);
                        if (autores.isEmpty()) {
                            System.out.println("Nenhum autor encontrado vivo nesse ano.\n");
                        } else {
                            System.out.println("=== Autores vivos em " + ano + " ===");
                            autores.forEach(a -> System.out.println("- " + a.getNome()));
                            System.out.println();
                        }
                    }
                    case 5 -> {
                        System.out.print("Informe o idioma (ES, EN, FR, PT): ");
                        String abrev = sc.nextLine().trim().toUpperCase(Locale.ROOT);
                        String codigo = switch (abrev) {
                            case "ES" -> "es";
                            case "EN" -> "en";
                            case "FR" -> "fr";
                            case "PT" -> "pt";
                            default -> abrev.toLowerCase(Locale.ROOT);
                        };
                        var livros = livroRepository.findByIdiomaIgnoreCase(codigo);
                        if (livros.isEmpty()) {
                            System.out.println("Nenhum livro nesse idioma.\n");
                        } else {
                            System.out.println("=== Livros no idioma '" + abrev + "' ===");
                            livros.forEach(l -> System.out.printf("- %s — %s%n",
                                    l.getTitulo(), l.getAutor().getNome()));
                            System.out.println();
                        }
                    }
                    case 0 -> {
                        System.out.println("Até mais!");
                        return;
                    }
                    default -> System.out.println("Opção inválida.\n");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage() + "\n");
            }
        }
    }
}
