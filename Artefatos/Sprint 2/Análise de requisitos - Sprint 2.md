# Análise de requisitos — situação ao fim da Sprint 2

**Projeto:** SAUMEC Flow — Sistema de Gestão de Projetos, Compras e Estoque
**Data da análise:** 07/10/2026 (release da Sprint 2)
**Base de comparação:** Documento de Visão v1.0 (24/08/2026) × código da branch `main` (commit `81516a6`)

## 1. Resumo

| | Implementado | Parcial | Não iniciado | Total |
| --- | :---: | :---: | :---: | :---: |
| Requisitos funcionais (RF01–RF44) | 8 | 9 | 27 | 44 |
| Bloco 1 do Documento de Visão (compras e estoque) | 8 | 8 | 4 | 20 |
| Requisitos não funcionais (RNF01–RNF14) | 2 atendidos | 6 parciais | 6 não atendidos ou não verificados | 14 |

- O Bloco 1 (entrega mínima garantida pelo Documento de Visão) está **40% concluído e 40% parcial**. Os Blocos 2 (Kanban, clientes, projetos e OS) e 3 (orçamento comercial, horas, garantia, indicadores) ainda não começaram.
- O ciclo de compras da Sprint 2 **não fecha pela interface**: a tela de cotação é só visual, não existe tela para aprovar a cotação e a tela de Compras quebra ao selecionar um orçamento. Funcionam de ponta a ponta: login, nova solicitação, painel, fornecedores, catálogo, recebimento, consulta de estoque e usuários.
- Foram encontradas **36 falhas** (16 no backend e 20 no frontend), sendo 4 críticas — entre elas o cadastro público que permite a qualquer pessoa criar um usuário Administrador. Todas estão no [Plano de reparos](<../Sprint 3/Plano de reparos.md>).

## 2. Como a análise foi feita

1. Leitura de todo o código do backend (Spring Boot, 9 pacotes) e do frontend (React, 13 telas e componentes).
2. Execução dos testes automatizados: **27 testes, todos passando** (`./mvnw test`). Build e lint do frontend sem erros (`npm run build`, `npm run lint`).
3. Execução local do sistema (API em `:8080`, frontend em `:5173`, dados do `data.sql`) e uso das telas com os quatro perfis.
4. Reprodução das falhas pela API e pelo navegador (passos e resultados no plano de reparos).
5. Comparação com o Documento de Visão, o Planejamento da Sprint 2, a Especificação de Interfaces da Sprint 2, os diagramas e as atas.

Legenda: **Implementado** = funciona pela interface de ponta a ponta · **Parcial** = existe parte do comportamento (só API, só tela ou com falha que impede o uso) · **Não iniciado** = não há código.

## 3. Requisitos funcionais

