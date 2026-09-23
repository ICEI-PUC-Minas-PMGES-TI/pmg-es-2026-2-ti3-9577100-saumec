import { useRef, useState } from 'react';

import FormularioLogin from '../components/Login/FormularioLogin';
import FormularioCadastro from '../components/Login/FormularioCadastro';
import '../styles/loginCadastro.css';

function LoginCadastro({
    entrar,
    cadastrarUsuario,
    irParaRecuperarSenha,
    navegarComoFuncionario,
    navegarComoCompras,
}) {
    const [dadosLogin, setDadosLogin] = useState({
        email: '',
        senha: '',
    });

    const [dadosCadastro, setDadosCadastro] = useState({
        nomeCompleto: '',
        email: '',
        perfil: '',
        senha: '',
        confirmarSenha: '',
    });

    const [erroCadastro, setErroCadastro] = useState('');

    const cartaoCadastroRef = useRef(null);

    function rolarAteCadastro() {
        cartaoCadastroRef.current?.scrollIntoView({
            behavior: 'smooth',
        });
    }

    function atualizarCampoLogin(campo, valor) {
        setDadosLogin((anterior) => ({
            ...anterior,
            [campo]: valor,
        }));
    }

    function atualizarCampoCadastro(campo, valor) {
        setDadosCadastro((anterior) => ({
            ...anterior,
            [campo]: valor,
        }));
    }

    function submeterLogin() {
        entrar(dadosLogin);
    }

    function limparCadastro() {
        setDadosCadastro({
            nomeCompleto: '',
            email: '',
            perfil: '',
            senha: '',
            confirmarSenha: '',
        });

        setErroCadastro('');
    }

    function submeterCadastro() {
        if (dadosCadastro.senha !== dadosCadastro.confirmarSenha) {
            setErroCadastro('As senhas informadas não coincidem.');
            return;
        }

        setErroCadastro('');
        cadastrarUsuario(dadosCadastro);
        limparCadastro();
    }

    return (
        <section className="tela-login">

            <div className="cartoes-auth">

                <FormularioLogin
                    dados={dadosLogin}
                    atualizarCampo={atualizarCampoLogin}
                    submeter={submeterLogin}
                    irParaCadastro={rolarAteCadastro}
                    irParaRecuperarSenha={irParaRecuperarSenha}
                />

                <FormularioCadastro
                    referenciaCartao={cartaoCadastroRef}
                    dados={dadosCadastro}
                    erro={erroCadastro}
                    atualizarCampo={atualizarCampoCadastro}
                    submeter={submeterCadastro}
                    cancelar={limparCadastro}
                />

            </div>

            <div className="navegacao-fluxo">
                <span>Navegação do fluxo:</span>

                <button
                    type="button"
                    className="link-auth"
                    onClick={navegarComoFuncionario}
                >
                    Entrar como Funcionário
                </button>

                <button
                    type="button"
                    className="link-auth"
                    onClick={navegarComoCompras}
                >
                    Entrar como Compras
                </button>
            </div>

        </section>
    );
}

export default LoginCadastro;