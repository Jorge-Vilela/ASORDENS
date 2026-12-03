# AS ORDENS 🛠️

Sistema de gerenciamento de chamados e ordens de serviço com painel web e aplicativo Android. Projeto acadêmico de Back-End Frameworks da UNINASSAU.

## Funcionalidades

- Autenticação JWT e perfis de administrador, agente e usuário.
- Abertura e acompanhamento de chamados, mensagens, anexos e avaliações.
- Gestão de usuários, equipes e categorias com SLA, relatórios e configurações.
- Abertura de chamados pelo app, atendimento pelo painel e chat entre as duas interfaces.

## Tecnologias e estrutura

O painel usa Vue 3 e Vite. A API web usa Java, Spring Boot e PostgreSQL. O app usa JavaScript, Vite e Capacitor. A API mobile usa Kotlin, Spring Boot e MySQL.

```text
Às Ordens/
├── frontend/             # Interface Vue
├── backend/              # API Spring Boot e Maven Wrapper
│   └── migration/        # Migração do banco legado
├── frontend-mobile/      # App Android e versão para navegador
├── backend-mobile/       # API mobile e Gradle Wrapper
└── docker-compose.yml     # Painel, APIs e bancos
```

Consulte os guias da [API web](backend/README.md), da [API mobile](backend-mobile/README.md) e do [app mobile](frontend-mobile/README.md).

## Pré-requisitos

- Docker e Docker Compose para executar os serviços em containers ou apenas o banco.
- Para o front-end local: Node.js **^22.18.0 ou >=24.12.0** e npm.
- Para as APIs fora do Docker, use JDK 21 com PostgreSQL no web e JDK 25 com MySQL no mobile. Os wrappers do Maven e do Gradle estão no repositório.
- Para instalar o app no emulador, use o Android Studio com o SDK 36. Consulte o [guia do app](frontend-mobile/README.md).

Os comandos partem da raiz do projeto, salvo indicação contrária. Para parar um processo no terminal, use Ctrl+C.

## Executar tudo com Docker

Com o Docker em execução, na raiz:

```bash
docker compose up -d --build
```

