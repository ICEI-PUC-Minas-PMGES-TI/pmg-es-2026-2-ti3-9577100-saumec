import { useCallback, useEffect, useRef, useState } from 'react';
import {
    buscarNotificacoes,
    marcarNotificacaoComoLida,
    marcarTodasNotificacoesComoLidas,
    mensagemDeErro,
} from '../../services/solicitacoesApi';
import { formatarData } from '../../utils/formatacao';

// Intervalo para conferir se chegaram novas solicitações.
const INTERVALO_MS = 30000;

// RF23 (T7): aviso no cabeçalho com as novas solicitações ainda não lidas.
function Notificacoes({ onAbrirSolicitacao }) {
    const [notificacoes, setNotificacoes] = useState([]);
    const [aberto, setAberto] = useState(false);
    const [erro, setErro] = useState('');
    const caixaRef = useRef(null);

    const carregar = useCallback(() => {
        buscarNotificacoes()
            .then((lista) => {
                setNotificacoes(Array.isArray(lista) ? lista : []);
                setErro('');
            })
            .catch((falha) => setErro(mensagemDeErro(falha, 'Não foi possível carregar as notificações.')));
    }, []);

    useEffect(() => {
        carregar();
        const intervalo = setInterval(carregar, INTERVALO_MS);
        return () => clearInterval(intervalo);
    }, [carregar]);

    // Fecha o painel ao clicar fora dele.
    useEffect(() => {
        function clicarFora(evento) {
            if (caixaRef.current && !caixaRef.current.contains(evento.target)) {
                setAberto(false);
            }
        }
        document.addEventListener('mousedown', clicarFora);
        return () => document.removeEventListener('mousedown', clicarFora);
    }, []);

    function alternar() {
        if (!aberto) carregar();
        setAberto(!aberto);
    }

    async function abrir(notificacao) {
        setAberto(false);
        setNotificacoes((lista) => lista.filter((n) => n.id !== notificacao.id));
        try {
            await marcarNotificacaoComoLida(notificacao.id);
        } catch {
            // Mesmo sem marcar, os detalhes da solicitação são abertos.
        }
        onAbrirSolicitacao(notificacao.solicitacaoId);
    }

    async function marcarTodas() {
        try {
            await marcarTodasNotificacoesComoLidas();
            setNotificacoes([]);
            setAberto(false);
        } catch (falha) {
            setErro(mensagemDeErro(falha, 'Não foi possível marcar as notificações como lidas.'));
        }
    }

    const total = notificacoes.length;

    return (
        <div className="notificacoes" ref={caixaRef}>
            <button
                type="button"
                className="notificacoes-sino"
                aria-label={total ? `Notificações: ${total} nova(s) solicitação(ões)` : 'Notificações: nenhuma nova'}
                aria-haspopup="true"
                aria-expanded={aberto}
                onClick={alternar}
            >
                <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
                    <path
                        d="M12 3a6 6 0 0 0-6 6v3.6l-1.7 2.9A1 1 0 0 0 5.2 17h13.6a1 1 0 0 0 .9-1.5L18 12.6V9a6 6 0 0 0-6-6Zm-2.5 15.5a2.5 2.5 0 0 0 5 0"
                        fill="none"
                        stroke="currentColor"
                        strokeWidth="1.8"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                    />
                </svg>
                {total > 0 && <span className="notificacoes-contador">{total > 99 ? '99+' : total}</span>}
            </button>

            {aberto && (
                <div className="notificacoes-painel" role="dialog" aria-label="Novas solicitações">
                    <h2>Novas solicitações</h2>

                    {erro && <p className="notificacoes-vazio" role="alert">{erro}</p>}

                    {!erro && !total && (
                        <p className="notificacoes-vazio">Nenhuma nova solicitação.</p>
                    )}

                    {total > 0 && (
                        <ul>
                            {notificacoes.map((n) => (
                                <li key={n.id}>
                                    <button type="button" onClick={() => abrir(n)}>
                                        <strong>
                                            #{String(n.solicitacaoId).padStart(3, '0')} · {n.material}
                                        </strong>
                                        <span>
                                            {n.solicitante || 'Solicitante'} · {formatarData(n.dataSolicitacao)}
                                        </span>
                                    </button>
                                </li>
                            ))}
                        </ul>
                    )}

                    {total > 0 && (
                        <div className="notificacoes-rodape">
                            <button type="button" onClick={marcarTodas}>Marcar todas como lidas</button>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}

export default Notificacoes;
