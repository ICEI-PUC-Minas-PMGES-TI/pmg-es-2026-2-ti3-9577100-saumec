import { useEffect, useRef, useState } from 'react';
import "../../styles/Header.css";

function Header({ onSair }) {
    const [menuAberto, setMenuAberto] = useState(false);
    const [usuario, setUsuario] = useState({
        nome: 'João Silva',
        email: 'usuario@saumec.com.br',
        grupo: 'TECNOLOGIA'
    });

    const dropdownRef = useRef(null);

    useEffect(() => {
        // Carrega os dados do usuário salvo no localStorage
        const usuarioSalvo = localStorage.getItem('usuario');
        
        if (usuarioSalvo) {
            try {
                const dados = JSON.parse(usuarioSalvo);
                setUsuario({
                    nome: dados.nome || 'Usuário',
                    email: dados.email || 'sem-email@saumec.com.br',
                    grupo: dados.grupo?.nome || dados.grupo || 'GERAL'
                });
            } catch (erro) {
                console.error('Erro ao ler dados do usuário logado:', erro);
            }
        }
    }, []);

    // Fecha o menu se o usuário clicar fora dele
    useEffect(() => {
        function handleClickFora(event) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
                setMenuAberto(false);
            }
        }
        document.addEventListener('mousedown', handleClickFora);
        return () => document.removeEventListener('mousedown', handleClickFora);
    }, []);

    function handleLogout() {
        localStorage.removeItem('usuario');
        setMenuAberto(false);
        if (onSair) {
            onSair();
        } else {
            window.location.reload(); // Se não passar função de logout, recarrega para voltar à tela inicial
        }
    }

    return (
        <header className="header">
            <div className="logo">
                SAUMEC
            </div>

            <div className="user-box" ref={dropdownRef}>
                <span>
                    Usuário: {usuario.nome}
                </span>

                <button 
                    className="btn-perfil" 
                    type="button"
                    onClick={() => setMenuAberto(!menuAberto)}
                >
                    Perfil
                </button>

                {/* Popover / Dropdown de Perfil */}
                {menuAberto && (
                    <div className="perfil-dropdown">
                        {/* Topo do Card com Foto/Ícone e Informações */}
                        <div className="perfil-header">
                            <div className="avatar-circle">
                                <span className="avatar-icon">📷</span>
                            </div>
                            <div className="perfil-info">
                                <strong className="perfil-nome">{usuario.nome}</strong>
                                <span className="perfil-grupo">Grupo: {usuario.grupo}</span>
                                <span className="perfil-email">E-mail: {usuario.email}</span>
                            </div>
                        </div>

                        <hr className="perfil-divisor" />

                        {/* Opções de Navegação */}
                        <ul className="perfil-menu">
                            <li>
                                <button type="button" onClick={() => setMenuAberto(false)}>
                                    <span className="icon">👤</span> Profile
                                </button>
                            </li>
                            <li>
                                <button type="button" onClick={() => setMenuAberto(false)}>
                                    <span className="icon">⚙️</span> Settings
                                </button>
                            </li>
                            <li>
                                <button type="button" onClick={() => setMenuAberto(false)}>
                                    <span className="icon">❓</span> FAQ
                                </button>
                            </li>
                            <li>
                                <button type="button" className="btn-sair" onClick={handleLogout}>
                                    <span className="icon">↪</span> Sair
                                </button>
                            </li>
                        </ul>
                    </div>
                )}
            </div>
        </header>
    );
}

export default Header;