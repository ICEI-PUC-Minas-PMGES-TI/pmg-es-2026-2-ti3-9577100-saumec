
INSERT INTO grupo (id, nome) VALUES
(1, 'Funcionário'),
(2, 'Comprador'),
(3, 'Administrador'),
(4, 'Almoxarifado'),
(5, 'Comercial'),
(6, 'Projetista'),
(7, 'Gestor');

-- O valor abaixo corresponde à hash BCrypt da senha "123123"
INSERT INTO usuario (nome, email, senha, ativo, grupo_id)
VALUES
('Administrador', 'admin@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 3),
('João Silva', 'joao@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 1),
('Maria Souza', 'maria@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 2),
('Carlos Lima', 'carlos@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 4),
('Ana Costa', 'ana@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 5),
('Pedro Rocha', 'pedro@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 6),
('Lúcia Martins', 'lucia@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 7);



-- INSERT INTO solicitacao
-- (id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao)
-- VALUES
-- (17, 'Lâmpada LED', 'Lâmpada LED 20W', 'Elétrica', 'Fernanda Alves', 'Manutenção Predial', 25, 'unidades', 'Média', 'Finalizado', '2026-09-01', ''),
-- (18, 'Disjuntor 40A', 'Disjuntor bipolar 40 amperes', 'Elétrica', 'Paulo Dias', 'Subestação', 10, 'unidades', 'Baixa', 'Recebido', '2026-09-02', ''),
-- (19, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 'João Silva', 'Reforma Galpão A', 30, 'sacos', 'Média', 'Compra realizada', '2026-09-05', ''),
-- (20, 'Luvas de proteção', 'Luvas de proteção para manutenção', 'EPI', 'Ana Reis', 'Almoxarifado', 50, 'pares', 'Alta', 'Aguardando aprovação', '2026-09-08', ''),
-- (21, 'Parafuso sextavado', 'Parafuso sextavado zincado', 'Ferramentas', 'Carlos Lima', 'Linha de Montagem', 500, 'unidades', 'Baixa', 'Cotado', '2026-09-10', 'Verificar medidas antes da compra.'),
-- (22, 'Tinta acrílica', 'Tinta acrílica branca para parede', 'Construção', 'Maria Souza', 'Setor Manutenção', 20, 'latas', 'Média', 'Em análise', '2026-09-11', 'Utilizar tinta de boa resistência.'),
-- (23, 'Cabo elétrico', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 'João Silva', 'Reforma Galpão A', 100, 'metros', 'Alta', 'Pendente', '2026-09-12', 'Material necessário para a reforma.');

-- INSERT INTO solicitacao
-- (id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao, fornecedor, valor, prazo_entrega, condicao_pagamento, data_aprovacao)
-- VALUES
-- (24, 'Cabo elétrico', 'Cabo elétrico flexível 10 mm²', 'Elétrica', 'João Silva', 'Reforma Galpão A', 100, 'metros', 'Alta', 'Aprovado', '2026-09-20', '', 'Fornecedor A', 8.50, 5, '30 dias', '2026-09-26'),
-- (25, 'Luvas de proteção', 'Luvas nitrílicas para manutenção', 'EPI', 'Ana Reis', 'Almoxarifado', 40, 'pares', 'Média', 'Aprovado', '2026-09-18', '', 'Fornecedor D', 7.80, 3, 'À vista', '2026-09-25'),
-- (26, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 'Carlos Lima', 'Linha de Montagem', 40, 'sacos', 'Média', 'Aprovado', '2026-09-15', '', 'Fornecedor B', 31.00, 7, '28 dias', '2026-09-24');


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
 'Cotado', '2026-09-10',
 'Verificar medidas antes da compra.'),

(22, 'Tinta acrílica', 'Tinta acrílica branca para parede', 'Construção', 2,
 'Setor Manutenção', 20, 'latas', 'Média',
 'Em análise', '2026-09-11',
 'Utilizar tinta de boa resistência.'),

(23, 'Cabo elétrico', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 2,
 'Reforma Galpão A', 100, 'metros', 'Alta',
 'Pendente', '2026-09-12',
 'Material necessário para a reforma.');

INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante_id, setor_projeto,
 quantidade, unidade, prioridade, status, data_solicitacao, observacao,
 cotacao_fornecedor_id, fornecedor, valor, prazo_entrega, condicao_pagamento, data_aprovacao)
VALUES
(24, 'Cabo elétrico 10 mm²', 'Solicitação aprovada para testar o registro de compra.',
 'Elétrica', 2, 'Reforma Galpão A', 1, 'metros', 'Média',
 'Aprovado', '2026-09-20', '', 1, 'Eletro Sul Materiais', 10.00, 5,
 'À vista', '2026-09-26');


INSERT INTO fornecedor
(id, nome, cnpj, telefone, email, categoria, ativo, observacao)
VALUES
(1, 'Eletro Sul Materiais', '12.345.678/0001-90', '(31) 3333-1000', 'compras@eletrosul.com', 'Elétrica', TRUE, 'Fornecedor recorrente de cabos e disjuntores.'),
(2, 'Construminas Atacado', '23.456.789/0001-01', '(31) 3333-2000', 'vendas@construminas.com', 'Construção', TRUE, 'Prazo médio de entrega de 7 dias.'),
(3, 'Protec EPI', '34.567.890/0001-12', '(31) 3333-3000', 'atendimento@protecepi.com', 'EPI', FALSE, 'Manter inativo até nova avaliação comercial.');

INSERT INTO material_catalogo
(id, nome, descricao, unidade_medida, categoria, ativo, observacao)
VALUES
(1, 'Cabo elétrico 10 mm²', 'Cabo elétrico flexível para instalações industriais.', 'metros', 'Elétrica', TRUE, 'Usado em reformas e manutenção predial.'),
(2, 'Cimento CP-II', 'Cimento Portland CP-II para obras e reparos.', 'sacos', 'Construção', TRUE, 'Saco de 50 kg.'),
(3, 'Luvas nitrílicas', 'Luvas de proteção nitrílicas para manutenção.', 'pares', 'EPI', TRUE, 'Priorizar tamanhos M e G.'),
(4, 'Parafuso sextavado zincado', 'Parafuso sextavado zincado para montagem e fixação.', 'unidades', 'Ferramentas', TRUE, 'Conferir medida antes da compra.');

INSERT INTO compra
(id, numero_pedido, data_pedido, confirmacao_fornecedor, valor_unitario_final, valor_total, previsao_entrega, observacao, justificativa_divergencia, solicitacao_id)
VALUES
(1, 'PC-2026-0001', '2026-09-26', 'Pedido confirmado por e-mail', 31.00, 930.00, '2026-10-03', 'Compra criada para teste de recebimento.', NULL, 19);


ALTER TABLE solicitacao ALTER COLUMN id RESTART WITH 27;

ALTER TABLE grupo ALTER COLUMN id RESTART WITH 8;

ALTER TABLE fornecedor ALTER COLUMN id RESTART WITH 4;

ALTER TABLE material_catalogo ALTER COLUMN id RESTART WITH 5;

ALTER TABLE compra ALTER COLUMN id RESTART WITH 2;

-- =====================================================================
-- EXEMPLO T6 (Consulta de estoque) - dados de exemplo, podem ser apagados.
-- Para remover: apague daqui ate o fim do arquivo.
-- Materiais 5 a 13 e todas as movimentacoes marcadas com 'Exemplo T6'.
-- Os materiais 1, 4 e 13 ficam sem movimentacao (saldo 0).
-- =====================================================================
INSERT INTO material_catalogo
(id, nome, descricao, unidade_medida, categoria, ativo, observacao)
VALUES
(5, 'Cabo elétrico 2,5 mm²', 'Cabo elétrico flexível 2,5 mm² para circuitos de tomadas.', 'metros', 'Elétrica', TRUE, 'Exemplo T6'),
(6, 'Disjuntor 40A', 'Disjuntor bipolar de 40 amperes.', 'unidades', 'Elétrica', TRUE, 'Exemplo T6'),
(7, 'Lâmpada LED 20W', 'Lâmpada LED tubular de 20W.', 'unidades', 'Elétrica', TRUE, 'Exemplo T6'),
(8, 'Tinta acrílica branca', 'Tinta acrílica branca para parede, lata de 18 L.', 'latas', 'Construção', TRUE, 'Exemplo T6'),
(9, 'Tubo PVC 25 mm', 'Tubo de PVC soldável de 25 mm.', 'metros', 'Hidráulica', TRUE, 'Exemplo T6'),
(10, 'Registro de esfera 3/4"', 'Registro de esfera em PVC de 3/4 de polegada.', 'unidades', 'Hidráulica', TRUE, 'Exemplo T6'),
(11, 'Detergente industrial', 'Detergente neutro para limpeza industrial.', 'litros', 'Limpeza', TRUE, 'Exemplo T6'),
(12, 'Óculos de segurança', 'Óculos de proteção com lente incolor.', 'unidades', 'EPI', TRUE, 'Exemplo T6'),
(13, 'Chave combinada 13 mm', 'Chave combinada de 13 mm em aço cromo-vanádio.', 'unidades', 'Ferramentas', TRUE, 'Exemplo T6');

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

-- =====================================================================
-- Vinculo das solicitacoes de exemplo com o catalogo de materiais.
-- Toda solicitacao nova ja nasce com o material escolhido no catalogo.
-- =====================================================================
UPDATE solicitacao SET material_catalogo_id = 7, material = 'Lâmpada LED 20W' WHERE id = 17;
UPDATE solicitacao SET material_catalogo_id = 6 WHERE id = 18;
UPDATE solicitacao SET material_catalogo_id = 2 WHERE id = 19;
UPDATE solicitacao SET material_catalogo_id = 3, material = 'Luvas nitrílicas' WHERE id = 20;
UPDATE solicitacao SET material_catalogo_id = 4, material = 'Parafuso sextavado zincado' WHERE id = 21;
UPDATE solicitacao SET material_catalogo_id = 8, material = 'Tinta acrílica branca' WHERE id = 22;
UPDATE solicitacao SET material_catalogo_id = 5, material = 'Cabo elétrico 2,5 mm²' WHERE id = 23;
UPDATE solicitacao SET material_catalogo_id = 1 WHERE id = 24;

-- Cotacao de exemplo para a solicitacao #21 (status Cotado), pronta para aprovar.
INSERT INTO proposta_fornecedor
(id, solicitacao_id, fornecedor_id, valor_unitario, prazo_entrega, condicao_pagamento, validade, observacao, data_cotacao, aprovada)
VALUES
(1, 21, 1, 0.45, 5, '30 dias', '2026-12-31', 'Frete incluso.', '2026-09-22', FALSE),
(2, 21, 2, 0.52, 3, 'À vista', '2026-12-31', '', '2026-09-23', FALSE),
(3, 24, 1, 10.00, 5, 'À vista', '2026-12-31', '', '2026-09-25', TRUE);

ALTER TABLE proposta_fornecedor ALTER COLUMN id RESTART WITH 4;

-- Referências de desenvolvimento compartilhadas pelas tarefas T5 e T7.
INSERT INTO projeto_os (id, codigo, nome, ativo) VALUES
    (1, 'PROJ-001', 'Reforma Galpão A', true),
    (2, 'OS-002', 'Manutenção Predial', true),
    (3, 'OS-003', 'Subestação', true);
ALTER TABLE projeto_os ALTER COLUMN id RESTART WITH 4;

-- T3: exemplos de projetos e OS, com IDs preservados para T5/T7.
UPDATE projeto_os SET tipo = 'PROJETO', cliente_nome = 'Cliente de demonstração',
    descricao = 'Reforma das instalações do Galpão A' WHERE id = 1;
UPDATE projeto_os SET tipo = 'OS', projeto_pai_id = 1,
    cliente_nome = 'Cliente de demonstração' WHERE id IN (2, 3);

-- T1: clientes de exemplo; o projeto PROJ-001 (e suas OS) passa a apontar para o cliente 1.
INSERT INTO cliente (id, nome, cpf_cnpj, contato, telefone, email, cidade, ativo, observacao) VALUES
    (1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55', 'Paulo Mendes', '(31) 3555-1200',
        'compras@serraazul.example', 'Belo Horizonte', TRUE, 'Linha de envase de garrafas de vidro.'),
    (2, 'Bebidas Vale Verde S.A.', '67.890.123/0001-44', 'Renata Alves', '(31) 3444-8800',
        'engenharia@valeverde.example', 'Contagem', TRUE, NULL),
    (3, 'Marcos Pereira', '123.456.789-09', NULL, '(31) 99876-5432',
        'marcos.pereira@example.com', 'Sete Lagoas', TRUE, 'Cervejaria artesanal em implantação.');
ALTER TABLE cliente ALTER COLUMN id RESTART WITH 4;

UPDATE projeto_os SET cliente_id = 1, cliente_nome = 'Cervejaria Serra Azul Ltda',
    cliente_documento = '45.123.987/0001-55' WHERE id IN (1, 2, 3);

-- As solicitações de exemplo foram criadas antes do prazo desejado e do Projeto/OS (T7);
-- sem isso o painel mostrava "—" em "Necessária para" em todas elas.
UPDATE solicitacao SET data_necessidade = '2026-09-10', projeto_os_id = 2, setor_projeto = 'OS-002 — Manutenção Predial' WHERE id = 17;
UPDATE solicitacao SET data_necessidade = '2026-09-12', projeto_os_id = 3, setor_projeto = 'OS-003 — Subestação' WHERE id = 18;
UPDATE solicitacao SET data_necessidade = '2026-10-03', projeto_os_id = 1, setor_projeto = 'PROJ-001 — Reforma Galpão A' WHERE id IN (19, 23, 24);
UPDATE solicitacao SET data_necessidade = '2026-09-20' WHERE id = 20;
UPDATE solicitacao SET data_necessidade = '2026-09-25' WHERE id = 21;
UPDATE solicitacao SET data_necessidade = '2026-09-30' WHERE id = 22;

-- A compra de exemplo não tinha fornecedor (o recebimento mostrava "-").
UPDATE compra SET fornecedor_id = 2 WHERE id = 1;
