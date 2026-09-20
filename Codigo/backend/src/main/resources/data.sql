
INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao)
VALUES
(17, 'Lampada LED', 'Lampada LED 20W', 'Eletrica', 'Fernanda Alves', 'Manutencao Predial', 25, 'unidades', 'Media', 'Finalizado', '2026-09-01', ''),
(18, 'Disjuntor 40A', 'Disjuntor bipolar 40 amperes', 'Eletrica', 'Paulo Dias', 'Subestacao', 10, 'unidades', 'Baixa', 'Recebido', '2026-09-02', ''),
(19, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construcao', 'Joao Silva', 'Reforma Galpao A', 30, 'sacos', 'Media', 'Compra realizada', '2026-09-05', ''),
(20, 'Luvas de protecao', 'Luvas de protecao para manutencao', 'EPI', 'Ana Reis', 'Almoxarifado', 50, 'pares', 'Alta', 'Aguardando aprovacao', '2026-09-08', ''),
(21, 'Parafuso sextavado', 'Parafuso sextavado zincado', 'Ferramentas', 'Carlos Lima', 'Linha de Montagem', 500, 'unidades', 'Baixa', 'Cotado', '2026-09-10', 'Verificar medidas antes da compra.'),
(22, 'Tinta acrilica', 'Tinta acrilica branca para parede', 'Construcao', 'Maria Souza', 'Setor Manutencao', 20, 'latas', 'Media', 'Em analise', '2026-09-11', 'Utilizar tinta de boa resistencia.'),
(23, 'Cabo eletrico', 'Cabo eletrico flexivel 2,5 mm2', 'Eletrica', 'Joao Silva', 'Reforma Galpao A', 100, 'metros', 'Alta', 'Pendente', '2026-09-12', 'Material necessario para a reforma.');

ALTER TABLE solicitacao ALTER COLUMN id RESTART WITH 24;