| RF | Requisito (resumo) | Bloco | Prior. | Situação | Evidência no código / observação |
| --- | --- | :---: | :---: | --- | --- |
| 01 | Administrador cadastra, edita e inativa usuários | 1 | Alta | **Implementado** | Tela Usuários + `/api/usuarios`. Ressalva: o cadastro é público na API e aceita qualquer grupo (B01). |
| 02 | Administrador define perfis e permissões por área | 1 | Alta | **Parcial** | Há 4 grupos e o usuário recebe um grupo. A API permite criar grupo (`POST /api/grupos`), mas não há tela. As permissões estão fixas no código (`VerificadorDeAcesso`, `permissoes.js`, `Sidebar`). A matriz de acesso (esboço T9) não foi feita. |
| 03 | Usuário entra com login e senha | 1 | Alta | **Implementado** | Login com token e senha em BCrypt. Ressalva: o token nunca expira nem muda (B09). |
| 04 | Usuário redefine a própria senha | 1 | Baixa | **Parcial** | Só na API (`PUT /api/usuarios/{id}/senha`), sem tela; aceita senha vazia (B08). |
| 05 | Comercial mantém clientes | 2 | Alta | Não iniciado | — |
| 06 | Comercial cadastra e acompanha leads | 3 | Média | Não iniciado | — |
| 07 | Comprador mantém fornecedores | 1 | Média | **Implementado** | Tela Fornecedores + `/api/fornecedores`. Ainda não alimenta cotação nem compra (fornecedor é texto). |
| 08 | Usuário mantém o catálogo de materiais | 1 | Alta | **Implementado** | Tela Catálogo + `/api/materiais`. Ressalvas: todos os perfis podem alterar (F11); excluir material com movimentação dá erro 500 (B07). |
| 09 | Painel Kanban com as seis etapas | 2 | Alta | Não iniciado | — |
| 10 | Mover o card para a etapa seguinte | 2 | Alta | Não iniciado | — |
| 11 | Impedir avanço sem campos obrigatórios da etapa | 2 | Alta | Não iniciado | — |
| 12 | Registrar data, hora e responsável por mudança de etapa | 2 | Alta | Não iniciado | — |
| 13 | Filtrar e pesquisar projetos | 2 | Média | Não iniciado | — |
| 14 | Anexar arquivos ao projeto | 2 | Média | Não iniciado | O anexo da solicitação grava só o nome do arquivo (F17). |
| 15 | Comercial registra o orçamento (levantamento, materiais, prazo, preço) | 3 | Alta | Não iniciado | A tela “Orçamentos” atual é a cotação de compra (RF25), não o orçamento comercial. |
| 16 | Desfecho do orçamento | 3 | Média | Não iniciado | — |
| 17 | Contrato de venda e data final de entrega | 3 | Alta | Não iniciado | — |
| 18 | Projetista cadastra projeto e OS | 2 | Alta | Não iniciado | “Projeto / setor” é uma lista fixa de textos no frontend. |
| 19 | Lista de materiais por projeto ou OS | 2 | Alta | Não iniciado | — |
| 20 | Prazos internos por setor | 2 | Média | Não iniciado | — |
| 21 | Funcionário solicita compra (material, quantidade, projeto/OS, prazo) | 1 | Alta | **Implementado** | Tela Nova solicitação + `POST /api/solicitacoes`. Ressalva: material digitado livremente, sem vínculo com o catálogo (F12/B05). |
| 22 | Validar campos obrigatórios da solicitação | 1 | Alta | **Implementado** | Validação no formulário e em `SolicitacaoService.criar`. |
| 23 | Notificar Compras sobre novas solicitações | 1 | Média | Não iniciado | — |
| 24 | Comprador visualiza e prioriza a fila | 1 | Alta | **Parcial** | Painel com pesquisa, filtros e paginação. Não há priorização pelo comprador (a ordem é fixa pelo número; a prioridade é a informada pelo solicitante). |
| 25 | Comprador registra cotações por item | 1 | Alta | **Parcial** | A API grava **uma** cotação por solicitação (a nova sobrescreve a anterior). A tela é só visual, com dados fixos (F03). Sem comparação de cotações. |
| 26 | Comprador registra a compra (fornecedor, valor, prazo) | 1 | Alta | **Parcial** | API completa (número do pedido, valor total, divergência de valor). A tela quebra ao selecionar o orçamento (F01) e o botão do painel não navega (F02). |
| 27 | Comprador atualiza o status do item | 1 | Alta | **Parcial** | Status mudam automaticamente: Pendente → Cotado → Aprovado → Compra realizada → Entregue. Não há tela para aprovar (B04); nomes diferentes dos do RF; a API aceita qualquer texto como status (B03). |
| 28 | Solicitante consulta o status das suas solicitações | 1 | Alta | **Implementado** | O painel mostra ao Funcionário só as próprias solicitações; botão “Ver” com os detalhes. Sem histórico. |
| 29 | Consultar saldo de estoque e sobras | 1 | Alta | **Parcial** | Saldo implementado (busca, ordenação e paginação no servidor; teste com 5.000 materiais). Sobras não. |
| 30 | Alertar o comprador quando há saldo ou sobra | 1 | Média | Não iniciado | — |
| 31 | Registrar recebimento e conferir quantidades | 1 | Alta | **Implementado** | Tela Recebimento + `/api/recebimentos`. Ressalva: a entrada no estoque depende de o nome do material ser igual ao do catálogo (B05). |
| 32 | Registrar divergências de recebimento | 1 | Média | **Parcial** | Só exige observação quando a quantidade difere. Sem tipo de divergência e sem recebimento parcial. |
| 33 | Baixa de material consumido por projeto/OS | 1 | Alta | Não iniciado | O modelo `MovimentacaoEstoque` já prevê o tipo “Baixa”, mas não há tela nem API. |
| 34 | Registrar sobras e devolver ao saldo | 1 | Média | Não iniciado | — |
| 35 | Apontar horas por projeto/OS | 3 | Média | Não iniciado | — |
| 36 | Consolidar consumo de materiais e horas | 3 | Alta | Não iniciado | — |
| 37 | Registrar entrega ao cliente | 3 | Média | Não iniciado | — |
| 38 | Abrir chamado de garantia | 3 | Média | Não iniciado | — |
| 39 | Tratar e encerrar chamado de garantia | 3 | Média | Não iniciado | — |
| 40 | Gestor acompanha andamento e prazos dos projetos | 3 | Alta | Não iniciado | — |
| 41 | Comparativo valor vendido × custo × horas | 3 | Média | Não iniciado | — |
| 42 | Indicadores de compras | 3 | Média | Não iniciado | — |
| 43 | Histórico de alterações em materiais, solicitações e compras | Transversal | Alta | Não iniciado | Nenhuma tabela registra quem alterou e quando. |
| 44 | Exportar listas e relatórios em CSV ou PDF | 3 | Baixa | **Parcial** | Só a lista de usuários exporta CSV. |

