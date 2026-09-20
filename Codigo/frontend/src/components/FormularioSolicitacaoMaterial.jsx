import {
    categoriasMaterial,
    prioridadesSolicitacao,
    setoresProjetos,
    unidadesMaterial,
} from '../data/opcoesSolicitacaoMaterial';

function FormularioSolicitacaoMaterial({
    dados,
    atualizarCampo,
    salvarRascunho,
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
                <h2>Dados do material</h2>
            </div>

            <div className="formulario-grid">
                <div className="campo-formulario campo-completo">
                    <label htmlFor="material">Nome do material *</label>
                    <input
                        id="material"
                        name="material"
                        type="text"
                        value={dados.material}
                        onChange={atualizarCampo}
                        placeholder="Ex.: Cabo elétrico"
                        required
                    />
                </div>

                <div className="campo-formulario">
                    <label htmlFor="categoria">Categoria *</label>
                    <select
                        id="categoria"
                        name="categoria"
                        value={dados.categoria}
                        onChange={atualizarCampo}
                        required
                    >
                        <option value="">Selecione</option>
                        {categoriasMaterial.map((categoria) => (
                            <option key={categoria} value={categoria}>
                                {categoria}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="campo-formulario">
                    <label htmlFor="setorProjeto">Projeto ou setor *</label>
                    <select
                        id="setorProjeto"
                        name="setorProjeto"
                        value={dados.setorProjeto}
                        onChange={atualizarCampo}
                        required
                    >
                        <option value="">Selecione</option>
                        {setoresProjetos.map((setorProjeto) => (
                            <option key={setorProjeto} value={setorProjeto}>
                                {setorProjeto}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="campo-formulario">
                    <label htmlFor="quantidade">Quantidade *</label>
                    <input
                        id="quantidade"
                        name="quantidade"
                        type="number"
                        min="1"
                        value={dados.quantidade}
                        onChange={atualizarCampo}
                        required
                    />
                </div>

                <div className="campo-formulario">
                    <label htmlFor="unidade">Unidade *</label>
                    <select
                        id="unidade"
                        name="unidade"
                        value={dados.unidade}
                        onChange={atualizarCampo}
                        required
                    >
                        <option value="">Selecione</option>
                        {unidadesMaterial.map((unidade) => (
                            <option key={unidade} value={unidade}>
                                {unidade}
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
                    <label htmlFor="dataNecessidade">Data de necessidade *</label>
                    <input
                        id="dataNecessidade"
                        name="dataNecessidade"
                        type="date"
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
                    <label htmlFor="observacao">Observações</label>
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
                <button type="button" className="btn-secundario" onClick={salvarRascunho}>
                    Salvar rascunho
                </button>
                <button type="submit" className="btn-confirmar">
                    Enviar solicitação
                </button>
            </div>
        </form>
    );
}

export default FormularioSolicitacaoMaterial;
