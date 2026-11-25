import { useEffect, useRef, useState } from 'react';
import "../../styles/Header.css";
import logoSaumec from '../../assets/logo-saumec.png';
import ModalAlterarSenha from '../modal/ModalAlterarSenha';
import Notificacoes from './Notificacoes';

// RF23 (T7): só quem compra recebe o aviso de novas solicitações.
const PERFIS_NOTIFICADOS = ['Comprador', 'Administrador'];


function Header({ usuario, onSair, onAbrirSolicitacao }) {
    const [menuAberto, setMenuAberto] = useState(false);
    const [alterandoSenha, setAlterandoSenha] = useState(false);

    const dropdownRef = useRef(null);

    const nome = usuario?.nome || 'Usuário';
    const email = usuario?.email || '';
    const grupo = usuario?.grupo?.nome || '';
    const inicial = nome.trim().charAt(0).toUpperCase();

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

    function abrirAlteracaoDeSenha() {
        setMenuAberto(false);
        setAlterandoSenha(true);
    }

    function sair() {
        setMenuAberto(false);
        onSair();
    }

    return (
        <header className="header">
            <div className="header-brand">
                <div className="logo">
                    <img src={logoSaumec} alt="SAUMEC" />
                </div>
            </div>

            <div className="user-box" ref={dropdownRef}>
                <div className="header-user-meta">
                    <span className="header-user-name">{nome}</span>
                    {grupo && <span className="header-user-group">{grupo}</span>}
                </div>

                {PERFIS_NOTIFICADOS.includes(grupo) && onAbrirSolicitacao && (
                    <Notificacoes onAbrirSolicitacao={onAbrirSolicitacao} />
                )}

                <button
                    className="btn-perfil"
                    type="button"
                    aria-label={`Abrir menu do perfil de ${nome}`}
                    aria-haspopup="true"
                    aria-expanded={menuAberto}
                    onClick={() => setMenuAberto(!menuAberto)}
                >
                    <span className="perfil-avatar" aria-hidden="true">{inicial}</span>
                    <span>Perfil</span>
                </button>

                {/* Popover / Dropdown de Perfil */}
                {menuAberto && (
                    <div className="perfil-dropdown">
                        <div className="perfil-header">
                            <div className="perfil-info">
                                <strong className="perfil-nome">{nome}</strong>
                                <span className="perfil-grupo">Grupo: {grupo}</span>
                                <span className="perfil-email">E-mail: {email}</span>
                            </div>
                        </div>

                        <hr className="perfil-divisor" />

                        <ul className="perfil-menu">
                            <li>
                                <button type="button" onClick={abrirAlteracaoDeSenha}>
                                    Alterar senha
                                </button>
                            </li>
                            <li>
                                <button type="button" onClick={sair}>
                                    Sair
                                </button>
                            </li>
                        </ul>
                    </div>
                )}
            </div>

            {alterandoSenha && (
                <ModalAlterarSenha
                    usuario={usuario}
                    fecharModal={() => setAlterandoSenha(false)}
                />
            )}
        </header>
    );
}

export default Header;
