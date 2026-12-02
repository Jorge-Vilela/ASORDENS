# app_chamado
# Backend Mobile — Sistema de Chamados de TI

## 1. Sobre o projeto

Este projeto consiste no desenvolvimento do backend de uma aplicação mobile integrada a um sistema de gerenciamento de chamados de Tecnologia da Informação (TI).

A solução tem como objetivo facilitar a comunicação entre funcionários de diferentes filiais e a equipe central de suporte técnico.

Por meio do aplicativo mobile, os funcionários poderão registrar chamados, informar problemas técnicos, selecionar níveis de prioridade e acompanhar o andamento das solicitações.

Os chamados serão encaminhados à equipe responsável pelo atendimento, que poderá visualizar, atualizar e gerenciar as solicitações por meio da plataforma web integrada ao sistema.

O backend é responsável por processar as requisições recebidas pelo aplicativo, aplicar as regras de negócio, realizar a comunicação com o banco de dados e controlar a autenticação e a segurança dos usuários.

## 2. Objetivo do backend

O principal objetivo deste backend é fornecer uma estrutura responsável pelo funcionamento da aplicação mobile, permitindo:

- Realizar o cadastro de usuários.
- Autenticar usuários por meio de e-mail e senha.
- Gerar e validar tokens de autenticação JWT.
- Registrar novos chamados de suporte técnico.
- Consultar chamados cadastrados.
- Atualizar informações dos chamados.
- Alterar o status das solicitações.
- Gerenciar informações relacionadas aos usuários.
- Armazenar e consultar informações no banco de dados.
- Garantir que as requisições protegidas sejam realizadas por usuários autenticados.

As funcionalidades estão sendo implementadas gradualmente, seguindo uma arquitetura organizada em camadas.

## 3. Tecnologias utilizadas

### Kotlin

Kotlin é a linguagem de programação utilizada no desenvolvimento do backend.

Foi escolhida por oferecer uma sintaxe moderna, objetiva e segura, além de possuir integração com o ecossistema Java e com o Spring Boot.

Entre suas vantagens estão:

- Redução de código repetitivo.
- Recursos de segurança contra referências nulas.
- Compatibilidade com bibliotecas Java.
- Suporte à programação orientada a objetos.
- Integração com frameworks utilizados no desenvolvimento de APIs.

### Spring Boot

Spring Boot é o framework utilizado para estruturar e executar a aplicação backend.

Ele facilita a criação de aplicações Java e Kotlin, oferecendo recursos para configuração de servidores, gerenciamento de dependências, criação de APIs REST e integração com bancos de dados.

Foi escolhido porque permite desenvolver uma aplicação organizada, escalável e com recursos de segurança e persistência de dados.

Principais recursos utilizados:

- Inicialização e gerenciamento da aplicação.
- Criação de controladores REST.
- Injeção de dependências.
- Integração com banco de dados.
- Gerenciamento de segurança.
- Validação de dados recebidos.

### Java JDK 25

O projeto utiliza o Java Development Kit (JDK) 25 como ambiente de desenvolvimento e execução.

Mesmo utilizando Kotlin como linguagem principal, o projeto utiliza a plataforma Java Virtual Machine (JVM), responsável pela execução do código compilado.

A compatibilidade entre Kotlin e Java permite utilizar bibliotecas e ferramentas do ecossistema Java.

### Gradle

Gradle é a ferramenta de automação de build utilizada no projeto.

Sua função é gerenciar as dependências, compilar o código, executar testes e organizar o processo de construção da aplicação.

O projeto utiliza Gradle Kotlin DSL, que permite configurar o processo de build utilizando arquivos escritos em Kotlin.

Arquivo principal de configuração:

`build.gradle.kts`

### MySQL

MySQL é o sistema gerenciador de banco de dados utilizado pelo backend mobile.

Ele é responsável por armazenar informações relacionadas aos usuários, chamados e demais dados necessários ao funcionamento da aplicação.

Foi escolhido por oferecer:

- Armazenamento estruturado de dados.
- Relacionamentos entre tabelas.
- Integridade dos dados.
- Consultas utilizando SQL.
- Integração com Spring Data JPA.

