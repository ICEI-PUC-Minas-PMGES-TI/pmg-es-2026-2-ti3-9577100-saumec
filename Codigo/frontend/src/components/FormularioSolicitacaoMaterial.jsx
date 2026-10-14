import {
    prioridadesSolicitacao,
} from '../data/opcoesSolicitacaoMaterial';
import { hojeISO } from '../utils/formatacao';

function FormularioSolicitacaoMaterial({
    dados,
    materiais,
    projetos,
    carregando,
    materialEscolhido,
    enviando,
    temRascunho,
    atualizarCampo,
    salvarRascunho,
    descartarRascunho,
    enviarSolicitacao,
}) {
    function atualizarArquivo(event) {
        atualizarCampo({
            target: {
                name: 'anexo',
                value: event.target.files[0] || null,
            },
        });
    }

    return (
        <form className="formulario-solicitacao" onSubmit={enviarSolicitacao}>
            <div className="formulario-cabecalho">
                <h2>Dados da solicitação</h2>
                <p>Informe o material, o destino e o prazo da compra. Campos com * são obrigatórios.</p>
            </div>

            <div className="formulario-grid">
                <div className="campo-formulario campo-completo">
                    <label htmlFor="materialId">Material (catálogo) *</label>
                    <select
                        id="materialId"
                        name="materialId"
                        value={dados.materialId}
                        onChange={atualizarCampo}
                        required
                    >
                        <option value="">Selecione o material</option>
                        {materiais.map((material) => (
                            <option key={material.id} value={material.id}>
                                {material.nome} — {material.unidadeMedida}
                            </option>
                        ))}
                    </select>
                    <small>
                        Não encontrou o material? Peça ao Compras ou ao Almoxarifado para cadastrá-lo no catálogo.
                    </small>
                </div>

                <div className="campo-formulario">
                    <label htmlFor="categoria">Categoria</label>
                    <input
                        id="categoria"
                        type="text"
                        value={materialEscolhido?.categoria || ''}
                        placeholder="Preenchida pelo catálogo"
                        readOnly
                    />
                </div>

                <div className="campo-formulario">
                    <label htmlFor="unidade">Unidade</label>
                    <input
                        id="unidade"
                        type="text"
                        value={materialEscolhido?.unidadeMedida || ''}
                        placeholder="Preenchida pelo catálogo"
                        readOnly
                    />
                </div>

                <div className="campo-formulario">
                    <label htmlFor="quantidade">Quantidade *</label>
                    <input
                        id="quantidade"
                        name="quantidade"
                        type="number"
                        min="1"
                        step="1"
                        value={dados.quantidade}
                        onChange={atualizarCampo}
                        required
                    />
                </div>

                <div className="campo-formulario">
                    <label htmlFor="projetoOsId">Projeto/OS *</label>
                    <select
                        id="projetoOsId"
                        name="projetoOsId"
                        value={dados.projetoOsId}
                        onChange={atualizarCampo}
                        required
                    >
                        <option value="">Selecione</option>
                        {projetos.map((projeto) => (
                            <option key={projeto.id} value={projeto.id}>
                                {projeto.codigo} — {projeto.nome}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="campo-formulario">
                    <label htmlFor="prioridade">Prioridade *</label>
                    <select
                        id="prioridade"
                        name="prioridade"
                        value={dados.prioridade}
                        onChange={atualizarCampo}
                        required
                    >
                        <option value="">Selecione</option>
                        {prioridadesSolicitacao.map((prioridade) => (
                            <option key={prioridade} value={prioridade}>
                                {prioridade}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="campo-formulario">
                    <label htmlFor="dataNecessidade">Prazo desejado *</label>
                    <input
                        id="dataNecessidade"
                        name="dataNecessidade"
                        type="date"
                        min={hojeISO()}
                        value={dados.dataNecessidade}
                        onChange={atualizarCampo}
                        required
                    />
                </div>

                <div className="campo-formulario campo-completo">
                    <label htmlFor="justificativa">Justificativa *</label>
                    <textarea
                        id="justificativa"
                        name="justificativa"
                        value={dados.justificativa}
                        onChange={atualizarCampo}
                        placeholder="Explique o motivo da compra"
                        rows="4"
                        required
                    />
                </div>

                <div className="campo-formulario campo-completo">
                    <label htmlFor="observacoes">Observações</label>
                    <textarea
                        id="observacoes"
                        name="observacoes"
                        value={dados.observacoes}
                        onChange={atualizarCampo}
                        placeholder="Inclua informações importantes para a compra"
                        rows="4"
                    />
                </div>

                <div className="campo-formulario campo-completo">
                    <label htmlFor="anexo">Anexo</label>
                    <input
                        id="anexo"
                        name="anexo"
                        type="file"
                        onChange={atualizarArquivo}
                    />
                    {dados.anexo && <span>{dados.anexo.name}</span>}
                </div>
            </div>

            <div className="formulario-acoes">
                {temRascunho && (
                    <button type="button" className="btn-secundario" onClick={descartarRascunho}>
                        Descartar rascunho
                    </button>
                )}
                <button type="button" className="btn-secundario" onClick={salvarRascunho}>
                    Salvar rascunho
                </button>
                <button type="submit" className="btn-confirmar" disabled={enviando || carregando || !materiais.length || !projetos.length}>
                    {enviando ? 'Enviando...' : 'Enviar solicitação'}
                </button>
            </div>
        </form>
    );
}

export default FormularioSolicitacaoMaterial;
