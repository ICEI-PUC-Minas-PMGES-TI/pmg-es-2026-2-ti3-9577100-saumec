import { useEffect, useRef, useState } from 'react';
import "../../styles/Header.css";
import logoSaumec from '../../assets/logo-saumec.png';


function Header({ onSair }) {
    const [menuAberto, setMenuAberto] = useState(false);
    const [usuario] = useState(() => {
        // Carrega os dados do usuário salvo no localStorage
        const usuarioSalvo = localStorage.getItem('usuario');

        if (!usuarioSalvo) {
            return {
                nome: 'João Silva',
                email: 'usuario@saumec.com.br',
                grupo: 'TECNOLOGIA'
            };
        }

        const dados = JSON.parse(usuarioSalvo);

        return {
            nome: dados.nome || 'Usuário',
            email: dados.email || 'sem-email@saumec.com.br',
            grupo: dados.grupo?.nome || dados.grupo || 'GERAL'
        };
    });

    const dropdownRef = useRef(null);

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
        localStorage.removeItem('token');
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
            <img src={logoSaumec} alt="SAUMEC" />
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
                        {/* Topo do Card com as Informações */}
                        <div className="perfil-header">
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
                                    Meu perfil
                                </button>
                            </li>
                            <li>
                                <button type="button" onClick={() => setMenuAberto(false)}>
                                    Configurações
                                </button>
                            </li>
                            <li>
                                <button type="button" onClick={() => setMenuAberto(false)}>
                                    Ajuda
                                </button>
                            </li>
                            <li>
                                <button type="button" onClick={handleLogout}>
                                    Sair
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