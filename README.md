# SysManutenção

Plataforma web que conecta clientes a profissionais de manutenção. O cliente abre um chamado descrevendo o serviço de que precisa, profissionais da mesma cidade visualizam a demanda e as duas partes conversam por um chat interno até a conclusão do atendimento. O sistema conta ainda com um mural onde profissionais publicam trabalhos executados e um painel administrativo para moderação.

Projeto desenvolvido em Java com Spring Boot como trabalho acadêmico.

---

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Persistência | Spring Data JPA / Hibernate |
| Banco de dados | MySQL 8 |
| Segurança | Spring Security + JWT (jjwt 0.11.5), hash BCrypt |
| Front-end | HTML, CSS e JavaScript puros (sem framework) |
| Build | Maven (wrapper incluso) |

---

## Funcionalidades

**Autenticação e perfis.** Cadastro e login com três tipos de usuário — cliente, profissional e administrador. A autenticação usa JWT sem estado, e as senhas são gravadas com BCrypt. Há proteção contra força bruta: após cinco tentativas malsucedidas, o e-mail fica bloqueado por cinco minutos.

**Chamados.** O cliente abre um chamado informando título, descrição, categoria e prioridade, com possibilidade de anexar uma foto. Os chamados são filtrados por cidade, de modo que cada profissional vê apenas as demandas da sua região. O status é atualizado ao longo do atendimento.

**Chat interno.** Cliente e profissional trocam mensagens vinculadas ao chamado, com histórico de conversa e listagem de contatos.

**Mural de trabalhos.** Profissionais publicam posts com foto dos serviços realizados. Outros usuários podem curtir e comentar, e o autor do post responde aos comentários.

**Painel administrativo.** O administrador acompanha os registros de acesso (usuário, IP, dispositivo e localização), bloqueia ou remove usuários, modera mensagens e posts, e gerencia os anúncios exibidos na plataforma.

**Registro de acesso com geolocalização.** Cada login gera um registro com IP e dispositivo. Quando habilitado, o sistema consulta o serviço ip-api.com para resolver a região a partir do IP; desligado, usa a cidade informada no perfil.

---

## Pré-requisitos

Antes de rodar o projeto você precisa ter instalado o JDK 17 ou superior e um servidor MySQL 8 em execução. O Maven não precisa ser instalado — o projeto acompanha o wrapper (`mvnw`).

---

## Como executar

### 1. Clonar o repositório

```bash
git clone https://github.com/pedroumtcf/sysmanutencao.git
cd sysmanutencao
```

### 2. Criar o banco de dados

```sql
CREATE DATABASE sysmanutencao_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Recomenda-se criar um usuário dedicado em vez de usar o `root`:

```sql
CREATE USER 'sysmanut_app'@'localhost' IDENTIFIED BY 'sua_senha_aqui';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
  ON sysmanutencao_db.* TO 'sysmanut_app'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Configurar as credenciais

**Este passo é obrigatório.** O arquivo `application.properties` versionado não contém nenhuma senha — todos os valores sensíveis vêm de fora. Sem essa configuração a aplicação não sobe, e isso é intencional.

Copie o arquivo de exemplo:

```bash
cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
```

No Windows, pelo Prompt de Comando:

```cmd
copy src\main\resources\application-local.properties.example src\main\resources\application-local.properties
```

Abra o arquivo criado e preencha os quatro valores. Para gerar o segredo do JWT:

```bash
openssl rand -base64 48
```

No PowerShell, caso não tenha o OpenSSL:

```powershell
[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Max 256 }))
```

O arquivo `application-local.properties` está no `.gitignore` e nunca deve ser enviado ao repositório.

### 4. Rodar a aplicação

```bash
./mvnw spring-boot:run
```

No Windows:

```cmd
mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`. Abra `http://localhost:8080/login.html` no navegador.

No primeiro start o sistema cria automaticamente a conta de administrador com o e-mail e a senha que você definiu no `application-local.properties`.

---

## Configuração

Todas as propriedades aceitam variáveis de ambiente, o que facilita o deploy. As que aparecem sem valor padrão são obrigatórias.

| Propriedade | Variável de ambiente | Padrão | Descrição |
|---|---|---|---|
| `spring.datasource.url` | `DB_URL` | `jdbc:mysql://localhost:3306/sysmanutencao_db` | Endereço do banco |
| `spring.datasource.username` | `DB_USERNAME` | — | Usuário do MySQL |
| `spring.datasource.password` | `DB_PASSWORD` | — | Senha do MySQL |
| `spring.jpa.hibernate.ddl-auto` | `JPA_DDL_AUTO` | `validate` | Use `update` no primeiro start para criar as tabelas |
| `server.port` | `SERVER_PORT` | `8080` | Porta da aplicação |
| `app.jwt.secret` | `JWT_SECRET` | — | Segredo de assinatura do token (mínimo 32 bytes) |
| `app.jwt.expiration-ms` | `JWT_EXPIRATION_MS` | `86400000` | Validade do token, em milissegundos |
| `app.cors.allowed-origins` | `CORS_ORIGIN` | `http://localhost:8080` | Origem liberada no CORS |
| `app.admin.email` | `ADMIN_EMAIL` | `admin@sysmanutencao.com` | E-mail da conta de administrador |
| `app.admin.senha` | `ADMIN_SENHA` | — | Senha da conta de administrador |
| `app.admin.nome` | `ADMIN_NOME` | `Administrador do Sistema` | Nome exibido do administrador |
| `app.geoip.enabled` | `GEOIP_ENABLED` | `false` | Consulta o ip-api.com para resolver a região do acesso |