**Bloco 1 por situação**

- Implementados (8): RF01, RF03, RF07, RF08, RF21, RF22, RF28, RF31.
- Parciais (8): RF02, RF04, RF24, RF25, RF26, RF27, RF29, RF32.
- Não iniciados (4): RF23, RF30, RF33, RF34.

## 4. Requisitos não funcionais

| RNF | Requisito (resumo) | Situação | Observação |
| --- | --- | --- | --- |
| 01 | Web nas duas últimas versões de Chrome, Edge e Firefox | Atendido | React + Vite. Testado em Edge/Chrome; Firefox não foi testado. |
| 02 | Autenticação e controle de acesso por perfil em todas as telas e operações | Parcial | Toda a API exige token, mas o cadastro de usuário é público (B01) e cotação, mudança de status, catálogo e consulta de solicitação por ID não verificam o perfil (B02). |
| 03 | Senhas com hash (BCrypt) | Atendido | `SecurityConfig` + `UsuarioService`. |
| 04 | Auditoria com usuário, data/hora e valores anterior e posterior | Não atendido | — |
| 05 | Consultas em até 3 s com 5.000 registros | Parcial | Estoque atendido e testado. Solicitações são carregadas inteiras e filtradas na memória (B12). |
| 06 | 20 usuários simultâneos | Não verificado | Sem teste de carga. |
| 07 | Integridade transacional nas movimentações de estoque | Parcial | Compra e recebimento são transacionais, mas o recebimento é concluído sem entrada no estoque quando o material não está no catálogo (B05). |
| 08 | Responsivo a partir de 1024 px | Não verificado | Layout com menu lateral fixo; não testado em tablet. |
| 09 | Disponibilidade de 99% em horário comercial | Não avaliado | Ambiente de hospedagem ainda não definido. |
| 10 | Backup diário com retenção de 30 dias | Não atendido | O banco é H2 **em memória**: os dados se perdem a cada reinício (B10). |
| 11 | LGPD | Não atendido | Sem tratamento específico de dados pessoais. |
| 12 | Solicitação concluída em até 2 minutos | Parcial | Formulário enxuto (8 campos obrigatórios); não medido com usuários. |
| 13 | Português do Brasil, dd/mm/aaaa e R$ | Parcial | Textos em português, mas valores aparecem como “R$ 10.00”, a previsão no recebimento aparece como aaaa-mm-dd e a página está marcada como inglês (F13). |
| 14 | Logs de erro sem expor dados sensíveis | Parcial | Erros de validação (400) e não encontrado (404) têm mensagem simples; os demais caem no erro genérico do Spring (B13). |

## 5. Planejamento da Sprint 2 × entrega

