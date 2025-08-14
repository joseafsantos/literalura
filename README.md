
# LiterAlura

LiterAlura é uma aplicação Java Spring Boot que permite consultar livros na API [Gutendex](https://gutendex.com/), salvar no banco de dados PostgreSQL e listar livros e autores cadastrados.

---

## Funcionalidades

1. **Buscar livro pelo título (API Gutendex)** e salvar no banco de dados.
2. **Listar livros registrados** no banco.
3. **Listar autores registrados** junto com seus livros.
4. **Listar autores vivos em determinado ano**.
5. **Listar livros por idioma** (ES, EN, FR, PT).

---

## Tecnologias Utilizadas

- Java 17+
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven

---

## Estrutura do Projeto

```
literalura/
├─ pom.xml
└─ src/main/
   ├─ java/br/com/alura/literalura/
   │  ├─ LiterAluraApplication.java
   │  ├─ model/ (Autor, Livro)
   │  ├─ repository/ (AutorRepository, LivroRepository)
   │  ├─ service/ (LivroService)
   │  └─ web/dto/ (GutendexAuthorDTO, GutendexBookDTO, GutendexResponseDTO)
   └─ resources/
      └─ application.properties
```

---

## Configuração

1. Configure o PostgreSQL e crie o banco `literalura`.
2. Atualize o arquivo `src/main/resources/application.properties` com seu usuário e senha:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
spring.datasource.username=SEU_USUARIO
spring.datasource.password=SUA_SENHA
```

3. Build e execute a aplicação:

```bash
mvn clean install
mvn spring-boot:run
```

---

## Como Usar

Ao rodar a aplicação, será exibido um menu no console:

```
========== LiterAlura ==========
1 - Buscar livro pelo título (API Gutendex) e salvar
2 - Listar livros registrados
3 - Listar autores registrados
4 - Listar autores vivos em determinado ano
5 - Listar livros por idioma (ES, EN, FR, PT)
0 - Sair
```

### Exemplos de Uso

- **Opção 1:** Buscar livro e salvar

```
Escolha: 1
Informe o título: Dom Casmurro
OK! Salvo: "Dom Casmurro" — Machado de Assis ([pt]) downloads=362
```

- **Opção 2:** Listar livros cadastrados

```
=== Livros cadastrados ===
- Dom Casmurro — Machado de Assis [pt] downloads=362
- Emma — Jane Austen [en] downloads=96753
```

- **Opção 3:** Listar autores cadastrados

```
=== Autores cadastrados ===
- Machado de Assis (1839 - 1908)
   * Dom Casmurro
- Jane Austen (1775 - 1817)
   * Emma
```

- **Opção 4:** Listar autores vivos em determinado ano

```
Informe o ano (ex: 1800): 1800
=== Autores vivos em 1800 ===
- Jane Austen
```

- **Opção 5:** Listar livros por idioma

```
Informe o idioma (ES, EN, FR, PT): PT
=== Livros no idioma 'PT' ===
- Dom Casmurro — Machado de Assis
```

---

## Observações

- Idiomas disponíveis: ES (Espanhol), EN (Inglês), FR (Francês), PT (Português).
- As consultas da opção 1 usam a API Gutendex, e os resultados são armazenados no banco de dados.
- Não há logs SQL exibidos no console, apenas a saída do menu.

---

## Licença

Este projeto é livre para estudo e uso pessoal.
