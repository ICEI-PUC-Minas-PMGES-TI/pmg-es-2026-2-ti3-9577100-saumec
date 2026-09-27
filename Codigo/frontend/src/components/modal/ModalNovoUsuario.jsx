import { useState } from 'react';
import '../../styles/modalEditarUsuario.css'; 

function ModalNovoUsuario({ fecharModal, salvarNovoUsuario }) {
    const [formData, setFormData] = useState({
        nome: '',
        email: '',
        grupoId: 1,
        senha: '',
        confirmarSenha: '',
    });

    const [erro, setErro] = useState('');

    function handleChange(campo, valor) {
        setFormData((prev) => ({
            ...prev,
            [campo]: valor,
        }));
    }

    function handleSubmit(e) {
        e.preventDefault();

        if (formData.senha !== formData.confirmarSenha) {
            setErro('As senhas informadas não coincidem.');
            return;
        }

        setErro('');
        salvarNovoUsuario({
            nome: formData.nome,
            email: formData.email,
            senha: formData.senha,
            grupo: {
                id: Number(formData.grupoId)
            }
        });
    }

    return (
        <div className="modal-overlay">
            <div className="modal-container modal-editar-usuario">
                <div className="modal-header">
                    <h2>Cadastrar Novo Usuário</h2>
                    <button type="button" className="btn-fechar" onClick={fecharModal}>
                        &times;
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="modal-body">
                    {erro && (
                        <div style={{ color: '#dc2626', fontSize: '13px', fontWeight: 'bold' }}>
                            {erro}
                        </div>
                    )}

                    {/* Nome Completo */}
                    <div className="form-group">
                        <label>NOME COMPLETO *</label>
                        <input
                            type="text"
                            placeholder="Digite o nome completo"
                            value={formData.nome}
                            onChange={(e) => handleChange('nome', e.target.value)}
                            required
                        />
                    </div>

                    {/* E-mail */}
                    <div className="form-group">
                        <label>E-MAIL *</label>
                        <input
                            type="email"
                            placeholder="exemplo@empresa.com"
                            value={formData.email}
                            onChange={(e) => handleChange('email', e.target.value)}
                            required
                        />
                    </div>

                    {/* Seleção do Grupo */}
                    <div className="form-group">
                        <label>GRUPO *</label>
                        <select
                            value={formData.grupoId}
                            onChange={(e) => handleChange('grupoId', Number(e.target.value))}     
                        >
                            <option value="" disabled hidden>
                        Selecione um grupo
                    </option>
                            <option value={1}>Funcionário</option>
                            <option value={2}>Comprador</option>
                            <option value={3}>Administrador</option>
                            <option value={4}>Almoxarifado</option>
                        </select>
                    </div>

                    {/* Senha */}
                    <div className="form-group">
                        <label>SENHA *</label>
                        <input
                            type="password"
                            placeholder="Digite a senha"
                            value={formData.senha}
                            onChange={(e) => handleChange('senha', e.target.value)}
                            required
                        />
                    </div>

                    {/* Confirmar Senha */}
                    <div className="form-group">
                        <label>CONFIRMAR SENHA *</label>
                        <input
                            type="password"
                            placeholder="Confirme a senha"
                            value={formData.confirmarSenha}
                            onChange={(e) => handleChange('confirmarSenha', e.target.value)}
                            required
                        />
                    </div>

                    <div className="modal-actions">
                        <button type="button" className="btn-cancelar" onClick={fecharModal}>
                            Cancelar
                        </button>
                        <button type="submit" className="btn-salvar">
                            Cadastrar Usuário
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}

export default ModalNovoUsuario;