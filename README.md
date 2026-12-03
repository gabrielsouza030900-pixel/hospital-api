# Hospital API

## Requisitos

- Java 17 ou superior
- MySQL em execução

## Configuração local

Crie o banco antes de iniciar a aplicação:

```sql
CREATE DATABASE hne_nova CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Configure as variáveis de ambiente do MySQL. No PowerShell, por exemplo:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "sua-senha"

$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
$env:BOOTSTRAP_TOKEN = [guid]::NewGuid().ToString()
```

Como alternativa, crie `application-local.properties` na raiz do projeto
(arquivo ignorado pelo Git) com a URL, usuário e senha do MySQL. Para apenas
conectar a um banco existente, mantenha `spring.jpa.hibernate.ddl-auto=none`
nesse arquivo. A API também precisa de `app.security.jwt-secret` (Base64 com
pelo menos 32 bytes aleatórios) e `app.security.bootstrap-token` no arquivo ou
no ambiente. Não compartilhe nem adicione esses valores ao Git.

Opcionalmente, `DB_URL` altera o endereço do banco e `DDL_AUTO` controla a
atualização do esquema. O valor padrão de `DDL_AUTO` é `none`, para evitar que
o Hibernate altere o banco automaticamente. Alterações no esquema devem ser
revisadas e aplicadas por migrações explícitas.

`MYSQLAQUI` e um esquema de referencia para o banco novo `hne_nova`, nao uma
migracao para banco existente. A base `hne` permanece separada; nenhum registro
foi copiado para `hne_nova`.

Inicie a API:

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação fica disponível em `http://localhost:8081`.

## Endpoints

| Recurso | Operações |
| --- | --- |
| `/api/pacientes` | `GET`, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/funcionarios` | `GET`, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/medicos` | `GET`, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/atendimentos` | `GET`, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/convenios` | `GET`, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/enderecos` | `GET`, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/agendamentos` | `GET`, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/prontuarios` | `GET`, `POST`, `GET /{id}`, `PUT /{id}` |
| `/api/auditoria` | `GET`, `GET /{id}` (somente leitura) |

Para cadastrar um médico, envie o funcionário existente pelo campo
`funcionario`, contendo seu `idFuncionario`, junto com `crm` e
`especialidadePrincipal`.

`ADMIN` tem acesso global; `MEDICO` só consulta pacientes ligados a atendimentos
atribuídos ao próprio funcionário ou a prontuários do próprio médico. Médicos
também só consultam seus atendimentos e prontuários. `ATENDENTE` recebe apenas
campos demográficos dos pacientes, pode criar/atualizar esses dados e não pode
excluir pacientes. Atendentes só veem e alteram seus próprios agendamentos; os
campos de triagem não são retornados nem podem ser alterados por esse perfil.
Atendentes não acessam atendimentos, prontuários nem a lista de médicos.
Auditoria é restrita a `ADMIN`; endereços são restritos a `ADMIN` e `MEDICO`;
escritas em convênios exigem `ADMIN`. As tabelas sem `AUTO_INCREMENT` exigem que
o cliente envie o ID ao cadastrar. Prontuários não podem ser apagados pela API.
Escritas bem-sucedidas via API registram automaticamente na auditoria o
funcionário, ação, tabela, ID do registro, IP remoto e horário; o conteúdo
clínico não é copiado para o log. O `id_log` é gerado pelo banco. Para um banco
existente, aplique uma vez a migração indicada em `MYSQLAQUI`; o Hibernate
permanece com `ddl-auto=none`.

## Autenticacao e primeiro acesso

Todas as rotas de `/api/**` exigem um JWT, exceto `POST /api/auth/login` e
`POST /api/auth/bootstrap`. A gestao de `/api/funcionarios/**` exige o perfil
`ADMIN`; as rotas de pacientes e medicos exigem um usuario autenticado.

1. Mantenha `JWT_SECRET` e `BOOTSTRAP_TOKEN` no ambiente, nunca no repositorio.
   A chave JWT deve ser Base64 e representar pelo menos 32 bytes aleatorios.
   `JWT_TTL_MINUTES` e opcional e tem duracao padrao de 15 minutos.
2. Crie o primeiro administrador uma unica vez em
   `POST /api/auth/bootstrap`, enviando o `BOOTSTRAP_TOKEN` no cabecalho
   `X-Bootstrap-Token`. O endpoint retorna conflito depois que ja existe um
   usuario com perfil `ADMIN`. Envie um corpo como:

   ```json
   {
     "nomeCompleto": "Administrador",
     "cpf": "12345678901",
     "email": "admin@example.com",
     "telefone": "11999999999",
     "cargo": "Administrador",
     "matricula": "ADMIN-001",
     "senha": "troque-por-uma-senha-forte"
   }
   ```

3. Faca login em `POST /api/auth/login` com `matricula` e `senha`. Envie o
   `accessToken` retornado nas demais requisicoes como
   `Authorization: Bearer <token>`.

Depois de criar o administrador, remova `BOOTSTRAP_TOKEN` do ambiente e reinicie
a aplicacao.

O bootstrap e o cadastro de funcionarios armazenam senhas com BCrypt. Para
cadastrar um funcionario, envie a senha em texto simples no campo `senha`
(somente por HTTPS fora do ambiente local); a API nunca retorna esse campo.
Contas antigas do MySQL podem ter senha em outro formato e precisarao ser
verificadas antes de autenticar. Nao compartilhe senhas ou tokens ao revisar o
banco. O acesso clinico e filtrado por perfil e pelos vinculos de atendimento
ou prontuario descritos acima.

As entradas dos cadastros validam campos obrigatorios, limites e formatos
basicos de CPF/e-mail. Erros de validacao retornam HTTP 400 com os campos
invalidos; conflitos com restricoes do banco, como CPF duplicado, retornam
HTTP 409.

No cadastro de pacientes, `possuiConvenio=true` exige um `idConvenio` existente
e `numeroCarteiraConvenio`; a validade da carteira e opcional. Os campos
`nomeContatoEmergencia`, `parentescoEmergencia` e `telefoneEmergencia` devem ser
informados juntos. `consentimentoLgpd=true` exige `dataConsentimentoLgpd`; sem
consentimento, essa data deve ser omitida. A API tambem aceita esses campos em
atualizacoes.

## Testes

```powershell
.\mvnw.cmd test
```

Os testes usam um banco H2 em memória e não precisam de um servidor MySQL.