O Compose inicia o painel, as duas APIs e os bancos. Para testar apenas o painel web em uma instalação nova, o Compose já inclui os valores locais necessários. Abra `http://localhost:5173` e use a conta de demonstração da seção [Acesso inicial](#acesso-inicial).

| Serviço | Endereço |
| --- | --- |
| Painel web | http://localhost:5173 |
| API web | http://localhost:8080 |
| API mobile | http://localhost:8081 |
| Swagger | http://localhost:8080/swagger-ui/index.html |
| Health check | http://localhost:8080/actuator/health |

Para acompanhar os logs ou parar os serviços:

```bash
docker compose logs -f
docker compose stop
```

Os bancos e os anexos do mobile usam volumes persistentes. A porta do painel pode ser alterada com `FRONTEND_PORT`.

## Executar o front-end sozinho

Na raiz do projeto:

```bash
cd frontend
npm ci
npm run dev
```

Acesse o endereço informado pelo Vite, normalmente **http://localhost:5173**. A interface inicia sem o back-end, mas login e recursos que dependem da API precisam de uma API disponível.

Por padrão, as requisições para `/api` passam pelo proxy do Vite para `http://localhost:8080`. Para apontar o proxy para outro servidor, defina `API_PROXY_TARGET` antes de iniciar o Vite. Também é possível definir `VITE_API_URL` como URL base completa da API, por exemplo `http://localhost:8080/api`; nesse caso, confira a configuração de CORS do servidor de destino.

Para gerar e visualizar a versão de produção:

```bash
npm run build
npm run preview
```

## Executar o back-end sozinho

O back-end pode ser executado sem o front-end, mas precisa de um PostgreSQL acessível e da variável `JWT_SECRET`.

### 1. Prepare o banco

**Opção A — somente o banco no Docker:** na raiz, execute:

```bash
docker compose up -d db
```

Por padrão, isso disponibiliza o banco `chamados_db` em `localhost:5432`, com usuário `postgres` e senha `2030` em um volume novo. Se o volume já existir, as credenciais previamente inicializadas permanecem em uso.

**Opção B — PostgreSQL local:** crie um banco chamado `chamados_db` e ajuste usuário, senha e URL conforme seu ambiente. Os valores padrão da aplicação são os mesmos da opção A.

### 2. Configure e inicie a API

Defina uma chave JWT local de pelo menos 32 bytes e execute o Maven Wrapper. Ajuste os dados do banco para seu ambiente. As variáveis valem para a sessão atual do terminal.

**Windows PowerShell:**

```powershell
cd backend
$env:JWT_SECRET = "chave-local-de-demonstracao-com-mais-de-32-bytes"
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/chamados_db"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "2030"
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
cd backend
export JWT_SECRET='chave-local-de-demonstracao-com-mais-de-32-bytes'
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/chamados_db'
export SPRING_DATASOURCE_USERNAME='postgres'
export SPRING_DATASOURCE_PASSWORD='2030'
./mvnw spring-boot:run
```

A API estará em **http://localhost:8080**. Acesse o [Swagger](http://localhost:8080/swagger-ui/index.html) ou o [health check](http://localhost:8080/actuator/health). Para usar front e back localmente, mantenha cada um aberto em um terminal separado.

### Variáveis de ambiente

| Variável | Uso | Padrão local |
| --- | --- | --- |
| `JWT_SECRET` | Chave de assinatura dos tokens; obrigatória para a API local | Sem padrão local |
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/chamados_db` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco | `2030` |
| `API_PROXY_TARGET` | Destino do proxy do Vite | `http://localhost:8080` localmente |
| `VITE_API_URL` | URL base do cliente HTTP do front-end | `/api` |
| `POSTGRES_PASSWORD` | Senha inicial do PostgreSQL no Compose | `2030` |
| `FRONTEND_PORT` | Porta publicada pelo Compose para o front-end | `5173` |
| `MOBILE_JWT_SECRET` | Chave JWT usada pelo backend mobile no Compose | Chave local de demonstração |
| `MYSQL_MOBILE_PASSWORD`, `MYSQL_MOBILE_ROOT_PASSWORD` | Senhas iniciais do MySQL no Compose | Valores locais no Compose |
| `INTEGRACAO_MOBILE_CHAVE` | Chave compartilhada entre as APIs para habilitar a integração | Vazia |
| `INTEGRACAO_MOBILE_CONTA_EMAIL` | Conta web usada como solicitante de chamados de usuários mobile sem vínculo | Vazia |

No Compose, `JWT_SECRET` também tem um valor de demonstração. Use uma chave própria e credenciais adequadas fora do ambiente local; não versione segredos reais. Variáveis em um arquivo `.env` na raiz são lidas pelo Compose, mas não são carregadas automaticamente pelo comando local do Spring Boot.

## Acesso inicial

Em outro computador, ao subir o projeto com um banco web novo, a aplicação cria automaticamente estas contas de demonstração. Elas estão disponíveis no painel web:

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Administrador | `admin@asordens.com` | `Admin123` |
| Agente | `agente@asordens.com` | `Agente123` |

Troque as senhas antes de usar dados reais. Se já houver usuários no banco, as contas acima não são recriadas automaticamente. A inicialização também cria uma equipe e categorias de exemplo quando as respectivas tabelas estão vazias.

## API

A documentação interativa está em [Swagger UI](http://localhost:8080/swagger-ui/index.html), com o documento OpenAPI em `http://localhost:8080/v3/api-docs`. Entre as rotas estão:

| Método | Rota | Finalidade |
| --- | --- | --- |
| `POST` | `/api/auth/login` | Autenticação e obtenção de token |
| `POST` | `/api/auth/register` | Cadastro de usuário |
| `GET`, `POST` | `/api/chamados` | Consulta e abertura de chamados |
| `PATCH` | `/api/chamados/{id}/assumir` | Assumir atendimento |
| `PATCH` | `/api/chamados/{id}/status` | Alterar o status do chamado |
| `PATCH` | `/api/chamados/{id}/finalizar` | Marcar como resolvido e liberar a avaliação |
| `GET`, `POST` | `/api/chamados/{id}/interacoes` | Consultar e enviar mensagens |
| `POST` | `/api/chamados/{id}/avaliacao` | Avaliar atendimento |
| `GET` | `/api/relatorios/chamados` | Consultar relatório |

Para rotas protegidas, envie `Authorization: Bearer <token>`; as permissões dependem do perfil do usuário.

## Integração dos chamados mobile com o web

### Preparar a demonstração

1. Gere uma chave compartilhada. No PowerShell, use `[guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')`.
2. No arquivo `.env` da raiz, adicione `INTEGRACAO_MOBILE_CHAVE=valor_gerado` e substitua `valor_gerado` pela saída do comando. O Compose entrega a mesma chave às duas APIs e aponta o mobile para `http://backend:8080`.
3. Execute `docker compose up -d --build`. Para testar o app, crie uma conta comum no web pela rota de cadastro. Com as APIs em execução, use este exemplo no PowerShell e escolha uma senha de teste:

   ```powershell
   $senha = Read-Host "Senha para o usuario de teste (minimo de 6 caracteres)"
   Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/register" `
     -ContentType "application/json" `
     -Body (@{ nome = "Usuário Teste"; email = "teste@asordens.com"; senha = $senha } | ConvertTo-Json)
   ```

4. Entre no app com essa conta e no painel com a conta de administrador ou agente. O primeiro login mobile vincula o usuário web. Se o mesmo e-mail já existir em uma conta mobile comum, use a mesma senha nas duas contas para criar o vínculo.

### Testar o atendimento

1. Abra um chamado no app. O painel fornece as categorias e a lista de equipes ativas. A equipe é opcional. O app abre os detalhes após enviar o chamado e os anexos.
2. Aguarde o próximo ciclo de exportação e procure o chamado no painel. O backend mobile mantém o chamado no MySQL, e o backend web cria uma cópia no PostgreSQL pelo UUID de origem. O próximo ciclo começa 30 segundos após o fim do anterior.
3. Abra o chamado em **Atendimento** no web. O solicitante recebe um aviso dentro do app enquanto ele está aberto. Envie uma mensagem em qualquer uma das telas para conferir a conversa compartilhada.
4. No painel, marque o chamado como **Resolvido**. Envie uma nota de 1 a 5 pelo app e confira a avaliação no painel. Ao usar **Finalizar chamado**, o app exibe **Chamado Finalizado!**.

Anexos e histórico do chamado permanecem no sistema de origem. O chat, a avaliação e o status de atendimento usam o registro web compartilhado.

Para importar chamados de contas mobile antigas que ainda não têm vínculo, cadastre uma conta comum no web e configure seu e-mail em `INTEGRACAO_MOBILE_CONTA_EMAIL` no `.env`. O e-mail do solicitante original aparece na descrição do chamado. Execute `docker compose up -d backend` para aplicar a configuração ao web.

Se um chamado não aparecer, consulte `docker compose logs --tail=100 backend-mobile`. Um retorno `422` indica que é preciso conferir a conta solicitante ou a correspondência da categoria. Fora do Compose, configure `INTEGRACAO_WEB_URL` na API mobile e a mesma chave compartilhada nos dois processos.

## Testes do back-end

Na pasta `backend/`, execute:

```powershell
# Windows
.\mvnw.cmd test
```

```bash
# Linux/macOS
./mvnw test
```

Os testes usam H2 em memória conforme a configuração de teste do projeto.

## Banco legado

O script `backend/migration/migrar-legado.sql` registra a migração específica do esquema antigo. Nomes históricos de solicitantes e agentes foram associados a contas inativas sem senha de acesso; categorias históricas ausentes receberam SLA inicial de 24 horas, que deve ser revisado. O backup local `asordens-antes-integracao.dump`, quando presente, é ignorado pelo Git.

## Integrantes

- Jorge Vilela
- André Gomes Moura
- Lucas Matheus Pereira da Silva
- Bernardo Augusto Franco
- Kauã Nyllo

