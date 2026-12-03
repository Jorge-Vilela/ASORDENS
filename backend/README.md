# Às Ordens — API web

API REST desenvolvida em Java com Spring Boot para o gerenciamento de ordens de serviço, atendimento de chamados técnicos, equipes, categorias e relatórios gerenciais.

Projeto acadêmico da disciplina de **Back-End Frameworks** — Centro Universitário Maurício de Nassau (UNINASSAU).

---

## 👥 Integrantes

- **Jorge Vilela**
- **André Gomes Moura**
- **Lucas Matheus Pereira da Silva**
- **Bernardo Augusto Franco**
- **Kauã Nyllo**

---

## 🎯 Funcionalidades

- **Autenticação e autorização:** login via JWT (Bearer Token) com controle de acesso por perfis (`ADMIN`, `AGENTE` e `USER`) e senhas criptografadas com BCrypt.
- **Gestão de chamados:** abertura, listagem paginada e filtrada (por status, prioridade, categoria e texto), assunção de atendimento (`puxar`), interações/mensagens, anexos, resolução e avaliação do atendimento.
- **Equipes e categorias:** cadastro e manutenção de equipes técnicas e de categorias de atendimento com SLA (em horas).
- **Usuários e configurações:** gerenciamento de usuários e preferências do sistema.
- **Relatórios:** consulta de indicadores gerenciais de chamados.
- **Tratamento global de erros:** respostas JSON padronizadas para 400, 401, 403, 404, 409 e 500.
- **Monitoramento:** health check via Spring Boot Actuator.

---

## 🚀 Tecnologias

- **Java** e **Spring Boot** (Web MVC, Data JPA, Validation, Security, Actuator). O Docker usa JDK 21.
- **PostgreSQL** (produção/Docker) e **H2** (testes)
- **JWT (`jjwt`)** — autenticação stateless
- **Springdoc OpenAPI / Swagger UI** — documentação interativa
- **JUnit 5 e Mockito** — testes unitários e de integração (MockMvc)
- **Lombok** e **Maven**
- **Docker e Docker Compose**

---

## 🏗️ Arquitetura

A aplicação segue a arquitetura em camadas, organizada em pacotes por camada:

```
Controller → Service → Repository → Spring Data JPA → PostgreSQL
```

```
br.edu.nassau.asordens
├── controller   # endpoints REST (sem regra de negócio)
├── service      # regras de negócio e transações
├── repository   # acesso a dados (Spring Data JPA)
├── model        # entidades JPA e enums
├── dto          # DTOs de entrada e saída
├── exception    # exceções de domínio e GlobalExceptionHandler
└── seguranca    # SecurityConfig, filtro JWT, JwtService
```

---

## 🗄️ Modelagem de entidades e relacionamentos

| Entidade | Descrição | Relacionamentos |
| :--- | :--- | :--- |
| **Usuario** | Solicitantes, agentes e administradores (`id`, `nome`, `email`, `senha`, `perfil`, `ativo`) | `N:1` com `Equipe` |
| **Equipe** | Grupos de atendimento técnico (`id`, `nome`, `descricao`, `ativo`) | `1:N` com `Usuario` e `Chamado` |
| **Categoria** | Classificação dos chamados e SLA (`id`, `nome`, `horas`) | `1:N` com `Chamado` |
| **Chamado** | Entidade central (`id`, `titulo`, `descricao`, `status`, `prioridade`, `dataAbertura`, `atualizadoEm`, `resolvidoEm`) | `N:1` com `Usuario` (solicitante e agente), `Categoria` e `Equipe`; `1:N` bidirecional com `InteracaoChamado` e `AnexoChamado`; `1:1` bidirecional com `AvaliacaoChamado` |
| **InteracaoChamado** | Histórico de mensagens do chamado (`id`, `texto`, `enviadoEm`, `chamado`, `autor`) | `N:1` com `Chamado` e `Usuario` |
| **AnexoChamado** | Arquivos vinculados ao chamado (`id`, `nome`, `tipo`, `tamanho`, `url`, `chamado`) | `N:1` com `Chamado` |
| **AvaliacaoChamado** | Nota e feedback após a resolução (`id`, `nota`, `comentario`, `dataAvaliacao`, `chamado`) | `1:1` com `Chamado` |
| **Configuracao** | Perfil e preferências pessoais da conta | `1:1` com `Usuario` |

**Enums:** `Perfil`, `StatusChamado`, `PrioridadeChamado`.

---

## 📋 Pré-requisitos

