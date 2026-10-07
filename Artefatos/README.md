# Artefatos do projeto

Os artefatos estão organizados **por entrega**, seguindo o cronograma da disciplina: a documentação inicial e uma
pasta por sprint. Dentro de cada sprint, os arquivos seguem sempre os mesmos nomes de pasta (Interface de usuário,
Casos de uso, Diagrama de classes), para facilitar comparar uma sprint com a outra.

```
Artefatos/
├── 0. Documentação inicial/
├── Sprint 1/
│   ├── Casos de uso/
│   └── Interface de usuário/
│       └── Esboços/<tela>/
├── Sprint 2/
│   ├── Casos de uso/
│   ├── Diagrama de classes/
│   └── Interface de usuário/
│       ├── Esboços/<tela>/
│       └── Telas do sistema/
└── Sprint 3/
```

## 0. Documentação inicial (entrega de 09/09/2026)

* **Documento de Visão.pdf**: problema, escopo, priorização em blocos, requisitos funcionais (RF01–RF44) e não funcionais (RNF01–RNF14).
* **Ata de reunião 2026-08-24.pdf**: levantamento inicial do processo de compras com a cliente.
* **Termo de ciência, anuência e compromisso.pdf**, **Termo de sigilo e confidencialidade.pdf** e **Procuração NIT-PUC Minas.pdf**: documentos formais do projeto.

## Sprint 1 (09/09 a 23/09/2026)

* **Planejamento da Sprint 1.pdf**: escopo, tarefas e responsáveis.
* **Ata de reunião 2026-09-11.pdf**: validação dos wireframes e casos de uso com a cliente.
* **Interface de usuário/Documento de Interface de Usuário - Sprint 1.pdf**: especificação das telas da Sprint 1 (versão 1.0).
* **Interface de usuário/Esboços/**: wireframe e mockup de cada tela da Sprint 1.
* **Casos de uso/Diagrama de casos de uso - Sprint 1.png**: casos de uso da primeira sprint.
* **Casos de uso/Especificação de casos de uso (UC01 a UC10).pdf**: casos de uso descritivos. As referências a RF precisam ser revistas (ver a análise da Sprint 2).

## Sprint 2 (23/09 a 07/10/2026)

* **Planejamento da Sprint 2.pdf**: tarefas T1 a T9, responsáveis e cronograma.
* **Ata de reunião 2026-09-30.pdf**: validação do planejamento, wireframes e diagramas com a cliente.
* **Interface de usuário/Documento de Interface de Usuário - Sprint 2.pdf**: versão 2.1 (revisada em 07/10/2026), montada a partir das telas reais da release, com campos, comandos, acesso por perfil e situação de cada tela. Substitui a versão 2.0 de 30/09.
* **Interface de usuário/Telas do sistema/**: capturas das telas do sistema em execução usadas no documento. A captura *07b* foi feita contornando a falha F01 do plano de reparos, apenas para mostrar o formulário de compra.
* **Interface de usuário/Esboços/**: wireframes e mockups planejados para as telas T1 a T9.
* **Casos de uso/Diagrama de casos de uso implementados - Sprint 2.png**: somente os casos de uso existentes na release; os parciais aparecem destacados. Substitui o diagrama de 30/09.
* **Diagrama de classes/Diagrama de classes implementadas - modelo de domínio.png**: entidades, atributos e relacionamentos do backend como estão no código.
* **Diagrama de classes/Diagrama de classes implementadas - camadas do backend.png**: controladores, serviços e repositórios de cada pacote, com métodos e rotas da API.
* **Diagrama de classes/Modelo de domínio proposto (validado em 30-09-2026).jpeg**: modelo conceitual apresentado à cliente antes da implementação.
* **Análise de requisitos - Sprint 2.md**: situação de cada requisito do Documento de Visão no código, comparação com o planejamento da sprint e revisão da documentação.

## Sprint 3 (07/10 a 28/10/2026)

* **Requisitos da Sprint 3.md**: meta, correções obrigatórias, requisitos (T10 a T20), entregas de documentação de 21/10 e previsão das sprints 4 e 5.
* **Plano de reparos.md**: as 36 falhas de backend e frontend encontradas na release da Sprint 2, com local no código, como reproduzir, correção proposta e ordem de execução.

## Versões substituídas

Os arquivos substituídos na reorganização continuam no histórico do Git:

* `Esboços/Sprint 2/Especificação de Interfaces - SAUMEC - Sprint 2.pdf` (Documento de Interface v2.0);
* `Diagramas de casos de uso/sprint 2.png` (diagrama de casos de uso de 30/09).
