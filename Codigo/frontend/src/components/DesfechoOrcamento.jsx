import { useState } from 'react';
import { desfechosOrcamento } from '../data/desfechosOrcamento';
import { mensagemDeErro } from '../services/solicitacoesApi';
import '../styles/desfechoOrcamento.css';

export function DesfechoEtiqueta({ desfecho }) {
    return (
        <span className={'desfecho-etiqueta desfecho-etiqueta--' + desfecho.toLowerCase()}>
            {desfechosOrcamento[desfecho]}
        </span>
    );
}

export default function DesfechoOrcamento({ orcamento, salvarDesfecho, aoSalvar, disabled }) {
    const [desfecho, setDesfecho] = useState(orcamento.desfecho);
    const [motivo, setMotivo] = useState(orcamento.motivoPerda || '');
    const [salvando, setSalvando] = useState(false);
    const [erro, setErro] = useState('');
    const [aviso, setAviso] = useState('');
    const perdido = desfecho === 'PERDIDO';
    const motivoPerda = perdido ? motivo.trim() : null;
    const alterado = desfecho !== orcamento.desfecho || motivoPerda !== orcamento.motivoPerda;

    function limparMensagem() {
        setErro('');
        setAviso('');
    }

    async function salvar(event) {
        event.preventDefault();
        if (disabled || salvando || !alterado) return;

        limparMensagem();
        if (perdido && !motivoPerda) {
            setErro('Informe o motivo da perda.');
            return;
        }

        setSalvando(true);
        try {
            const atualizado = await salvarDesfecho(orcamento.id, { desfecho, motivoPerda });
            setMotivo(motivoPerda || '');
            aoSalvar(atualizado);
            setAviso('Desfecho atualizado.');
        } catch (falha) {
            setErro(mensagemDeErro(falha, 'Não foi possível atualizar o desfecho.'));
        } finally {
            setSalvando(false);
        }
    }

    return (
        <form className="desfecho-formulario" onSubmit={salvar}>
            <fieldset disabled={disabled || salvando}>
                <legend>Desfecho do orçamento</legend>
                <div className="desfecho-controles">
                    <label>
                        Situação comercial
                        <select value={desfecho} onChange={(event) => {
                            setDesfecho(event.target.value);
                            limparMensagem();
                        }}>
                            {Object.entries(desfechosOrcamento).map(([valor, texto]) => (
                                <option key={valor} value={valor}>{texto}</option>
                            ))}
                        </select>
                    </label>
                    {perdido && (
                        <label className="desfecho-motivo-campo">
                            Motivo da perda *
                            <textarea value={motivo} rows={2} maxLength={1000} required
                                onChange={(event) => {
                                    setMotivo(event.target.value);
                                    limparMensagem();
                                }}
                            />
                        </label>
                    )}
                    <button type="submit" className="desfecho-salvar" disabled={!alterado}>
                        {salvando ? 'Salvando…' : 'Salvar desfecho'}
                    </button>
                </div>
                {erro && <p className="desfecho-erro" role="alert">{erro}</p>}
                {aviso && <p className="desfecho-aviso" role="status">{aviso}</p>}
            </fieldset>
        </form>
    );
}
