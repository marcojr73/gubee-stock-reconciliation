# Conventions & Architecture - Gubee controle de estoque

## Objective

Definir as convenções e padrões de arquitetura para o desenvolvimento da aplicação.

---

## Stack
- Java 21
- Spring boot
- Maven
- Apache Kafka
- OpenAPI 3 / Swagger

## Tests
- JUnit
- Mockito

## Nomenclature

| Elemento             | Convenção    | Exemplo                   |
|----------------------|--------------|---------------------------|
| Pastas               | camelCase    | `useCase`                 |
| Classes              | PascalCase   | `CreateUserUseCase`       |
| Interfaces           | PascalCase   | `UserRepository`          |
| Métodos              | camelCase    | `createUser()`            |
| Variáveis            | camelCase    | `userName`                |
| Constantes           | SNAKE_CASE   | `MAX_RETRY`               |
| Pacotes              | lowercase    | `com.project.auth`        |
| Arquivos `.md`       | kebab-case   | `create-user-use-case.md` |
| Endpoints REST       | kebab-case   | `/sign-in`                |
| Campos JSON          | camelCase    | `createdAt`               |

## Architecture
- Hexagonal architecture (Ports and Adapters)

```text

src/main/java/com/api
 ├── domain
 │   ├── model
 │   └── exception
 │
 ├── application
 │   ├── port
 │   │   ├── inbound
 │   │   └── outbound
 │   └── usecase
 │
 └── adapter
     ├── inbound
     │   ├── controller
     │   └── dto
     │   
     └── outbound
         ├── repository
         └── dto