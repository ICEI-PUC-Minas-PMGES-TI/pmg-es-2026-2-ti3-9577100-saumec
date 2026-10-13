# Backend do SAUMEC

API em Java com Spring Boot. Guarda solicitações, cotações, compras, recebimentos,
estoque, catálogo, fornecedores e usuários, e responde ao React (`Codigo/frontend`).

## Como rodar

Você precisa do **Java 17**. Não precisa instalar Maven nem banco de dados.

Dentro da pasta `Codigo/backend`:

```bash
./mvnw spring-boot:run
```

No Prompt de Comando do Windows: `mvnw spring-boot:run`. Quando aparecer
`Started SaumecApplication`, a API está em <http://localhost:8080>.

Para rodar os testes automatizados: `./mvnw test`.

### Perfis

| Perfil | Como ativar | Banco | Dados iniciais |
| --- | --- | --- | --- |
| desenvolvimento (padrão) | `./mvnw spring-boot:run` | H2 em memória, apagado a cada reinício | `data.sql` (usuários e exemplos abaixo) |
| produção | `./mvnw spring-boot:run -Dspring-boot.run.profiles=prod` ou `java -jar backend.jar --spring.profiles.active=prod` | H2 em arquivo (`./dados`) ou o banco de `SAUMEC_DB_URL` | só os 4 grupos e o primeiro Administrador |

No perfil de produção, defina antes de subir pela primeira vez:

- `SAUMEC_ADMIN_SENHA` (obrigatória, mínimo 6 caracteres) e `SAUMEC_ADMIN_EMAIL`
  (padrão `admin@saumec.com.br`) — o primeiro Administrador é criado só quando o banco está vazio;
- opcionalmente `SAUMEC_DB_URL`, `SAUMEC_DB_USUARIO`, `SAUMEC_DB_SENHA` e `SAUMEC_BACKUP_PASTA`.

Com H2, um backup é gerado todo dia às 2h em `./backups` (arquivos com mais de 30 dias são
apagados). Para restaurar, pare a API e rode
`java -cp h2.jar org.h2.tools.Restore -file backups/saumec-AAAAMMDD-HHMM.zip -dir dados`.
As pastas `dados/` e `backups/` não vão para o Git.

### Usuários de teste (perfil de desenvolvimento)

Senha de todos: `123123`.

| E-mail | Grupo |
| --- | --- |
| admin@empresa.com | Administrador |
| joao@empresa.com | Funcionário |
| maria@empresa.com | Comprador |
| carlos@empresa.com | Almoxarifado |

### Vendo o banco de dados (desenvolvimento)

Abra <http://localhost:8080/h2-console>, use `jdbc:h2:mem:saumec`, usuário `sa`, senha em branco.

## Autenticação e permissões

- `POST /api/usuarios/login` devolve `{ usuario, token }`. O token vale **8 horas** e muda a cada login.
- Toda outra chamada precisa do cabeçalho `Authorization: Bearer <token>`.
- `POST /api/usuarios/logout` invalida o token.
- O `VerificadorDeAcesso` (pacote `comum`) aplica as regras por grupo:

| Área | Quem pode |
| --- | --- |
| Usuários (exceto trocar a própria senha e sair) e criar grupos | Administrador |
| Compras, fornecedores, cotações e mudança manual de status | Comprador |
| Orçamentos comerciais | Comercial |
| Recebimentos | Almoxarifado |
| Estoque; alterar o catálogo | Comprador e Almoxarifado |
| Consultar catálogo e solicitações; criar solicitação | Todos (Funcionário e Almoxarifado veem só as próprias solicitações) |

O Administrador pode tudo.

## O que a API oferece

| Rota | O que faz |
| --- | --- |
| `GET /api/solicitacoes` | Lista (filtros opcionais: `pesquisa`, `status`, `prioridade`, `setorProjeto`, `dataInicial`, `dataFinal`) |
| `GET /api/solicitacoes/{id}` | Abre uma solicitação |
| `POST /api/solicitacoes` | Cria (o material vem do catálogo: `materialCatalogo: { id }`) |
| `PUT /api/solicitacoes/{id}/status` | Mudança manual de status (só transições permitidas) |
| `GET/POST /api/solicitacoes/{id}/cotacoes` | Lista e registra cotações de fornecedores |
| `POST /api/solicitacoes/{id}/cotacoes/{idCotacao}/aprovar` | Aprova uma cotação (status Aprovado) |
| `GET /api/compras/orcamentos-aprovados` · `POST /api/compras` | Orçamentos aguardando compra · registra a compra |
| `GET /api/orcamentos` · `POST /api/orcamentos` | Lista e registra orçamentos comerciais; cada novo registro entra na etapa “Orçamento” |
| `GET /api/recebimentos/pendentes` · `POST /api/recebimentos/{id}/confirmar` | Compras a receber · confirma e dá entrada no estoque |
| `GET /api/estoque` | Saldo por material, paginado (`busca`, `ordenarPor`, `direcao`, `pagina`, `tamanho`) |
| `/api/materiais`, `/api/fornecedores` | CRUD do catálogo e dos fornecedores |
| `/api/usuarios`, `/api/grupos` | Usuários, login, logout, troca de senha e grupos |

O cadastro comercial recebe `clienteId`, `clienteNome`, `clienteDocumento`, `clienteContato`,
`levantamentoTecnico`, `prazoEstimadoDias`, `precoEstimado` e uma lista `materiaisPrevistos`
com `materialCatalogoId` e `quantidade`. O ID e os dados de exibição do cliente são guardados
como referência e fotografia do cadastro, para integração com `GET /api/clientes` (T1); enquanto
essa rota não estiver disponível, a interface oferece clientes demonstrativos.

### Fluxo de status da solicitação

`Pendente` → (cotação) `Cotado` → (aprovação) `Aprovado` → (compra) `Compra realizada` →
(recebimento) `Entregue`. As regras estão em `solicitacao/StatusSolicitacao.java`; uma ação fora
de ordem (ex.: cotar um item já comprado) é recusada com 409.

### Respostas de erro

Sempre no formato `{ "erro": "mensagem" }`: 400 dado inválido, 401 sem login, 403 sem
permissão, 404 não encontrado, 409 ação que conflita com a situação atual, 500 erro
inesperado (o detalhe fica só no log).

## Como o código está organizado

```
src/main/java/br/com/saumec/
├── SaumecApplication.java
├── comum/            verificador de acesso, tratador de erros, CORS, BCrypt,
│                     carga inicial e backup (perfil prod)
├── usuario/  grupo/  usuários, login e grupos
├── solicitacao/      solicitações e regras de status
├── cotacao/          cotações dos fornecedores e aprovação
├── compra/           registro de compra
├── orcamento/        orçamento comercial e materiais previstos
├── recebimento/      conferência do recebimento
├── estoque/          movimentações e consulta de saldo
├── materialcatalogo/ catálogo de materiais
└── fornecedor/       fornecedores
```

Em cada pasta os papéis se repetem: a **entidade** (campos que viram tabela), o
**Controller** (rotas da API), o **Service** (regras de negócio) e o **Repository**
(acesso ao banco). Mudou um campo → entidade; mudou uma regra → Service; rota nova →
Controller. Os diagramas de classes estão em `Artefatos/Sprint 2/Diagrama de classes`.

## Versões usadas

Java 17 · Spring Boot 3.5.0 · H2 · Maven pelo wrapper (`mvnw`).
