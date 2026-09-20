# Backend do SAUMEC

API em Java com Spring Boot. É ela que guarda as solicitações de material e
responde ao React (a pasta `Codigo/frontend`).

> **Este arquivo é a explicação do código.** O projeto foi montado para que
> ninguém precise adivinhar nada: cada arquivo está descrito aqui embaixo,
> com o que ele faz e quando você precisa mexer nele.

## Como rodar

Você precisa do **Java 17** instalado. Não precisa instalar Maven nem banco de dados.

**Pelo terminal**, dentro da pasta `Codigo/backend`:

```bash
./mvnw spring-boot:run
```

No Prompt de Comando do Windows, o comando é `mvnw spring-boot:run`.

Na primeira vez ele baixa tudo que precisa e demora alguns minutos. Quando
aparecer `Started SaumecApplication` no console, a API está no ar.

**Pela IDE** (IntelliJ ou VS Code): abra a pasta `Codigo/backend`, espere a IDE
baixar as dependências, abra `SaumecApplication.java` e clique em **Run**.

Para conferir se funcionou, abra no navegador
<http://localhost:8080/api/solicitacoes> — deve aparecer a lista de solicitações.

Para parar, aperte `Ctrl + C` no terminal.

### Vendo o banco de dados

Abra <http://localhost:8080/h2-console>, escreva `jdbc:h2:mem:saumec` no campo
*JDBC URL* e clique em **Connect**. Usuário `sa`, senha em branco.

> Os dados ficam na memória do programa: toda vez que o backend é desligado, a
> lista volta a ser exatamente o conteúdo de `src/main/resources/data.sql`.
> Isso é de propósito — assim ninguém precisa instalar MySQL nem configurar senha
> para trabalhar no projeto.

## O que a API oferece hoje

| O que faz | Como chamar |
| --- | --- |
| Lista as solicitações do painel | `GET /api/solicitacoes` |
| Lista filtrando | `GET /api/solicitacoes?status=Pendente&prioridade=Alta` |
| Abre uma solicitação | `GET /api/solicitacoes/23` |
| Cria uma solicitação | `POST /api/solicitacoes` |
| Salva a cotação | `POST /api/solicitacoes/23/cotacoes` |
| Muda o status | `PUT /api/solicitacoes/23/status` |

Filtros aceitos na listagem, todos opcionais: `pesquisa` (procura no número, no
material e no solicitante), `status`, `prioridade`, `setorProjeto`, `dataInicial`
e `dataFinal`.

### Criar uma solicitação (o que a tela "Nova solicitação" envia)

```json
POST /api/solicitacoes
{
  "material": "Cabo elétrico",
  "categoria": "Elétrica",
  "setorProjeto": "Reforma Galpão A",
  "quantidade": 100,
  "unidade": "metros",
  "prioridade": "Alta",
  "dataNecessidade": "2026-10-20",
  "justificativa": "Necessário para a instalação elétrica do galpão.",
  "observacao": "",
  "solicitante": "João Silva"
}
```

O backend completa sozinho três coisas: o **número** da solicitação, o **status**
inicial (`Pendente`) e a **data da solicitação** (hoje). Quem chama a API não
escolhe esses valores.

### Salvar uma cotação (o que o modal do painel envia)

```json
POST /api/solicitacoes/23/cotacoes
{
  "fornecedor": "Eletro Sul",
  "valor": 1250.50,
  "prazoEntrega": 7,
  "observacao": ""
}
```

Ao salvar a cotação, o status da solicitação vira `Cotado` automaticamente.

### Quando algo dá errado

A resposta vem sempre no mesmo formato simples:

```json
{ "erro": "O campo material e obrigatorio." }
```

## Como o código está organizado

```
src/main/java/br/com/saumec/
├── SaumecApplication.java     <- liga o programa (não precisa mexer)
├── comum/                     <- coisas que valem para o sistema inteiro
│   ├── ConfiguracaoCors.java  <- libera o React a chamar a API
│   └── TratadorDeErros.java   <- transforma erro em mensagem simples
└── solicitacao/               <- tudo sobre solicitações fica junto
    ├── Solicitacao.java
    ├── Cotacao.java
    ├── SolicitacaoRepository.java
    ├── SolicitacaoService.java
    └── SolicitacaoController.java
```

**Cada assunto tem sua pasta.** Orçamentos, estoque e usuários vão virar
`orcamento/`, `estoque/` e `usuario/`, do lado de `solicitacao/`.

Dentro da pasta são sempre os mesmos quatro papéis. Pense num restaurante:

| Arquivo | Papel | No restaurante |
| --- | --- | --- |
| `Solicitacao.java` | descreve os campos que existem | a ficha do prato |
| `SolicitacaoController.java` | recebe o pedido do React e devolve a resposta | o garçom |
| `SolicitacaoService.java` | aplica as regras | o cozinheiro |
| `SolicitacaoRepository.java` | guarda e busca no banco | a despensa |

