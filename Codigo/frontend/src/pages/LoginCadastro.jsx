import { useRef, useState } from "react";

import FormularioLogin from "../components/Login/FormularioLogin";
import FormularioCadastro from "../components/Login/FormularioCadastro";
import {
  logarUsuario,
  cadastrarUsuario as cadastrarUsuarioApi,
} from "../services/solicitacoesApi";
import "../styles/loginCadastro.css";

function LoginCadastro({
  irParaRecuperarSenha,
  navegarComoFuncionario,
  navegarComoCompras,
}) {
  const [dadosLogin, setDadosLogin] = useState({
    email: "",
    senha: "",
  });

  const [dadosCadastro, setDadosCadastro] = useState({
    nome: "",
    email: "",
    grupo: "",
    senha: "",
    confirmarSenha: "",
  });

  const [erroLogin, setErroLogin] = useState("");
  const [erroCadastro, setErroCadastro] = useState("");
  const [sucessoCadastro, setSucessoCadastro] = useState("");

  const cartaoCadastroRef = useRef(null);

  function rolarAteCadastro() {
    cartaoCadastroRef.current?.scrollIntoView({
      behavior: "smooth",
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

  async function submeterLogin() {
    try {
      setErroLogin("");
      
      // Realiza o login na API
      const usuarioLogado = await logarUsuario(dadosLogin);

      // Salva o usuário logado
      localStorage.setItem("usuario", JSON.stringify(usuarioLogado));

      // MANDA DIRETO PARA A TELA DE PAINEL
      navegarComoFuncionario();

    } catch (erro) {
      console.error(erro);
      setErroLogin("E-mail ou senha inválidos.");
    }
  }

  function limparCadastro() {
    setDadosCadastro({
      nome: "",
      email: "",
      grupo: "",
      senha: "",
      confirmarSenha: "",
    });
  }

  async function submeterCadastro() {
    if (dadosCadastro.senha !== dadosCadastro.confirmarSenha) {
      setErroCadastro("As senhas informadas não coincidem.");
      return;
    }

    try {
      setErroCadastro("");
      setSucessoCadastro("");

      const usuario = {
        nome: dadosCadastro.nome,
        email: dadosCadastro.email,
        senha: dadosCadastro.senha,
        grupo: {
          id: Number(dadosCadastro.grupo),
        },
      };

      await cadastrarUsuarioApi(usuario);

      setSucessoCadastro(
        "Cadastro realizado! Faça login para continuar."
      );

      limparCadastro();

    } catch (erro) {
      console.error(erro);

      if (erro.response?.status === 409) {
        setErroCadastro("Este e-mail já está cadastrado.");
      } else {
        setErroCadastro(
          "Não foi possível concluir o cadastro. Tente novamente."
        );
      }
    }
  }

  function cancelarCadastro() {
    limparCadastro();
    setErroCadastro("");
    setSucessoCadastro("");
  }

  return (
    <section className="tela-login">
      <div className="cartoes-auth">
        <FormularioLogin
          dados={dadosLogin}
          erro={erroLogin}
          atualizarCampo={atualizarCampoLogin}
          submeter={submeterLogin}
          irParaCadastro={rolarAteCadastro}
          irParaRecuperarSenha={irParaRecuperarSenha}
        />

        <FormularioCadastro
          referenciaCartao={cartaoCadastroRef}
          dados={dadosCadastro}
          erro={erroCadastro}
          sucesso={sucessoCadastro}
          atualizarCampo={atualizarCampoCadastro}
          submeter={submeterCadastro}
          cancelar={cancelarCadastro}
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