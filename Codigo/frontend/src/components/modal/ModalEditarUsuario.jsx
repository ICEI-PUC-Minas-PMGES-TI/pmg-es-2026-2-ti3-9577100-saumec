import { useState } from 'react';
import '../../styles/modalEditarUsuario.css';

// Os grupos vêm da API (mesma lista do cadastro), inclusive os criados depois.
function ModalEditarUsuario({ usuario, grupos, fecharModal, salvarUsuario }) {
    const [formData, setFormData] = useState({
        id: usuario.id,
        nome: usuario.nome || '',
        email: usuario.email || '',
        grupoId: usuario.grupo?.id || '',
        ativo: usuario.ativo ?? true,
        novaSenha: '',
    });

    function handleChange(campo, valor) {
        setFormData((prev) => ({
            ...prev,
            [campo]: valor,
        }));
    }

    const [erro, setErro] = useState('');

    function handleSubmit(e) {
        e.preventDefault();

        if (formData.novaSenha && formData.novaSenha.length < 6) {
            setErro('A nova senha deve ter pelo menos 6 caracteres.');
            return;
        }

        setErro('');

        // Se a API recusar, a mensagem volta para a janela.
        salvarUsuario(formData).then((mensagemErro) => {
            if (mensagemErro) setErro(mensagemErro);
        });
    }

    return (
        <div className="modal-overlay">
            <div className="modal-container modal-editar-usuario">
                <div className="modal-header">
                    <h2>Editar Usuário #{formData.id}</h2>
                    <button type="button" className="btn-fechar" onClick={fecharModal}>
                        &times;
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="modal-body">
                    {erro && <span className="mensagem-erro">{erro}</span>}

                    {/* Opção 1: Toggle para Desativar / Ativar */}
                    <div className="form-group row-toggle">
                        <label className="switch-label">
                            <span>Status da Conta:</span>
                            <div className="switch-wrapper">
                                <input
                                    type="checkbox"
                                    checked={Boolean(formData.ativo)}
                                    onChange={(e) => handleChange('ativo', e.target.checked)}
                                />
                                <span className="slider round"></span>
                            </div>
                            <strong className={formData.ativo ? 'status-text-ativo' : 'status-text-inativo'}>
                                {formData.ativo ? 'Ativo' : 'Inativo'}
                            </strong>
                        </label>
                    </div>

                    {/* Ver e Editar Nome Completo */}
                    <div className="form-group">
                        <label>NOME COMPLETO *</label>
                        <input
                            type="text"
                            value={formData.nome}
                            onChange={(e) => handleChange('nome', e.target.value)}
                            required
                        />
                    </div>

                    {/* Alterar E-mail */}
                    <div className="form-group">
                        <label>E-MAIL *</label>
                        <input
                            type="email"
                            value={formData.email}
                            onChange={(e) => handleChange('email', e.target.value)}
                            required
                        />
                    </div>

                    {/* Ver / Alterar Grupo */}
                    <div className="form-group">
                        <label>GRUPO *</label>
                        <select
                            value={formData.grupoId}
                            onChange={(e) => handleChange('grupoId', Number(e.target.value))}
                            required
                        >
                            <option value="">Selecione o grupo</option>
                            {grupos.map((grupo) => (
                                <option key={grupo.id} value={grupo.id}>
                                    {grupo.nome}
                                </option>
                            ))}
                        </select>
                    </div>

                    {/* Alterar Senha (Opcional) */}
                    <div className="form-group">
                        <label>NOVA SENHA (Deixe em branco para manter a atual)</label>
                        <input
                            type="password"
                            placeholder="Digite a nova senha se desejar alterar"
                            value={formData.novaSenha}
                            onChange={(e) => handleChange('novaSenha', e.target.value)}
                        />
                    </div>

                    <div className="modal-actions">
                        <button type="button" className="btn-secundario" onClick={fecharModal}>
                            Cancelar
                        </button>
                        <button type="submit" className="btn-confirmar">
                            Salvar Alterações
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}

export default ModalEditarUsuario;