
-- ============================================================
-- 1. GRUPOS PADRÃO
-- ============================================================
INSERT INTO grupo (id, nome, ativo) VALUES
(1, 'Funcionário', TRUE),
(2, 'Comprador', TRUE),
(3, 'Administrador', TRUE),
(4, 'Almoxarifado', TRUE),
(5, 'Comercial', TRUE),
(6, 'Projetista', TRUE),
(7, 'Gestor', TRUE);

-- ============================================================
-- 2. PERMISSÕES DO FUNCIONÁRIO
-- ============================================================
INSERT INTO grupo_paginas_permitidas (grupo_id, pagina) VALUES
(1, 'painel'),
(1, 'solicitacao-material'),
(1, 'catalogo-materiais'),
(1, 'apontamento-horas');

-- ============================================================
-- 3. PERMISSÕES DO COMPRADOR
-- ============================================================
INSERT INTO grupo_paginas_permitidas (grupo_id, pagina) VALUES
(2, 'painel'),
(2, 'catalogo-materiais'),
(2, 'cotacao'),
(2, 'compras'),
(2, 'fornecedores'),
(2, 'estoque');

-- ============================================================
-- 4. PERMISSÕES DO ADMINISTRADOR
-- ============================================================
INSERT INTO grupo_paginas_permitidas (grupo_id, pagina) VALUES
(3, 'acompanhamento-projetos'),
(3, 'consumo-projetos'),
(3, 'comparativo-projetos'),
(3, 'indicadores-compras'),
(3, 'historico'),
(3, 'painel'),
(3, 'solicitacao-material'),
(3, 'catalogo-materiais'),
(3, 'cotacao'),
(3, 'compras'),
(3, 'fornecedores'),
(3, 'estoque'),
(3, 'recebimento-materiais'),
(3, 'sobras'),
(3, 'usuarios'),
(3, 'grupos'),
(3, 'projetos-os'),
(3, 'prazos-internos'),
(3, 'orcamento-comercial'),
(3, 'kanban'),
(3, 'clientes'),
(3, 'apontamento-horas');

-- ============================================================
-- 5. PERMISSÕES DO ALMOXARIFADO
-- ============================================================
INSERT INTO grupo_paginas_permitidas (grupo_id, pagina) VALUES
(4, 'painel'),
(4, 'catalogo-materiais'),
(4, 'estoque'),
(4, 'recebimento-materiais'),
(4, 'sobras');

-- ============================================================
-- 5b. PERMISSÕES DO COMERCIAL
-- ============================================================
INSERT INTO grupo_paginas_permitidas (grupo_id, pagina) VALUES
(5, 'painel'),
(5, 'catalogo-materiais'),
(5, 'clientes'),
(5, 'orcamento-comercial'),
(5, 'kanban');

-- ============================================================
-- 5c. PERMISSÕES DO PROJETISTA
-- ============================================================
INSERT INTO grupo_paginas_permitidas (grupo_id, pagina) VALUES
(6, 'painel'),
(6, 'solicitacao-material'),
(6, 'catalogo-materiais'),
(6, 'projetos-os'),
(6, 'prazos-internos'),
(6, 'kanban'),
(6, 'apontamento-horas');

-- ============================================================
-- 5d. PERMISSÕES DO GESTOR
-- ============================================================
INSERT INTO grupo_paginas_permitidas (grupo_id, pagina) VALUES
(7, 'acompanhamento-projetos'),
(7, 'consumo-projetos'),
(7, 'comparativo-projetos'),
(7, 'indicadores-compras'),
(7, 'historico'),
(7, 'painel'),
(7, 'catalogo-materiais'),
(7, 'projetos-os'),
(7, 'prazos-internos'),
(7, 'kanban'),
(7, 'apontamento-horas');

