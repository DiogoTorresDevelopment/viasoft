# Viasoft Product — Backend (Spring Boot) + Frontend (React)

Monorepo com dois projetos simples e prontos para rodar:

- **Backend**: `product` — Spring Boot 3.5.5 + JPA (MySQL) + Flyway + MapStruct + OpenAPI
- **Frontend**: `product-web` — React 19 + Vite + TypeScript + React Query + React Router + RHF + Zod

> **Objetivo**: CRUD de *Produtos* e *Categorias*, com filtros e paginação no backend e uma UI mínima no frontend.

---

## Tabela de conteúdos

1. [Requisitos](#requisitos)
2. [Clonando o repositório](#clonando-o-repositório)
3. [Backend — `product`](#backend--product)
   - [Stack e versões](#stack-e-versões)
   - [Configuração de banco](#configuração-de-banco)
   - [Perfis e propriedades](#perfis-e-propriedades)
   - [Executando](#executando)
   - [Testes](#testes)
   - [APIs úteis](#apis-úteis)
   - [Estrutura de pastas](#estrutura-de-pastas-backend)
4. [Frontend — `product-web`](#frontend--product-web)
   - [Stack e versões](#stack-e-versões-frontend)
   - [Executando](#executando-frontend)
   - [Estrutura de pastas](#estrutura-de-pastas-frontend)
5. [Fluxo de desenvolvimento](#fluxo-de-desenvolvimento)
6. [Licença](#licença)

---

## Requisitos

- **Java**: 17+ (o `pom.xml` está em 17; funciona também em 21)
- **Maven**: 3.9+
- **Node.js**: 22.x (desenvolvido com 22.18.0)
- **MySQL**: 8.0+

> **Dica (Windows/PowerShell)**: alguns comandos Maven exigem `--%` para evitar que o PowerShell quebre os argumentos de linha.

---

## Clonando o repositório

```bash
# via HTTPS
git clone <URL-DO-SEU-REPO>.git
cd <PASTA-CLONADA>

# ou via SSH
git clone git@github.com:<USER>/<REPO>.git
```

> Depois de clonar, você terá as pastas `product/` (backend) e `product-web/` (frontend).

---

## Backend — `product`

### Stack e versões

- Spring Boot **3.5.5**
- Java **17**
- Principais dependências:
  - `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`
  - **MySQL Connector/J**
  - **Flyway** (migrações)
  - **Springdoc OpenAPI** (Swagger UI)
  - **MapStruct** (mapeamento Entity ⇄ DTO) + `lombok-mapstruct-binding`
  - **Lombok**
  - **Actuator** (observabilidade)

### Configuração de banco

Crie o banco local:

```sql
CREATE DATABASE challenge_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

No perfil **dev** o aplicativo aponta para `jdbc:mysql://localhost:3306/challenge_db` com usuário `root` (ajuste conforme seu ambiente).

As migrações do Flyway moram em `src/main/resources/db/migration` e rodam automaticamente na inicialização (`V1__init.sql`, `V2__add_audit_columns.sql`).

### Perfis e propriedades

Arquivos em `src/main/resources/`:

- `application.properties` – base comum
- `application-dev.properties` – perfil de desenvolvimento (mysql local, logs, etc.)
- `application-test.properties` – testes
- `application-prod.properties` – produção (exemplo)

Ative o perfil **dev** de uma das formas:

- **Maven (PowerShell):**

  ```powershell
  mvn --% -Dspring-boot.run.profiles=dev spring-boot:run
  ```

- **Variável de ambiente:**

  ```bash
  set SPRING_PROFILES_ACTIVE=dev     # Windows CMD
  export SPRING_PROFILES_ACTIVE=dev  # Linux/Mac
  mvn spring-boot:run
  ```

- **VS Code (launch.json)**: adicionar `"env": {"SPRING_PROFILES_ACTIVE": "dev"}` na configuração de execução.

### Executando

Na pasta `product/`:

```bash
# compila e roda testes
mvn clean verify

# executa no perfil dev
mvn --% -Dspring-boot.run.profiles=dev spring-boot:run
```

Se o perfil **dev** estiver ativo e o banco acessível, o app sobe em `http://localhost:8080` e semeia dados via `DevDataSeeder`.

### Testes

- `mvn test` — unitários e de integração (Testcontainers configurado no escopo `test`).

### APIs úteis

- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **Actuator**:
  - Health: `http://localhost:8080/actuator/health`
  - Info: `http://localhost:8080/actuator/info` (inclui metadados do app configurados em `ActuatorInfoConfig`)

### Estrutura de pastas (backend)

```
product/
├─ src/main/java/com/viasoft/product
│  ├─ ProductApplication.java
│  ├─ product/
│  │  ├─ domain/      # Entidades JPA (BaseEntity, Category, Product)
│  │  ├─ dto/         # DTOs (Create/Update/Response + filtros)
│  │  ├─ mapper/      # MapStruct (MapStructConfig, CategoryMapper, ProductMapper)
│  │  ├─ repository/  # Spring Data + Specifications
│  │  ├─ service/     # Regras de negócio (CategoryService, ProductService)
│  │  └─ web/         # Controllers REST
│  └─ shared/
│     ├─ config/      # Jackson, JPA Auditing, OpenAPI, Web(CORS), Actuator, CorrelationId
│     ├─ error/       # Exceptions e GlobalExceptionHandler (RFC 7807)
│     └─ infra/       # HealthIndicator, FlywayConfig, DevDataSeeder, Profiles
├─ src/main/resources/
│  ├─ application-*.properties
│  ├─ db/migration/   # scripts Flyway
│  ├─ logback-spring.xml
│  └─ ValidationMessages.properties
└─ pom.xml
```

---

## Frontend — `product-web`

### Stack e versões (frontend)

- React **19.1.1**
- Vite **7.1.2**
- TypeScript **5.8.x**
- React Router **7**
- React Query **5**
- React Hook Form **7** + **Zod** **4**
- Axios
- Tailwind CSS **3** (classes já utilizadas; caso necessário, inicialize com `npx tailwindcss init -p`)

### Executando (frontend)

Na pasta `product-web/`:

```bash
npm install
npm run dev
```

- A aplicação inicia em `http://localhost:5173` (default do Vite).
- O frontend espera o backend em `http://localhost:8080`. O `axios` está configurado em `src/lib/api.ts` (ajuste se necessário).

### Estrutura de pastas (frontend)

```
product-web/
├─ src/
│  ├─ components/
│  │  ├─ ErrorAlert.tsx      # Mostra ProblemDetails do backend
│  │  └─ Pagination.tsx      # Componente de paginação
│  ├─ lib/
│  │  ├─ api.ts              # Axios (baseURL e interceptors)
│  │  └─ queryClient.ts      # Configuração do React Query
│  ├─ pages/
│  │  ├─ CategoriesPage.tsx  # Listagem + filtro + paginação
│  │  ├─ CategoryForm.tsx    # Form de criação/edição
│  │  ├─ ProductsPage.tsx    # Listagem + filtros + paginação
│  │  └─ ProductForm.tsx     # Form de criação/edição
│  ├─ services/
│  │  ├─ categories.ts       # Chamadas REST de categoria
│  │  └─ products.ts         # Chamadas REST de produto
│  ├─ types/
│  │  └─ api.ts              # Tipos compartilhados (DTOs, Page, ProblemDetail)
│  ├─ App.tsx, main.tsx, index.css, ...
└─ package.json
```

---

## Fluxo de desenvolvimento

1. **Suba o backend** no perfil `dev` (MySQL local + Flyway migra as tabelas + seeder inclui dados demo).
2. **Suba o frontend** com `npm run dev`.
3. **Acesse a UI** em `http://localhost:5173` e/ou a **Swagger UI** do backend em `http://localhost:8080/swagger-ui/index.html`.
4. Logs do backend incluem `X-Correlation-Id` por requisição (útil para rastreio de erros). As respostas de erro seguem **RFC 7807** (*Problem Details*).

---

## Licença

Este projeto é entregue **como exemplo técnico**. Use, adapte e distribua conforme sua necessidade.
