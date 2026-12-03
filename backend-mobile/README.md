# Às Ordens — API mobile

API em Kotlin e Spring Boot para o aplicativo. O MySQL guarda usuários do mobile, chamados, histórico e metadados dos anexos. As duas APIs trocam dados por HTTP. O [README da raiz](../README.md) descreve o fluxo completo com o painel.

## Executar com Docker

Na raiz do projeto, configure `INTEGRACAO_MOBILE_CHAVE` no `.env` para habilitar o catálogo do web, o login vinculado e o envio de chamados.

```bash
docker compose up -d --build backend-mobile
docker compose logs -f backend-mobile
```

A API mobile fica em `http://localhost:8081`. Esse comando também inicia o MySQL, a API web e o PostgreSQL. Para abrir o painel no navegador, suba também o serviço `frontend` ou siga o [guia da raiz](../README.md#executar-tudo-com-docker).

Os anexos ficam em `/app/uploads/anexos` no container, em um volume do Compose. Os dados do MySQL ficam em outro volume.

## Executar fora do Docker

Use o JDK 25 e um servidor MySQL acessível. Crie o banco `chamados_mobile` e conceda acesso ao usuário que a API usará. Execute na pasta `backend-mobile`:

```powershell
$env:SERVER_PORT = "8081"
$env:DB_USERNAME = "chamados_mobile"
$env:DB_PASSWORD = "senha_do_seu_mysql"
$env:JWT_SECRET = "chave-local-mobile-com-pelo-menos-32-bytes"
$env:INTEGRACAO_WEB_URL = "http://localhost:8080"
$env:INTEGRACAO_MOBILE_CHAVE = "mesma-chave-configurada-na-api-web"
.\gradlew.bat bootRun
```

No Linux ou macOS, exporte as mesmas variáveis e execute `./gradlew bootRun`. Se o MySQL estiver em outro endereço, defina `SPRING_DATASOURCE_URL` com a URL JDBC correspondente.

| Variável | Uso |
| --- | --- |
| `SERVER_PORT` | A porta padrão é `8080`. Use `8081` ao rodar junto com a API web. |
| `SPRING_DATASOURCE_URL` | URL JDBC do MySQL. Por padrão, aponta para `localhost:3306/chamados_mobile`. |
| `DB_USERNAME`, `DB_PASSWORD` | Credenciais do MySQL. |
| `JWT_SECRET` | Chave de assinatura da API mobile, com pelo menos 32 bytes. No Compose, é preenchida por `MOBILE_JWT_SECRET`. |
| `INTEGRACAO_WEB_URL` | URL da API web sem o sufixo `/api`. O Compose usa `http://backend:8080`. |
| `INTEGRACAO_MOBILE_CHAVE` | Chave compartilhada com a API web. |

O Hibernate atualiza o esquema do MySQL durante a inicialização. O wrapper do Gradle está no repositório.

## Contas e integração

- Usuários comuns cadastrados no web obtêm um cadastro mobile vinculado no primeiro login com as credenciais do web. Se já existir uma conta mobile comum com o mesmo e-mail, a senha deve coincidir no primeiro vínculo.
- O cadastro direto do mobile cria uma conta local com o perfil Usuário. Ele exige um `filialId` no formato UUID. Para testar o fluxo integrado, prefira criar a conta no web.
- O app consulta o catálogo de categorias e a lista de equipes ativas do web. Ao criar um chamado, o mobile grava o registro e o exporta no próximo ciclo. Cada ciclo começa 30 segundos após o fim do anterior. A API web usa o UUID do mobile para evitar duplicatas.
- Após a exportação, o status exibido no app vem do painel. O solicitante pode consultar e enviar mensagens e registrar a avaliação pelo app. Anexos e histórico mobile continuam armazenados na origem.

## Principais rotas

Envie `Authorization: Bearer <token>` nas rotas protegidas. O chat, a avaliação e a consulta de situação de um chamado integrado exigem acesso pelo solicitante no mobile.

| Método | Rota | Finalidade |
| --- | --- | --- |
| `POST` | `/api/auth/login` | Autenticar e emitir o JWT do mobile. |
| `POST` | `/api/usuarios` | Criar uma conta comum local. |
| `GET` | `/api/catalogo` | Consultar as categorias e a lista de equipes ativas do web. |
| `GET`, `POST` | `/api/chamados` | Listar e criar chamados. |
| `GET` | `/api/chamados/{id}/situacao` | Consultar status e avaliação. |
| `GET`, `POST` | `/api/chamados/{id}/mensagens` | Consultar e enviar mensagens. |
| `POST` | `/api/chamados/{id}/avaliacao` | Registrar nota e comentário no atendimento web. |
| `GET`, `POST` | `/api/chamados/{id}/anexos` | Listar e enviar anexos. |
| `GET` | `/api/chamados/{id}/historico` | Consultar o histórico local. |

## Testes

Na pasta `backend-mobile`, execute `.\gradlew.bat test` no Windows ou `./gradlew test` no Linux e macOS. Para o teste integrado com o painel e o app, siga o [roteiro de atendimento](../README.md#testar-o-atendimento).