- [Docker](https://www.docker.com/) e [Docker Compose](https://docs.docker.com/compose/) **(recomendado)**
- Para executar fora do Docker, use JDK 21 e PostgreSQL.

---

## ⚙️ Variáveis de ambiente

Para o Compose, defina as variáveis no `.env` da raiz. Para executar com o Maven Wrapper, defina-as no ambiente do terminal antes de iniciar a API.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/chamados_db` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco | `seu_usuario` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco | `sua_senha` |
| `JWT_SECRET` | Chave usada na assinatura dos tokens JWT, com pelo menos 32 bytes | Uma chave local exclusiva |
| `INTEGRACAO_MOBILE_CHAVE` | Chave compartilhada com a API mobile | O mesmo valor nos dois serviços |
| `INTEGRACAO_MOBILE_CONTA_EMAIL` | Conta web usada nos chamados de usuários mobile sem vínculo | `integracao-mobile@exemplo.com` |

---

## 🐳 Como executar com Docker (recomendado)

Na raiz do projeto (onde está o `docker-compose.yml`):

```bash
docker compose up -d --build backend
```

A API fica em `http://localhost:8080`. Esse comando inicia também o PostgreSQL. Para subir o painel web e o mobile, siga o [guia da raiz](../README.md#executar-tudo-com-docker).

Para encerrar os containers:

```bash
docker compose stop backend
```

---

## 💻 Como executar localmente (sem Docker)

1. Garanta que o PostgreSQL está rodando na porta `5432` com o banco `chamados_db` criado.
2. Defina as variáveis de ambiente da seção anterior.
3. Na pasta `backend/`, execute com o Maven Wrapper:

**Linux/macOS**

```bash
./mvnw spring-boot:run
```

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

---

## 🧪 Como executar os testes

Na pasta `backend/`:

**Linux/macOS**

```bash
./mvnw test
```

**Windows PowerShell**

```powershell
.\mvnw.cmd test
```

---

## 🔑 Usuários para teste (seed inicial)

Na inicialização (`DataLoader`), os usuários abaixo são criados automaticamente caso o banco esteja vazio:

| Perfil | E-mail | Senha |
| :--- | :--- | :--- |
| `ADMIN` | `admin@asordens.com` | `Admin123` |
| `AGENTE` | `agente@asordens.com` | `Agente123` |

> Credenciais de **demonstração**, usadas apenas para testes locais.

Para acessar endpoints protegidos, faça login e envie o token no cabeçalho:

```
Authorization: Bearer <seu_token_jwt>
```

---

## 📖 Documentação da API (Swagger / OpenAPI)

Com a aplicação em execução:

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

---

## 🔌 Principais endpoints

### Autenticação e monitoramento (públicos)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Autentica o usuário e retorna o token JWT |
| `POST` | `/api/auth/register` | Cadastra uma conta do perfil `USER` |
| `GET` | `/actuator/health` | Status de saúde da aplicação e do banco |

### Chamados (protegidos)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/chamados` | Lista com paginação, ordenação e filtros como `status`, `prioridade`, `categoriaId` e `titulo` |
| `GET` | `/api/chamados/{id}` | Detalhes de um chamado |
| `POST` | `/api/chamados` | Cria um chamado |
| `PATCH` | `/api/chamados/{id}/assumir` | Atribui o chamado ao agente autenticado e muda o status para `EM_ANDAMENTO` |
| `GET`, `POST` | `/api/chamados/{id}/interacoes` | Lista ou registra mensagens na conversa |
| `PATCH` | `/api/chamados/{id}/finalizar` | Marca o chamado como `RESOLVIDO` |
| `PATCH` | `/api/chamados/{id}/status` | Alterar o status, incluindo `FECHADO` |
| `POST` | `/api/chamados/{id}/entrada-atendente` | Registra a entrada do agente ou administrador para avisar o solicitante no app |
| `POST` | `/api/chamados/{id}/avaliacao` | Registra a avaliação do atendimento |
| `DELETE` | `/api/chamados/{id}` | Remove um chamado (**somente `ADMIN`**) |

### Demais recursos (protegidos)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET`, `POST` | `/api/usuarios`, `/api/equipes`, `/api/categorias` | Consulta e cadastro. Edição e exclusão usam a rota com `/{id}`. |
| `GET` | `/api/relatorios/chamados` | Dados consolidados para relatórios |
| `GET` | `/api/configuracoes` | Consulta as configurações |
| `PUT` | `/api/me`, `/api/me/preferencias` | Atualiza o perfil e as preferências do usuário |

## Integração com o mobile

A API web recebe chamados em `POST /api/integracoes/mobile/chamados` e usa o UUID do mobile para evitar duplicatas. O mesmo conjunto de rotas fornece o catálogo, valida o login vinculado e compartilha mensagens, situação e avaliação. O backend mobile envia a chave no cabeçalho `X-Integracao-Chave`. Consulte o [roteiro da raiz](../README.md#integração-dos-chamados-mobile-com-o-web).

---

## 🚨 Padrão de erros

O tratador de exceções da aplicação usa este formato:

```json
{
  "timestamp": "2026-11-16T12:00:00",
  "status": 404,
  "erro": "Chamado não encontrado",
  "detalhes": null
}
```

| Status | Situação |
| :--- | :--- |
| `400` | Dados inválidos (Bean Validation) |
| `401` | Credenciais inválidas ou token ausente |
| `403` | Perfil sem permissão |
| `404` | Recurso inexistente |
| `409` | Conflito de regra de negócio |
| `422` | Chamado mobile sem conta solicitante ou categoria correspondente |
| `500` | Erro interno inesperado |

---

## Projeto acadêmico

Projeto acadêmico desenvolvido para a disciplina de Back-End Frameworks — Centro Universitário Maurício de Nassau (UNINASSAU).