Banco de dados utilizado:

`chamados_mobile`

### Spring Data JPA

Spring Data JPA é utilizado para facilitar a comunicação entre a aplicação e o banco de dados.

Ele permite realizar operações de persistência utilizando interfaces e métodos, reduzindo a necessidade de escrever consultas SQL para operações comuns.

Sua utilização facilita operações como:

- Cadastro de registros.
- Consulta de informações.
- Atualização de dados.
- Exclusão de registros.

### Hibernate

Hibernate é o mecanismo ORM utilizado pelo JPA para realizar o mapeamento entre os objetos Kotlin e as tabelas do banco de dados.

Com ele, as entidades da aplicação podem ser relacionadas às estruturas do MySQL.

Isso reduz a necessidade de manipular diretamente comandos SQL em operações comuns.

### Spring Security

Spring Security é utilizado para implementar os mecanismos de segurança da aplicação.

Sua responsabilidade é controlar o acesso aos recursos protegidos do backend, permitindo definir quais requisições podem ser realizadas sem autenticação e quais exigem um usuário autenticado.

No projeto, foi configurado para trabalhar com autenticação baseada em tokens JWT.

### JWT — JSON Web Token

JWT é o padrão utilizado para transmitir informações de autenticação entre o aplicativo mobile e o backend.

O funcionamento previsto é:

1. O usuário informa seu e-mail e senha.
2. O backend verifica as credenciais.
3. Após a autenticação, é gerado um token JWT.
4. O aplicativo utiliza esse token nas próximas requisições.
5. O backend valida o token antes de permitir o acesso aos recursos protegidos.

O projeto utiliza a biblioteca JJWT para gerar e validar os tokens.

A validade inicial configurada para os tokens é de 24 horas.

### Spring Validation

Spring Validation é utilizado para validar os dados recebidos nas requisições.

Ele permite estabelecer regras para impedir que informações inválidas sejam processadas pela aplicação.

Exemplos:

- Campos obrigatórios.
- Formato válido de e-mail.
- Tamanho mínimo de senha.
- Validação de informações recebidas no cadastro de chamados.

### IntelliJ IDEA

IntelliJ IDEA é o ambiente de desenvolvimento integrado (IDE) utilizado para escrever, organizar, executar e depurar o código.

Foi escolhido por oferecer suporte ao Kotlin, Java, Spring Boot e Gradle.

Também facilita a integração com Git, permitindo acompanhar modificações, realizar commits e enviar atualizações ao GitHub.

### Git e GitHub

Git é utilizado para controlar as versões do código-fonte.

GitHub é utilizado para armazenar remotamente o repositório e permitir o acompanhamento do desenvolvimento.

Essas ferramentas permitem:

- Registrar alterações por meio de commits.
- Acompanhar o histórico do projeto.
- Organizar o desenvolvimento.
- Compartilhar o código com os integrantes da equipe.
- Manter um histórico das implementações.

## 4. Arquitetura e organização do projeto

O backend foi organizado em camadas, separando as responsabilidades de cada parte da aplicação.

Essa organização facilita a manutenção, a compreensão e a evolução do sistema.

Estrutura de diretórios:

