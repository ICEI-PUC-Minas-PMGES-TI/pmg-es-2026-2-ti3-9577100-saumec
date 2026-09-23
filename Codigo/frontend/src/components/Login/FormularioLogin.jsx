function FormularioLogin({
    dados,
    erro,
    atualizarCampo,
    submeter,
    irParaCadastro,
    irParaRecuperarSenha,
}) {
    function aoAlterarCampo(evento) {
        const { name, value } = evento.target;
        atualizarCampo(name, value);
    }

    function aoSubmeter(evento) {
        evento.preventDefault();
        submeter();
    }

    return (
        <form className="cartao-auth" onSubmit={aoSubmeter}>

            <div className="cabecalho-login">
                <h1>SAUMEC</h1>
                <span>Acesso ao sistema</span>
            </div>

            <div className="campo-formulario">
                <label htmlFor="login-email">E-MAIL</label>
                <input
                    id="login-email"
                    name="email"
                    type="email"
                    value={dados.email}
                    onChange={aoAlterarCampo}
                    placeholder="joao.silva@empresa.com"
                    // required
                />
            </div>

            <div className="campo-formulario">
                <label htmlFor="login-senha">SENHA</label>
                <input
                    id="login-senha"
                    name="senha"
                    type="password"
                    value={dados.senha}
                    onChange={aoAlterarCampo}
                    placeholder="********"
                    // required
                />
            </div>

            {erro && (
                <span className="mensagem-erro">{erro}</span>
            )}

            <button type="submit" className="botao-primario">
                Entrar
            </button>

            <div className="links-auth">
                <button
                    type="button"
                    className="link-auth"
                    onClick={irParaRecuperarSenha}
                >
                    Esqueci minha senha
                </button>

                <button
                    type="button"
                    className="link-auth"
                    onClick={irParaCadastro}
                >
                    Criar conta
                </button>
            </div>

        </form>
    );
}

export default FormularioLogin;