-- ============================================================
-- 6. USUÁRIOS DE TESTE
-- Senha de teste: 123123
-- ============================================================
INSERT INTO usuario (nome, email, senha, ativo, grupo_id)
VALUES
('Administrador', 'admin@empresa.com',
 '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 3),
('João Silva', 'joao@empresa.com',
 '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 1),
('Maria Souza', 'maria@empresa.com',
 '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 2),
('Carlos Lima', 'carlos@empresa.com',
 '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 4),
 ('Ana Costa', 'ana@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 5),
 ('Pedro Alves', 'pedro@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 6),
 ('Rafael Nunes', 'rafael@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 7);

-- ============================================================
-- 7. SOLICITAÇÕES DE EXEMPLO
-- ============================================================
INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante_id, setor_projeto,
 quantidade, unidade, prioridade, status, data_solicitacao, observacao)
VALUES
(17, 'Lâmpada LED', 'Lâmpada LED 20W', 'Elétrica', 2,
 'Manutenção Predial', 25, 'unidades', 'Média',
 'Finalizado', '2026-09-01', ''),
(18, 'Disjuntor 40A', 'Disjuntor bipolar 40 amperes', 'Elétrica', 3,
 'Subestação', 10, 'unidades', 'Baixa',
 'Recebido', '2026-09-02', ''),
(19, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 4,
 'Reforma Galpão A', 30, 'sacos', 'Média',
 'Compra realizada', '2026-09-05', ''),
(20, 'Luvas de proteção', 'Luvas de proteção para manutenção', 'EPI', 2,
 'Almoxarifado', 50, 'pares', 'Alta',
 'Aguardando aprovação', '2026-09-08', ''),
(21, 'Parafuso sextavado', 'Parafuso sextavado zincado', 'Ferramentas', 4,
 'Linha de Montagem', 500, 'unidades', 'Baixa',
 'Cotado', '2026-09-10', 'Verificar medidas antes da compra.'),
(22, 'Tinta acrílica', 'Tinta acrílica branca para parede', 'Construção', 2,
 'Setor Manutenção', 20, 'latas', 'Média',
 'Em análise', '2026-09-11', 'Utilizar tinta de boa resistência.'),
(23, 'Cabo elétrico', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 2,
 'Reforma Galpão A', 100, 'metros', 'Alta',
 'Pendente', '2026-09-12', 'Material necessário para a reforma.');

INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante_id, setor_projeto,
 quantidade, unidade, prioridade, status, data_solicitacao, observacao,
 cotacao_fornecedor_id, fornecedor, valor, prazo_entrega,
 condicao_pagamento, data_aprovacao)
VALUES
(24, 'Cabo elétrico 10 mm²',
 'Solicitação aprovada para testar o registro de compra.',
 'Elétrica', 2, 'Reforma Galpão A', 1, 'metros', 'Média',
 'Aprovado', '2026-09-20', '', 1, 'Eletro Sul Materiais',
 10.00, 5, 'À vista', '2026-09-26');

-- ============================================================
-- 8. FORNECEDORES
-- ============================================================
INSERT INTO fornecedor
(id, nome, cnpj, telefone, email, categoria, ativo, observacao)
VALUES
(1, 'Eletro Sul Materiais', '12.345.678/0001-90',
 '(31) 3333-1000', 'compras@eletrosul.com', 'Elétrica', TRUE,
 'Fornecedor recorrente de cabos e disjuntores.'),
(2, 'Construminas Atacado', '23.456.789/0001-01',
 '(31) 3333-2000', 'vendas@construminas.com', 'Construção', TRUE,
 'Prazo médio de entrega de 7 dias.'),
(3, 'Protec EPI', '34.567.890/0001-12',
 '(31) 3333-3000', 'atendimento@protecepi.com', 'EPI', FALSE,
 'Manter inativo até nova avaliação comercial.');

-- ============================================================
-- 9. CATÁLOGO DE MATERIAIS
-- ============================================================
INSERT INTO material_catalogo
(id, nome, descricao, unidade_medida, categoria, ativo, observacao)
VALUES
(1, 'Cabo elétrico 10 mm²',
 'Cabo elétrico flexível para instalações industriais.',
 'metros', 'Elétrica', TRUE, 'Usado em reformas e manutenção predial.'),
(2, 'Cimento CP-II',
 'Cimento Portland CP-II para obras e reparos.',
 'sacos', 'Construção', TRUE, 'Saco de 50 kg.'),
(3, 'Luvas nitrílicas',
 'Luvas de proteção nitrílicas para manutenção.',
 'pares', 'EPI', TRUE, 'Priorizar tamanhos M e G.'),
(4, 'Parafuso sextavado zincado',
 'Parafuso sextavado zincado para montagem e fixação.',
 'unidades', 'Ferramentas', TRUE, 'Conferir medida antes da compra.');

-- ============================================================
-- 10. COMPRAS
-- ============================================================
INSERT INTO compra
(id, numero_pedido, data_pedido, confirmacao_fornecedor,
 valor_unitario_final, valor_total, previsao_entrega, observacao,
 justificativa_divergencia, solicitacao_id)
VALUES
(1, 'PC-2026-0001', '2026-09-26',
 'Pedido confirmado por e-mail', 31.00, 930.00, '2026-10-03',
 'Compra criada para teste de recebimento.', NULL, 19);

-- ============================================================
-- 10b. CLIENTES (T1 — RF05)
-- ============================================================
INSERT INTO cliente
(id, nome, cpf_cnpj, contato, telefone, email, cidade, ativo, observacao)
VALUES
(1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55',
 'Joana Prado', '(31) 3444-1000', 'compras@serraazul.example', 'Betim', TRUE,
 'Cliente com projeto em andamento.'),
(2, 'Bebidas Vale Verde S.A.', '67.890.123/0001-44',
 'Marcos Dias', '(31) 3444-2000', 'contato@valeverde.example', 'Contagem', TRUE,
 'Novo relacionamento comercial.'),
(3, 'Laticínios Bom Campo Ltda', '52.998.224/0001-72',
 'Clara Matos', '(31) 3444-3000', 'clara@bomcampo.example', 'Sete Lagoas', TRUE,
 NULL);

-- ============================================================
-- 10c. PROJETOS E OS (T3 — base para o Kanban)
-- ============================================================
INSERT INTO projeto_os
(id, codigo, nome, ativo, tipo, projeto_pai_id,
 cliente_id, cliente_nome, cliente_documento, descricao, data_inicio, prazo_entrega)
VALUES
(1, 'PROJ-001', 'Reforma Galpão A', TRUE, 'PROJETO', NULL,
 1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55',
 'Reforma elétrica e estrutural do Galpão A.', '2026-09-01', '2026-12-01'),
(2, 'OS-002', 'Manutenção da esteira transportadora', TRUE, 'OS', 1,
 1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55',
 'Ordem de serviço de manutenção corretiva.', '2026-09-15', '2026-10-30');

-- ============================================================
-- 11. REINICIALIZAÇÃO DOS IDs
-- ============================================================
ALTER TABLE solicitacao ALTER COLUMN id RESTART WITH 27;
ALTER TABLE grupo ALTER COLUMN id RESTART WITH 8;
ALTER TABLE fornecedor ALTER COLUMN id RESTART WITH 4;
ALTER TABLE material_catalogo ALTER COLUMN id RESTART WITH 5;
ALTER TABLE compra ALTER COLUMN id RESTART WITH 2;
ALTER TABLE cliente ALTER COLUMN id RESTART WITH 4;
ALTER TABLE projeto_os ALTER COLUMN id RESTART WITH 3;

-- ============================================================
-- 12. DADOS DE EXEMPLO DO ESTOQUE (T6)
-- ============================================================
INSERT INTO material_catalogo
(id, nome, descricao, unidade_medida, categoria, ativo, observacao)
VALUES
(5, 'Cabo elétrico 2,5 mm²',
 'Cabo elétrico flexível 2,5 mm² para circuitos de tomadas.',
 'metros', 'Elétrica', TRUE, 'Exemplo T6'),
(6, 'Disjuntor 40A', 'Disjuntor bipolar de 40 amperes.',
 'unidades', 'Elétrica', TRUE, 'Exemplo T6'),
(7, 'Lâmpada LED 20W', 'Lâmpada LED tubular de 20W.',
 'unidades', 'Elétrica', TRUE, 'Exemplo T6'),
(8, 'Tinta acrílica branca',
 'Tinta acrílica branca para parede, lata de 18 L.',
 'latas', 'Construção', TRUE, 'Exemplo T6'),
(9, 'Tubo PVC 25 mm', 'Tubo de PVC soldável de 25 mm.',
 'metros', 'Hidráulica', TRUE, 'Exemplo T6'),
(10, 'Registro de esfera 3/4"',
 'Registro de esfera em PVC de 3/4 de polegada.',
 'unidades', 'Hidráulica', TRUE, 'Exemplo T6'),
(11, 'Detergente industrial', 'Detergente neutro para limpeza industrial.',
 'litros', 'Limpeza', TRUE, 'Exemplo T6'),
(12, 'Óculos de segurança',
 'Óculos de proteção com lente incolor.',
 'unidades', 'EPI', TRUE, 'Exemplo T6'),
(13, 'Chave combinada 13 mm',
 'Chave combinada de 13 mm em aço cromo-vanádio.',
 'unidades', 'Ferramentas', TRUE, 'Exemplo T6');

INSERT INTO movimentacao_estoque
(id, material_id, tipo, quantidade, data_movimentacao, observacao)
VALUES
(1, 2, 'Entrada', 20, '2026-09-20', 'Exemplo T6'),
(2, 2, 'Baixa', 8, '2026-09-25', 'Exemplo T6'),
(3, 3, 'Entrada', 30, '2026-09-15', 'Exemplo T6'),
(4, 3, 'Baixa', 12, '2026-09-22', 'Exemplo T6'),
(5, 5, 'Entrada', 150, '2026-09-12', 'Exemplo T6'),
(6, 5, 'Baixa', 30, '2026-10-03', 'Exemplo T6'),
(7, 6, 'Entrada', 10, '2026-09-10', 'Exemplo T6'),
(8, 7, 'Entrada', 25, '2026-09-01', 'Exemplo T6'),
(9, 7, 'Baixa', 17, '2026-09-05', 'Exemplo T6'),
(10, 8, 'Entrada', 10, '2026-09-08', 'Exemplo T6'),
(11, 8, 'Baixa', 6, '2026-09-15', 'Exemplo T6'),
(12, 9, 'Entrada', 1500, '2026-09-10', 'Exemplo T6'),
(13, 9, 'Baixa', 250, '2026-09-30', 'Exemplo T6'),
(14, 10, 'Entrada', 5, '2026-09-18', 'Exemplo T6'),
(15, 10, 'Baixa', 5, '2026-09-28', 'Exemplo T6'),
(16, 11, 'Entrada', 40, '2026-09-20', 'Exemplo T6'),
(17, 12, 'Entrada', 24, '2026-09-14', 'Exemplo T6'),
(18, 12, 'Baixa', 4, '2026-09-29', 'Exemplo T6');

ALTER TABLE material_catalogo ALTER COLUMN id RESTART WITH 14;
ALTER TABLE movimentacao_estoque ALTER COLUMN id RESTART WITH 19;

-- ============================================================
-- 13. VÍNCULOS DAS SOLICITAÇÕES COM O CATÁLOGO
-- ============================================================
UPDATE solicitacao
SET material_catalogo_id = 7, material = 'Lâmpada LED 20W'
WHERE id = 17;

UPDATE solicitacao SET material_catalogo_id = 6 WHERE id = 18;
UPDATE solicitacao SET material_catalogo_id = 2 WHERE id = 19;

UPDATE solicitacao
SET material_catalogo_id = 3, material = 'Luvas nitrílicas'
WHERE id = 20;

UPDATE solicitacao
SET material_catalogo_id = 4, material = 'Parafuso sextavado zincado'
WHERE id = 21;

UPDATE solicitacao
SET material_catalogo_id = 8, material = 'Tinta acrílica branca'
WHERE id = 22;

UPDATE solicitacao
SET material_catalogo_id = 5, material = 'Cabo elétrico 2,5 mm²'
WHERE id = 23;

UPDATE solicitacao SET material_catalogo_id = 1 WHERE id = 24;

-- ============================================================
-- 14. PROPOSTAS DE FORNECEDORES
-- ============================================================
INSERT INTO proposta_fornecedor
(id, solicitacao_id, fornecedor_id, valor_unitario, prazo_entrega,
 condicao_pagamento, validade, observacao, data_cotacao, aprovada)
VALUES
(1, 21, 1, 0.45, 5, '30 dias', '2026-12-31',
 'Frete incluso.', '2026-09-22', FALSE),
(2, 21, 2, 0.52, 3, 'À vista', '2026-12-31',
 '', '2026-09-23', FALSE),
(3, 24, 1, 10.00, 5, 'À vista', '2026-12-31',
 '', '2026-09-25', TRUE);

ALTER TABLE proposta_fornecedor ALTER COLUMN id RESTART WITH 4;