```text
backend-chamados-mobile/
│
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── com/
│   │   │       └── chamados/
│   │   │           └── mobile/
│   │   │               │
│   │   │               ├── config/
│   │   │               ├── controller/
│   │   │               ├── dto/
│   │   │               ├── exception/
│   │   │               ├── model/
│   │   │               ├── repository/
│   │   │               ├── service/
│   │   │               │
│   │   │               └── BackendChamadosMobileApplication.kt
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

### Responsabilidade de cada pacote

#### config/

Armazena as configurações gerais da aplicação.

É onde ficam as classes responsáveis por configurar mecanismos como autenticação e segurança.

Arquivos já criados:

- `SecurityConfig.kt`
- `JwtAuthenticationFilter.kt`

#### controller/

Responsável por receber as requisições HTTP enviadas pelo aplicativo e encaminhá-las para a camada de serviços.

É a camada que disponibiliza os endpoints da API.

Arquivos criados:

- `AuthController.kt`
- `ChamadoController.kt`
- `UsuarioController.kt`

#### dto/

DTO significa Data Transfer Object.

São objetos utilizados para transportar informações entre o aplicativo e o backend.

Sua utilização permite controlar quais dados são recebidos e enviados, evitando expor diretamente as entidades internas do sistema.

Arquivos criados:

- `AlteracaoStatusDTO.kt`
- `ChamadoAtualizacaoDTO.kt`
- `ChamadoCadastroDTO.kt`
- `ChamadoResponseDTO.kt`
- `LoginDTO.kt`
- `LoginResponseDTO.kt`
- `UsuarioCadastroDTO.kt`
- `UsuarioResponseDTO.kt`

#### exception/

Responsável pelo tratamento de exceções e erros da aplicação.

Essa camada permite centralizar o tratamento de situações como recursos não encontrados e erros durante o processamento das requisições.

Arquivos criados:

- `GlobalExceptionHandler.kt`
- `RecursoNaoEncontradoException.kt`

#### model/

Contém as entidades que representam os principais objetos do sistema.

Essas classes representam os dados que serão persistidos no banco de dados.

Arquivos criados:

- `Usuario.kt`
- `Chamado.kt`
- `Anexo.kt`
- `HistoricoChamado.kt`

#### repository/

Responsável pela comunicação entre a aplicação e o banco de dados.

Utiliza os recursos do Spring Data JPA para realizar operações de persistência e consulta.

Arquivos criados:

- `ChamadoRepository.kt`
- `UsuarioRepository.kt`

#### service/

Contém a lógica de negócio da aplicação.

Essa camada é responsável por processar as operações solicitadas pelos controllers, aplicar regras de negócio e utilizar os repositories quando necessário.

Arquivos criados:

- `AuthService.kt`
- `ChamadoService.kt`
- `UsuarioService.kt`
- `JwtService.kt`

## 5. Modelagem inicial dos dados

O sistema possui entidades planejadas para representar os principais dados da aplicação.

### Usuário

Representa os funcionários e demais usuários que utilizam o sistema.

Entre as informações previstas estão:

- Identificador único.
- Nome.
- E-mail.
- Hash da senha.
- Identificador da filial.
- Tipo de usuário.
- Situação da conta.
- Data de criação.

As senhas devem ser armazenadas utilizando hash seguro, e nunca em texto puro.

### Chamado

Representa uma solicitação de suporte técnico.

Entre as informações previstas estão:

- Identificador único.
- Título.
- Descrição.
- Categoria.
- Prioridade.
- Status.
- Usuário responsável pela abertura.
- Filial relacionada.
- Técnico responsável.
- Data de criação.
- Data de atualização.

Os níveis de prioridade definidos inicialmente são:

- BAIXA
- MEDIA
- ALTA
- CRITICA

Os status definidos inicialmente são:

- ABERTO
- EM_ATENDIMENTO
- AGUARDANDO_USUARIO
- RESOLVIDO
- FECHADO

### Anexo

Representa os arquivos enviados junto aos chamados, como fotografias e documentos.

Entre as informações previstas estão:

- Identificador do chamado.
- Nome do arquivo.
- Tipo do arquivo.
- Caminho de armazenamento.
- Tamanho do arquivo.
- Data de envio.

### Histórico do chamado

Representa o registro das alterações realizadas durante o atendimento.

Entre as informações previstas estão:

- Identificador do chamado.
- Usuário responsável pela alteração.
- Descrição da alteração.
- Status anterior.
- Novo status.
- Data da alteração.

## 6. Configuração do banco de dados

O projeto utiliza MySQL localmente para armazenar os dados.

Para criar o banco de dados, execute o seguinte comando no MySQL Workbench:

```sql
CREATE DATABASE chamados_mobile
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

O nome do banco de dados utilizado pela aplicação é:

`chamados_mobile`

A conexão é configurada no arquivo:

`src/main/resources/application.properties`

Configuração utilizada:

```properties
spring.application.name=backend-chamados-mobile

server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/chamados_mobile?useSSL=false&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false

app.jwt.secret=${JWT_SECRET}
```

As credenciais são fornecidas por variáveis de ambiente para evitar a exposição de informações sensíveis diretamente no código-fonte.

Variáveis necessárias:

- `DB_USERNAME`: usuário do banco de dados.
- `DB_PASSWORD`: senha do banco de dados.
- `JWT_SECRET`: chave secreta utilizada na assinatura dos tokens JWT.

A chave JWT deve possuir pelo menos 32 bytes para atender ao requisito configurado no serviço de autenticação.

**Importante:** não publique senhas, chaves secretas ou outras credenciais no GitHub.

## 7. Configuração de segurança

A segurança da aplicação está sendo desenvolvida utilizando Spring Security e JWT.

O projeto possui uma configuração inicial de segurança sem estado (stateless).

Isso significa que a aplicação não depende de sessões tradicionais armazenadas no servidor para manter a autenticação dos usuários.

O processo de autenticação utiliza:

- `SecurityConfig.kt`: define as regras de acesso aos endpoints.
- `JwtAuthenticationFilter.kt`: intercepta as requisições e verifica a presença e validade do token.
- `JwtService.kt`: realiza a geração e validação dos tokens JWT.

A configuração inicial permite acesso público às rotas de login e cadastro de usuários, enquanto as demais requisições exigem autenticação.

A integração completa da autenticação com a consulta dos usuários no banco de dados e o controle de permissões ainda faz parte do desenvolvimento.

## 8. Configuração e execução do projeto

### Pré-requisitos

Antes de executar o projeto, é necessário possuir:

- Java JDK 25.
- IntelliJ IDEA.
- MySQL Server 8.
- MySQL Workbench.
- Git.
- Acesso ao repositório do projeto.

### Passo 1 — Clonar o repositório

```bash
git clone URL_DO_REPOSITORIO
```

Entre na pasta do projeto:

```bash
cd backend-chamados-mobile
```

### Passo 2 — Criar o banco de dados

Abra o MySQL Workbench e execute o comando de criação do banco apresentado na seção de configuração do banco de dados.

### Passo 3 — Configurar as variáveis de ambiente

No IntelliJ IDEA, abra as configurações de execução da aplicação.

Na configuração da classe principal, adicione as seguintes variáveis de ambiente:

```text
DB_USERNAME=root
DB_PASSWORD=sua_senha_do_mysql
JWT_SECRET=sua_chave_secreta_com_pelo_menos_32_bytes
```

Substitua os valores de exemplo pelas credenciais locais.

Não compartilhe essas informações nem as envie ao repositório.

### Passo 4 — Sincronizar o Gradle

No IntelliJ IDEA, utilize a opção:

`Sync All Gradle Projects`

Essa operação sincroniza as dependências e configurações definidas no arquivo `build.gradle.kts`.

### Passo 5 — Executar a aplicação

Localize a classe principal:

`BackendChamadosMobileApplication.kt`

Execute a aplicação pelo IntelliJ IDEA.

O servidor está configurado para iniciar na porta:

`8080`

Quando a inicialização for concluída corretamente, o Spring Boot deverá apresentar uma mensagem indicando que a aplicação foi iniciada.

## 9. Principais dependências

As principais dependências utilizadas no projeto são:

| Dependência | Finalidade |
|---|---|
| Spring Boot Starter WebMVC | Desenvolvimento de APIs HTTP |
| Spring Boot Starter Data JPA | Persistência de dados |
| Spring Boot Starter Security | Segurança e autenticação |
| Spring Boot Starter Validation | Validação de dados |
| Spring Boot Starter Actuator | Monitoramento da aplicação |
| Kotlin Reflect | Recursos de reflexão do Kotlin |
| Jackson Kotlin | Conversão de objetos Kotlin para JSON e vice-versa |
| MySQL Connector/J | Comunicação com o MySQL |
| JJWT API | Interface para operações JWT |
| JJWT Impl | Implementação das operações JWT |
| JJWT Jackson | Integração JWT com Jackson |
| Spring Boot DevTools | Recursos de desenvolvimento |
| Kotlin Test / JUnit | Testes automatizados |