Regra prática para saber onde mexer:

- mudou um **campo** (quer guardar mais uma informação) → `Solicitacao.java`
- mudou uma **regra** ("só pode cotar se estiver pendente") → `Service`
- criou uma **rota nova** da API → `Controller`
- quase nunca → `Repository`

### Arquivo por arquivo

**`SaumecApplication.java`** — o ponto de partida. Quando você manda rodar, é ele
que liga o servidor, o banco e as rotas. Não precisa mexer.

**`Solicitacao.java`** — a lista de campos de uma solicitação. Cada campo vira
uma coluna no banco e também um campo do JSON que o React recebe; os nomes são os
mesmos usados nas telas. A anotação `@Entity` é o que diz ao Spring "isto vira
tabela". `@Id` marca o número da solicitação e `@GeneratedValue` faz o banco
preencher esse número sozinho.
Para guardar uma informação nova, crie o campo e o par de `get`/`set` embaixo.

**`Cotacao.java`** — os campos da cotação (fornecedor, valor, prazo, observação).
Ela não tem tabela própria: a anotação `@Embeddable` faz esses campos ficarem
guardados junto da solicitação, numa tabela só. Como a solicitação já tem um
campo chamado `observacao`, o da cotação precisa de um apelido no banco — é isso
que o `@Column(name = "cotacao_observacao")` faz. Sem ele o programa nem liga.

**`SolicitacaoRepository.java`** — conversa com o banco. Está vazio de propósito:
só por herdar de `JpaRepository` já ganhamos os comandos prontos que o Service
usa — `findAll()` (buscar todas), `findById()` (buscar uma) e `save()` (gravar).

**`SolicitacaoService.java`** — onde ficam as regras. Se a frase começa com
"quando acontece X, o sistema deve Y", ela mora aqui. É esse arquivo que exige os
campos obrigatórios, define o status inicial, aplica os filtros do painel e troca
o status para `Cotado` quando alguém cota.

**`SolicitacaoController.java`** — os endereços que o React pode chamar. Todos
começam com `/api/solicitacoes` por causa do `@RequestMapping` no topo da classe.
Este arquivo não decide nada: recebe o pedido, chama o Service e devolve a
resposta.

**`comum/ConfiguracaoCors.java`** — por segurança, o navegador bloqueia um site de
chamar um endereço diferente do seu. Como o React roda na porta 5173 e a API na
8080, este arquivo avisa que essa chamada é permitida. Se um dia o front rodar em
outro endereço, acrescente na lista daqui.

**`comum/TratadorDeErros.java`** — sem ele, qualquer erro viraria uma página
gigante de erro do Java. Com ele, o front recebe `{ "erro": "..." }`. Vale para a
API inteira, não só para solicitações.

**`src/main/resources/application.properties`** — as configurações: a porta 8080,
o banco H2 na memória, a liberação do `/h2-console` e o formato de data
(`"2026-09-12"`) que o React espera.

**`src/main/resources/data.sql`** — os dados de exemplo, os mesmos que o React
mostrava antes de existir backend. Roda sozinho toda vez que o backend liga. Para
começar com a lista vazia, apague as linhas de `INSERT`.

## Como criar uma parte nova (ex.: Orçamentos)

1. Crie a pasta `orcamento` ao lado de `solicitacao`.
2. Copie para ela os quatro arquivos de `solicitacao`.
3. Troque `Solicitacao` por `Orcamento` dentro dos arquivos e nos nomes deles.
4. No `OrcamentoController`, troque o endereço para `/api/orcamentos`.
5. Ajuste os campos em `Orcamento.java` e as regras em `OrcamentoService.java`.

Não precisa "registrar" a pasta nova em lugar nenhum: o Spring encontra sozinho.

## Ligando o React nesta API

O frontend já tem os endereços prontos em
`Codigo/frontend/src/services/solicitacoesApi.js`, apontando para
`http://localhost:8080/api`.

Para ver os dois juntos, deixe **os dois rodando ao mesmo tempo**: o backend com
`./mvnw spring-boot:run` e o frontend com `npm run dev` dentro de
`Codigo/frontend`.

### Se o backend não abrir, o front continua funcionando

As telas buscam os dados na API quando ela responde. Se a API estiver desligada
ou demorar mais de 3 segundos, o React usa automaticamente a lista de exemplo que
está dentro dele (`src/data/dadosPainelSolicitacoes.js`) e mostra um aviso
amarelo no topo: *"Backend desligado: as telas estão usando dados de exemplo."*

Nesse modo tudo continua clicável — dá para criar solicitação e cotar —, mas o
que for feito vale só enquanto a página estiver aberta.

Quem decide isso é o `useEffect` no começo de `Codigo/frontend/src/App.jsx`.

## Versões usadas

- Java 17
- Spring Boot 3.5.0
- Banco H2 (em memória)
- Maven pelo wrapper (`mvnw`), então não é preciso instalar o Maven
