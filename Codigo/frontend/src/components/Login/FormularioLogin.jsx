import { useState } from "react";

function FormularioLogin({ dados, erro, atualizarCampo, submeter }) {
    const [mostrarSenha, setMostrarSenha] = useState(false);

    function aoAlterarCampo(evento) {
        const { name, value } = evento.target;
        atualizarCampo(name, value);
    }

    function aoSubmeter(evento) {
        evento.preventDefault();
        submeter();
    }

    return (
        <form className="login-form" onSubmit={aoSubmeter}>
            <div className="login-field">
                <label htmlFor="login-email">E-mail</label>
                <input
                    id="login-email"
                    name="email"
                    type="email"
                    value={dados.email}
                    onChange={aoAlterarCampo}
                    placeholder="joao.silva@empresa.com"
                    autoComplete="username"
                    required
                />
            </div>

            <div className="login-field">
                <label htmlFor="login-senha">Senha</label>
                <div className="login-input-wrap">
                    <input
                        id="login-senha"
                        name="senha"
                        type={mostrarSenha ? "text" : "password"}
                        value={dados.senha}
                        onChange={aoAlterarCampo}
                        placeholder="********"
                        autoComplete="current-password"
                        required
                    />
                    <button
                        type="button"
                        className="login-password-toggle"
                        aria-label={mostrarSenha ? "Ocultar senha" : "Mostrar senha"}
                        aria-pressed={mostrarSenha}
                        onClick={() => setMostrarSenha((atual) => !atual)}
                    >
                        {mostrarSenha ? (
                            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                                <path d="M3 3L21 21M10.6 10.7A2 2 0 0013.3 13.4" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" />
                                <path d="M9.9 5.2A10.7 10.7 0 0112 5c5.2 0 8.6 4.1 9.5 6-.4.9-1.5 2.4-3.2 3.7M6.2 6.3C4.2 7.5 2.9 9.3 2.5 11c.9 1.9 4.3 6 9.5 6 1.1 0 2.1-.2 3-.5" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
                            </svg>
                        ) : (
                            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                                <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" stroke="currentColor" strokeWidth="1.8" strokeLinejoin="round" />
                                <circle cx="12" cy="12" r="3" stroke="currentColor" strokeWidth="1.8" />
                            </svg>
                        )}
                    </button>
                </div>
            </div>

            {erro && (
                <div className="login-error" role="alert">
                    <svg viewBox="0 0 16 16" fill="currentColor" aria-hidden="true">
                        <path fillRule="evenodd" d="M8 15A7 7 0 1 0 8 1a7 7 0 0 0 0 14ZM8 4a.75.75 0 0 1 .75.75v3a.75.75 0 0 1-1.5 0v-3A.75.75 0 0 1 8 4Zm0 8a1 1 0 1 0 0-2 1 1 0 0 0 0 2Z" clipRule="evenodd" />
                    </svg>
                    <span>{erro}</span>
                </div>
            )}

            <button type="submit" className="login-submit">
                Entrar
            </button>
        </form>
    );
}

export default FormularioLogin;