Na primeira execução, as tabelas ainda não existem e o `validate` faz a aplicação falhar. Rode uma vez com `JPA_DDL_AUTO=update` (ou ajuste a linha no `application-local.properties`) e depois volte para `validate`.

---

## Estrutura do projeto

```
src/main/java/br/com/sysmanutencao/
├── config/          Configuração de segurança, CORS e seed do administrador
├── controller/      Endpoints REST
├── dto/             Objetos de transferência (evitam expor a entidade)
├── model/           Entidades JPA
├── repository/      Interfaces Spring Data
├── security/        JWT, filtro de autenticação e controle de tentativas
├── service/         Regras de negócio
└── util/            Validação de imagem e utilitários de IP

src/main/resources/
├── static/          Front-end (HTML, CSS, JS)
└── application.properties
```

---

## API

Todas as rotas sob `/api/**` exigem o cabeçalho `Authorization: Bearer <token>`, com exceção do login e do cadastro. As rotas sob `/api/admin/**` exigem adicionalmente o papel de administrador.

### Autenticação

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/auth/login` | Autentica e devolve o token JWT |
| `POST` | `/api/usuarios` | Cadastra um novo usuário |

Exemplo de login:

```json
POST /api/auth/login
{
  "email": "cliente@exemplo.com",
  "senha": "sua-senha",
  "tipoUsuario": "cliente"
}
```

A resposta traz o token e os dados do usuário:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "usuario": { "id": 1, "nome": "...", "email": "...", "tipoUsuario": "cliente" }
}
```

### Usuários

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/usuarios/me` | Dados do usuário autenticado |
| `GET` | `/api/usuarios/perfil-publico` | Perfil público de um usuário |
| `GET` | `/api/usuarios/contatos` | Contatos com quem há conversa |
| `PUT` | `/api/usuarios/perfil` | Atualiza o perfil |

### Chamados

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/chamados` | Abre um chamado |
| `POST` | `/api/chamados/{id}/foto` | Anexa foto ao chamado |
| `GET` | `/api/chamados` | Lista todos os chamados |
| `GET` | `/api/chamados/cliente/{email}` | Chamados de um cliente |
| `GET` | `/api/chamados/cidade/{cidade}` | Chamados de uma cidade |
| `PUT` | `/api/chamados/{id}/status` | Atualiza o status |

### Mensagens

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/mensagens` | Envia mensagem |
| `GET` | `/api/mensagens/conversa` | Histórico entre dois usuários |
| `GET` | `/api/mensagens/recebidas` | Mensagens recebidas |

### Mural de trabalhos

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/posts` | Publica um trabalho |
| `GET` | `/api/posts` | Lista as publicações |
| `GET` | `/api/posts/cidade/{cidade}` | Publicações por cidade |
| `POST` | `/api/posts/{id}/curtir` | Curte uma publicação |
| `POST` | `/api/posts/{id}/comentarios` | Comenta uma publicação |
| `POST` | `/api/posts/comentarios/{id}/responder` | Responde a um comentário |
| `DELETE` | `/api/posts/{id}` | Remove a própria publicação |

### Administração

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/admin/acessos` | Registros de acesso |
| `GET` | `/api/admin/usuarios` | Lista de usuários |
| `PUT` | `/api/admin/usuarios/{id}/bloqueio` | Bloqueia ou desbloqueia |
| `DELETE` | `/api/admin/usuarios/{id}` | Remove usuário |
| `GET` | `/api/admin/mensagens` | Mensagens da plataforma |
| `DELETE` | `/api/admin/mensagens/{id}` | Remove mensagem |
| `GET` | `/api/admin/posts` | Publicações da plataforma |
| `DELETE` | `/api/admin/posts/{id}` | Remove publicação |
| `GET` | `/api/admin/anuncios` | Lista anúncios |
| `POST` | `/api/admin/anuncios` | Cria anúncio |
| `PUT` | `/api/admin/anuncios/{id}/ativo` | Ativa ou desativa anúncio |

---

## Segurança

Nenhuma credencial é versionada. O `application.properties` do repositório contém apenas referências a variáveis, e os valores reais ficam no `application-local.properties`, ignorado pelo Git.

As senhas são armazenadas com BCrypt e nunca trafegam de volta ao cliente. A autenticação é feita por JWT assinado em HS256, sem estado no servidor. Rotas administrativas exigem o papel `ADMIN`, verificado no filtro de autenticação. O controle de tentativas de login bloqueia o e-mail por cinco minutos após cinco falhas consecutivas. Uploads de imagem passam por validação de tipo e tamanho, com limite de 5 MB.

Se identificar alguma falha de segurança, abra uma issue descrevendo o problema.

---

## Licença

Projeto acadêmico, distribuído para fins de estudo.
