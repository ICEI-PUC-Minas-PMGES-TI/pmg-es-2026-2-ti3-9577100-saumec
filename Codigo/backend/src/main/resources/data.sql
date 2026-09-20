
INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao)
VALUES
(17, 'Lâmpada LED', 'Lâmpada LED 20W', 'Elétrica', 'Fernanda Alves', 'Manutenção Predial', 25, 'unidades', 'Média', 'Finalizado', '2026-09-01', ''),
(18, 'Disjuntor 40A', 'Disjuntor bipolar 40 amperes', 'Elétrica', 'Paulo Dias', 'Subestação', 10, 'unidades', 'Baixa', 'Recebido', '2026-09-02', ''),
(19, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 'João Silva', 'Reforma Galpão A', 30, 'sacos', 'Média', 'Compra realizada', '2026-09-05', ''),
(20, 'Luvas de proteção', 'Luvas de proteção para manutenção', 'EPI', 'Ana Reis', 'Almoxarifado', 50, 'pares', 'Alta', 'Aguardando aprovação', '2026-09-08', ''),
(21, 'Parafuso sextavado', 'Parafuso sextavado zincado', 'Ferramentas', 'Carlos Lima', 'Linha de Montagem', 500, 'unidades', 'Baixa', 'Cotado', '2026-09-10', 'Verificar medidas antes da compra.'),
(22, 'Tinta acrílica', 'Tinta acrílica branca para parede', 'Construção', 'Maria Souza', 'Setor Manutenção', 20, 'latas', 'Média', 'Em análise', '2026-09-11', 'Utilizar tinta de boa resistência.'),
(23, 'Cabo elétrico', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 'João Silva', 'Reforma Galpão A', 100, 'metros', 'Alta', 'Pendente', '2026-09-12', 'Material necessário para a reforma.');

ALTER TABLE solicitacao ALTER COLUMN id RESTART WITH 24;
