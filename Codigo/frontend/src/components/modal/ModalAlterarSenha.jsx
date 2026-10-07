import { useState } from 'react';

import {
    alterarSenhaUsuario,
    mensagemDeErro
} from '../../services/solicitacoesApi';

import '../../styles/modalEditarUsuario.css';

const TAMANHO_MINIMO = 6;

// Troca da própria senha (RF04), aberta pelo menu do perfil.
function ModalAlterarSenha({ usuario, fecharModal }) {
    const [dados, setDados] = useState({
        senhaAtual: '',
        novaSenha: '',
        confirmarSenha: '',
    });
    const [mensagem, setMensagem] = useState('');
    const [concluido, setConcluido] = useState(false);

    function atualizarCampo(event) {
        const { name, value } = event.target;
        setDados((atuais) => ({ ...atuais, [name]: value }));
        setMensagem('');
    }

    async function salvar(event) {
        event.preventDefault();

        if (dados.novaSenha.length < TAMANHO_MINIMO) {
            setMensagem(`A nova senha deve ter pelo menos ${TAMANHO_MINIMO} caracteres.`);
            return;
        }

        if (dados.novaSenha !== dados.confirmarSenha) {
            setMensagem('A confirmação não coincide com a nova senha.');
            return;
        }

        try {
            await alterarSenhaUsuario(usuario.id, dados.senhaAtual, dados.novaSenha);
            setConcluido(true);
            setMensagem('Senha alterada com sucesso.');
        } catch (erro) {
            setMensagem(mensagemDeErro(erro, 'Não foi possível alterar a senha.'));
        }
    }

    return (
        <div className="modal-overlay">
            <div className="modal-container modal-editar-usuario">
                <div className="modal-header">
                    <h2>Alterar minha senha</h2>
                    <button type="button" className="btn-fechar" onClick={fecharModal}>
                        ×
                    </button>
                </div>

                <form onSubmit={salvar} className="modal-body">
                    <div className="form-group">
                        <label htmlFor="senha-atual">SENHA ATUAL *</label>
                        <input
                            id="senha-atual"
                            name="senhaAtual"
                            type="password"
                            autoComplete="current-password"
                            value={dados.senhaAtual}
                            onChange={atualizarCampo}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="senha-nova">NOVA SENHA *</label>
                        <input
                            id="senha-nova"
                            name="novaSenha"
                            type="password"
                            autoComplete="new-password"
                            value={dados.novaSenha}
                            onChange={atualizarCampo}
                            minLength={TAMANHO_MINIMO}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="senha-confirmar">CONFIRMAR NOVA SENHA *</label>
                        <input
                            id="senha-confirmar"
                            name="confirmarSenha"
                            type="password"
                            autoComplete="new-password"
                            value={dados.confirmarSenha}
                            onChange={atualizarCampo}
                            required
                        />
                    </div>

                    {mensagem && <p className="mensagem-formulario" role="status">{mensagem}</p>}

                    <div className="modal-actions">
                        <button type="button" className="btn-secundario" onClick={fecharModal}>
                            {concluido ? 'Fechar' : 'Cancelar'}
                        </button>

                        {!concluido && (
                            <button type="submit" className="btn-confirmar">
                                Salvar nova senha
                            </button>
                        )}
                    </div>
                </form>
            </div>
        </div>
    );
}

export default ModalAlterarSenha;
