# Restful Web Services — Arquitetura Hexagonal

[![CI](https://github.com/Higur1/restful-web-services-hexagonal/actions/workflows/ci.yml/badge.svg)](https://github.com/Higur1/restful-web-services-hexagonal/actions/workflows/ci.yml)

[English](README.md) · **Português**

API REST construída com **Java 21** e **Spring Boot 4**, organizada com **arquitetura hexagonal (ports and adapters)** e princípios de clean architecture. Gerencia usuários e posts, com autenticação JWT, validação no domínio, mensagens de erro internacionalizadas e uma suíte de testes que cobre todas as camadas.

> Projeto de estudo focado em arquitetura, testes e boas práticas de design de APIs.

## Destaques

- **Arquitetura hexagonal**: camadas de domínio, aplicação e infraestrutura separadas — o domínio não tem dependência de framework.
- **Use cases como cidadãos de primeira classe**: `CreateUser`, `GetFeed`, `ActivatePost`, `Login` e outros, uma classe por operação.
- **Validação de domínio que acumula violações**: em vez de parar no primeiro erro, os validadores coletam todas as violações de campo e retornam tudo de uma vez em uma resposta de erro estruturada.
- **Internacionalização (i18n)**: mensagens de erro em inglês e português brasileiro (`messages.properties` / `messages_pt_BR.properties`).
- **Validação de telefone com libphonenumber** no formato E.164, independente de locale.
- **Autenticação JWT** com Spring Security e hash de senha com BCrypt.
- **Migrations com Flyway** e `ddl-auto: validate` — o schema é versionado, nunca gerado automaticamente.
- **Versionamento de API**: usuários expostos em `/api/v1` e `/api/v2`.
- **Soft delete**: usuários e posts são desativados/ativados em vez de removidos fisicamente.
- **Testes em todas as camadas**: 43 classes de teste cobrindo domínio, use cases da aplicação e infraestrutura, com **Testcontainers** (PostgreSQL real) nos testes de integração e **JaCoCo** para cobertura.
- **CI com GitHub Actions** executando a suíte de testes a cada push e pull request.

## Stack

| Área | Tecnologias |
|---|---|
| Linguagem / runtime | Java 21 |
| Framework | Spring Boot 4 (WebMVC, Data JPA, Security, Actuator) |
| Banco de dados | PostgreSQL, Flyway |
| Autenticação | JWT (jjwt), BCrypt |
| Documentação | springdoc-openapi (Swagger UI), HATEOAS |
| Testes | JUnit 5, Testcontainers, spring-security-test, JaCoCo |
| Build / CI | Maven, GitHub Actions |

## Arquitetura

```
src/main/java/io/github/higur/restful_web_services/
├── domain/           # Entidades, enums, validadores, ports de repositório (sem framework)
│   ├── user/
│   ├── post/
│   └── shared/
├── application/      # Use cases e mappers
│   ├── auth/
│   ├── user/
│   └── post/
└── infrastructure/   # Adapters: controllers HTTP, persistência, segurança, i18n, seed
    ├── user/
    ├── post/
    └── shared/
```

A regra de dependência aponta para dentro: a infraestrutura depende da aplicação, a aplicação depende do domínio, e o domínio não depende de nada.

## Visão geral da API

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/v1/auth/login` | Autenticar e receber um JWT |
| POST | `/api/v1/users` · `/api/v2/users` | Criar usuário |
| GET | `/api/v1/users` · `/api/v2/users` | Listar usuários (paginado) |
| GET | `/api/v1/users/{id}` · `/api/v2/users/{id}` | Buscar usuário por id |
| PUT | `/api/v1/users/{id}` · `/api/v2/users/{id}` | Atualizar usuário |
| DELETE | `/api/v1/users/{id}` · `/api/v2/users/{id}` | Desativar usuário (soft delete) |
| PATCH | `/api/v1/users/{id}/activate` · `/api/v2/users/{id}/activate` | Ativar usuário |
| POST | `/api/v1/posts` | Criar post (autenticado) |
| GET | `/api/v1/posts` | Feed (paginado) |
| GET | `/api/v1/posts/{id}` | Buscar post por id |
| GET | `/api/v1/posts/user/{userId}` | Posts de um usuário (paginado) |
| PATCH | `/api/v1/posts/{id}/activate` | Ativar post |
| PATCH | `/api/v1/posts/{id}/deactivate` | Desativar post |

Uma coleção do Postman pronta para importar está incluída: `restful-web-services.postman_collection.json`.

## Rodando localmente

### Pré-requisitos

- Java 21
- PostgreSQL rodando localmente (ou via Docker)
- Maven (ou use o wrapper incluído `./mvnw`)

### Configuração

A configuração é lida de variáveis de ambiente — nenhuma credencial é versionada:

| Variável | Descrição |
|---|---|
| `DB_URL` | URL JDBC, ex.: `jdbc:postgresql://localhost:5432/restful_web_services` |
| `DB_USERNAME` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco |
| `JWT_KEY` | Segredo usado para assinar os tokens JWT |

Veja `src/main/resources/application-dev-example.yml` como modelo. Os arquivos reais `application-dev.yml` e `.env` são ignorados pelo Git.

### Executar

```bash
./mvnw spring-boot:run
```

O Flyway aplica as migrations na inicialização. O Swagger UI fica em `/swagger-ui.html` e o health check em `/actuator/health`.

### Testes

```bash
./mvnw test
```

Os testes de integração usam Testcontainers, então o Docker precisa estar rodando. O relatório de cobertura do JaCoCo é gerado em `target/site/jacoco/`.

## O que pratiquei aqui

- Separar regras de negócio do código de framework, testando cada camada isoladamente
- Desenhar respostas de erro que ajudam quem consome a API (todas as violações de campo de uma vez, localizadas)
- Versionar uma API sem duplicar use cases
- Tratar o schema do banco como código, com Flyway + validação do Hibernate
- Manter segredos fora do repositório desde o primeiro dia

## Autor

**Higor Hungria** — desenvolvedor backend focado em Java e Spring Boot.
[GitHub](https://github.com/Higur1) · [LinkedIn](https://www.linkedin.com/in/higorhungria/)
