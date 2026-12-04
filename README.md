# 💳 E-commerce Pagamentos API

API RESTful desenvolvida em **Java 17** com **Spring Boot**, **Gradle**, **PostgreSQL**, **OpenFeign**, **Spring Security (JWT)** e **Docker**, como solução para o **Desafio Técnico — Desenvolvedor Back-end Júnior | Juntos Se Faz**.

A aplicação simula o fluxo de pagamento de um e-commerce de camisas, permitindo criar, consultar, filtrar, aprovar e cancelar transações integradas em tempo real ao **Gateway de Pagamentos da Juntos Se Faz (Ambiente Staging/Sandbox)**.

---

## 🛠️ Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 4.2.0** (Spring Web, Spring Data JPA, Validation, Spring Security)
- **Gradle**
- **PostgreSQL**
- **OpenFeign** (Integração HTTP declarativa com o Gateway)
- **JJWT (`io.jsonwebtoken`)** (Autenticação e autorização Stateless com Bearer Token)
- **MapStruct & Lombok** (Mapeamento DTO ↔ Entity, logs estruturados com `@Slf4j`)
- **SpringDoc OpenAPI / Swagger UI** (Documentação interativa obrigatória)
- **JUnit 5 & Mockito** (Testes unitários de Mapper, Service e Controller)
- **Docker & Docker Compose**

---

## 🏛️ Arquitetura do Projeto

O projeto segue uma arquitetura em camadas com responsabilidades bem definidas:

```text
src/main/java/com/desafio/pagamento_api
├── controller               # Endpoints REST e GlobalExceptionHandler
├── business                 # Regras de negócio
│   ├── dto (in / out)       # DTOs de entrada e saída
│   ├── mapper               # Interfaces MapStruct
│   └── service              # PagamentoService e UsuarioService
└── infrastructure           # Infraestrutura e persistência
    ├── client               # JuntosSeFazClient (OpenFeign)
    ├── entity               # Entidades JPA (PagamentoEntity, UsuarioEntity)
    ├── enums                # MetodoPagamentoEnum, StatusPagamentoEnum
    ├── exceptions           # Exceções customizadas
    ├── repository           # Interfaces Spring Data JPA
    └── security             # JwtUtil, JwtRequestFilter, SecurityConfig, UserDetailsServiceImpl
```

---

## 🔗 Integração de Pagamentos e Fluxo

- **Gateway escolhido:** **Juntos Se Faz** (`https://www.juntosefaz.com.br/gateway/api/v1`)
- **Autenticação no Gateway:** `Authorization: Bearer ${GATEWAY_TOKEN}`

### Fluxo da Transação:
1. O cliente envia `POST /api/pagamentos` com os dados da compra (produto, quantidade, valor, e-mail e método de pagamento).
2. A API valida os dados (`@Valid`), salva a transação no PostgreSQL com status inicial **`PENDENTE`** e gera uma referência (`PAGAMENTO-{id}`).
3. O `JuntosSeFazClient` envia a cobrança para `POST /payments` no Sandbox da Juntos Se Faz.
4. **Sucesso:** A API atualiza o registro com `gatewayPagamentoId`, `pixCode` (quando `PIX`) e o status retornado (`PENDENTE`, `APROVADO` ou `RECUSADO`).
5. **Falha na integração:** A exceção é capturada, o status é salvo como **`ERRO`** no banco e a API retorna `502 Bad Gateway` com mensagem tratada pelo `GlobalExceptionHandler`.
6. **Transições de estado:** Pagamentos `PENDENTE` podem ser aprovados (`POST /api/pagamentos/{id}/aprovar`) ou cancelados (`POST /api/pagamentos/{id}/cancelar`) diretamente no gateway e atualizados no banco.

---

## 🔐 Variáveis de Ambiente (`.env.example`)

Nenhuma credencial ou senha é armazenada no código-fonte. Utilize o arquivo `.env.example` na raiz do projeto como referência:

```env
DB_URL=jdbc:postgresql://localhost:5432/ecommerce_pagamentos
DB_USERNAME=postgres
DB_PASSWORD=sua_senha_aqui

GATEWAY_BASE_URL=https://www.juntosefaz.com.br/gateway/api/v1
GATEWAY_TOKEN=seu_token_aqui
```

---

## 🚀 Como Executar o Projeto

### Pré-requisitos
- **Java 17**
- **PostgreSQL** rodando na porta `5432` com o banco `ecommerce_pagamentos` criado (ou **Docker Desktop**)
- Token de testes gerado em `https://www.juntosefaz.com.br/gateway/conta`

### Opção 1: Execução Local (Gradle / IntelliJ)
1. Clone o repositório:
   ```bash
   git clone https://github.com/marcosarauujo/desafio_pagamentos_api.git
   cd pagamento_api
   ```
2. Configure as variáveis de ambiente (`DB_PASSWORD` e `GATEWAY_TOKEN`) no seu sistema ou no *Edit Configurations* do IntelliJ.
3. Execute a aplicação:
   ```bash
   # Windows
   .\gradlew.bat bootRun

   # Linux / Mac
   ./gradlew bootRun
   ```

### Opção 2: Execução com Docker Compose
1. Gere o `.jar` da aplicação:
   ```bash
   .\gradlew.bat clean bootJar
   ```
2. Crie um arquivo `.env` na raiz com base no `.env.example` e suba os containers:
   ```bash
   docker compose up --build
   ```

---

## 📖 Documentação da API (Swagger UI)

Com a aplicação rodando, acesse o Swagger UI no navegador:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### Como testar os endpoints protegidos no Swagger:
1. Crie um usuário em `POST /usuario` (`nome`, `email`, `senha`).
2. Faça login em `POST /usuario/login` (`email`, `senha`) para obter o token JWT.
3. Clique no botão **Authorize** no topo do Swagger UI, cole apenas o token (sem o prefixo `Bearer `) e confirme.
4. Teste livremente os endpoints em `/api/pagamentos`.

---

## 🧪 Como Executar os Testes

O projeto possui testes unitários com **JUnit 5** e **Mockito** cobrindo `PagamentoMapper`, `PagamentoService` (cenários de sucesso, regras de negócio e falhas de integração com o gateway) e `PagamentoController` (`MockMvc`):

```bash
# Windows
.\gradlew.bat test

# Linux / Mac
./gradlew test
```

---

## 🤖 Uso de Inteligência Artificial

Em conformidade com as diretrizes do desafio, registro o uso de Inteligência Artificial (Antigravity / Gemini) como ferramenta de apoio e mentoria durante o desenvolvimento:
- **Etapas utilizadas:** desenho inicial da arquitetura em camadas, configuração de variáveis de ambiente e Docker Compose, implementação dos testes unitários com Mockito/MockMvc (incluindo simulação de falhas no gateway) e revisão da documentação (`README.md`).
- **Revisão e validação:** todo o código sugerido foi analisado, adaptado ao padrão do projeto, compilado localmente e validado na prática por meio dos testes automatizados, Postman, Swagger UI e chamadas reais ao ambiente Staging da Juntos Se Faz.