| Tarefa | Requisitos | Situação | Observação |
| --- | --- | --- | --- |
| T1 Painel de solicitações | RF24, RF27 | Parcial | Novos status exibidos. O botão “Registrar Compra” aparece, mas não navega (F02); filtro sem “Aprovado” (F06). |
| T2 Registro de compra | RF26, RF27 | Parcial | Backend completo. A tela quebra ao selecionar o orçamento (F01). Status gravado é “Compra realizada” (o planejamento previa “comprado / pendente de entrega”). |
| T3 Fornecedores | RF07 | Concluída | — |
| T4 Catálogo de materiais | RF08 | Concluída | Acesso mais amplo que o planejado (F11); exclusão com movimentação dá erro (B07). |
| T5 Recebimento de materiais | RF31 | Concluída com falha | Entrada no estoque depende do nome do material (B05). |
| T6 Consulta de estoque | RF29 | Concluída (saldo) | Com testes automatizados, inclusive carga de 5.000 materiais. Sobras ficam para a Sprint 3. |
| T7 Minhas solicitações | RF28, RF27 | Concluída | Feita dentro do painel (o Funcionário vê só as próprias), sem tela separada. |
| T8 Perfis e permissões (Usuários) | RF02 | Parcial | Usuários com grupo, ativação e exportação CSV. Grupos fixos na edição (F10); sem tela de grupos. |
| T9 Controle de acesso, login e menu | RF02, RNF02 | Parcial | Login com token, menu por perfil e bloqueio na API para compras, fornecedores, recebimento, estoque e usuários. Regras fixas no código; brechas B01/B02; matriz de configuração não implementada. |

**Fluxo ponta a ponta testado na release**

| Etapa | Tela | Resultado |
| --- | --- | --- |
| Funcionário cria solicitação | Nova solicitação | Funciona (status Pendente). |
| Comprador cota | Orçamentos | Não grava — tela com dados fixos. Pela API funciona (status Cotado). |
| Cotação é aprovada | — | Não existe tela. Só o item de exemplo #024 já vem “Aprovado”. |
| Comprador registra a compra | Compras | A aplicação fecha ao selecionar o orçamento. Pela API funciona (status Compra realizada). |
| Almoxarifado recebe | Recebimento | Funciona (status Entregue). O saldo só aumenta se o material tiver o mesmo nome no catálogo. |
| Consulta de saldo | Estoque | Funciona. |

## 6. Situação da documentação da Sprint 2

| Artefato | Situação encontrada | Ação tomada |
| --- | --- | --- |
| Documento de Interface de Usuário (v2.0, 30/09) | Inadequado: sem login, nova solicitação, cotação e T9; T8 descrita como matriz de permissões (a T8 implementada é a tela de Usuários); campos diferentes do implementado em T2, T3 e T5. | **Substituído** pela v2.1, montada a partir das telas reais (`Sprint 2/Interface de usuário`). |
| Diagrama de casos de uso (Sprint 2) | Inadequado como “casos de uso implementados”: incluía casos que não existem (Adicionar observação, Registrar recebimento parcial, Configurar permissões de acesso) e omitia Manter usuários e Exportar CSV. | **Substituído** pelo diagrama de casos de uso implementados (`Sprint 2/Casos de uso`). |
| Diagrama de classes (30/09) | É um modelo de domínio proposto e difere do código (Perfil/Permissão em vez de Grupo; Cotação e Recebimento como entidades; enum de status; saldo no Material). | Mantido como “modelo proposto” e criados os **diagramas de classes implementadas** (domínio e camadas). |
| Especificação de casos de uso (UC01–UC10) | As referências aos RF não batem com o Documento de Visão (ex.: UC01 cita RF01 e RF07; UC09 cita RF20). | Mantida na pasta da Sprint 1. Corrigir na entrega de casos de uso descritivos (Sprint 4). |
| Atas | Três atas (24/08, 11/09 e 30/09). O arquivo `ATA-2026-09-24.pdf` era, na verdade, a ata de 11/09. | Renomeadas pela data real. |
| Planejamento da Sprint 3 e retrospectiva da Sprint 2 | Não estavam no repositório. | Criada a lista de [Requisitos da Sprint 3](<../Sprint 3/Requisitos da Sprint 3.md>). A retrospectiva fica com a equipe. |

## 7. Outras divergências entre documentação e código

- **Nomes de status:** o RF27 usa “pendente de cotação, orçado, comprado, pendente de entrega, entregue”; o sistema grava “Pendente, Cotado, Aprovado, Compra realizada, Entregue”, e os filtros ainda listam “Em análise, Aguardando aprovação, Recebido, Finalizado”, que nenhuma tela grava. Recomenda-se fixar uma única lista na Sprint 3.
- **Projeto / OS:** o RF21 pede projeto ou OS; o sistema usa uma lista fixa de setores. O vínculo real depende do Bloco 2 (RF18).
- **Fornecedor na compra:** o planejamento previa escolher o fornecedor da lista (T3) no registro de compra; o sistema usa o nome digitado na cotação.
- **Identidade visual:** Login, Fornecedores e Catálogo já usam o novo visual (faixa azul); as demais telas continuam no estilo cinza do protótipo (F19).