As versões das dependências são gerenciadas pelo arquivo `build.gradle.kts`.

## 10. Integração com a plataforma web

O aplicativo mobile e a plataforma web fazem parte do mesmo sistema de gerenciamento de chamados.

O objetivo da arquitetura é permitir que os chamados registrados pelo aplicativo sejam recebidos e gerenciados pela equipe central de suporte técnico na plataforma web.

A integração entre os dois sistemas deverá ocorrer por meio de uma API e de uma estrutura de dados compartilhada ou sincronizada.

A aplicação web utiliza Vue.js no frontend, Java no backend e PostgreSQL na estrutura inicialmente definida pelo grupo.

O backend mobile utiliza Kotlin, Spring Boot e MySQL no ambiente atualmente configurado.

Como os bancos de dados são distintos, a comunicação entre as aplicações precisa ser definida e implementada explicitamente, garantindo que os chamados e suas atualizações sejam disponibilizados corretamente para os dois lados.

## 11. Controle de versão

O projeto utiliza Git para controle de versão e GitHub para hospedagem do repositório remoto.

As alterações são registradas por meio de commits, utilizando mensagens organizadas de acordo com o padrão Conventional Commits.

Exemplos de prefixos:

- `feat`: implementação de novas funcionalidades.
- `fix`: correção de erros.
- `refactor`: reorganização ou melhoria interna do código sem alteração do comportamento.
- `chore`: tarefas de configuração e manutenção.
- `docs`: alterações na documentação.

Exemplos de mensagens:

```text
chore: configura ambiente do backend e conexão MySQL
feat: implementa estrutura inicial de autenticação JWT
docs: atualiza documentação do projeto
```

O arquivo `.gitignore` é utilizado para impedir que arquivos temporários, configurações locais e informações sensíveis sejam enviados ao repositório.

## 12. Situação atual do desenvolvimento

O projeto está em desenvolvimento e sua estrutura inicial já foi configurada.

### Etapas concluídas

- Criação do projeto Kotlin com Spring Boot.
- Configuração do Gradle utilizando Kotlin DSL.
- Configuração do JDK 25.
- Organização inicial dos pacotes.
- Configuração do MySQL.
- Criação do banco de dados `chamados_mobile`.
- Configuração da conexão com o banco.
- Configuração inicial do Spring Data JPA.
- Inclusão das dependências de segurança.
- Configuração inicial do Spring Security.
- Inclusão das dependências JWT.
- Criação do serviço inicial de geração e validação de tokens.
- Criação do filtro de autenticação JWT.
- Integração inicial do filtro com o Spring Security.
- Configuração de variáveis de ambiente.
- Configuração do Git e do GitHub.
- Criação do arquivo `.gitignore`.

### Próximas etapas

- Finalizar a autenticação de usuários com consulta ao banco de dados.
- Implementar o cadastro e a validação de usuários.
- Implementar a codificação segura das senhas.
- Concluir os repositories.
- Implementar as regras de negócio dos services.
- Desenvolver os endpoints dos controllers.
- Finalizar o gerenciamento de chamados.
- Implementar o controle de acesso por tipo de usuário e filial.
- Desenvolver o gerenciamento de anexos.
- Implementar o histórico de alterações dos chamados.
- Realizar testes de integração com o aplicativo mobile.
- Integrar os dados com a plataforma web.

## 13. Considerações finais

O backend mobile está sendo desenvolvido com foco em organização, segurança, manutenção e integração com os demais componentes do sistema.

A utilização de Kotlin e Spring Boot proporciona uma estrutura moderna para o desenvolvimento da API, enquanto MySQL e Spring Data JPA permitem o armazenamento e gerenciamento das informações.

A separação em camadas facilita a evolução do projeto e permite que novas funcionalidades sejam implementadas sem comprometer a organização geral da aplicação.

O desenvolvimento seguirá de forma incremental, com implementação, validação e testes de cada componente até a conclusão da integração com o aplicativo mobile e a plataforma web.
