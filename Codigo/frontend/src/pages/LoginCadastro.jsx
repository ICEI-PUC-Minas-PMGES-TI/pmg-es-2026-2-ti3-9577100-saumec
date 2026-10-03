import { useState } from "react";

import FormularioLogin from "../components/Login/FormularioLogin";
import {
  logarUsuario,
} from "../services/solicitacoesApi";
import "../styles/loginCadastro.css";

function LoginCadastro({
  irParaRecuperarSenha,
  navegarAposLogin,
}) {
  const [dadosLogin, setDadosLogin] = useState({
    email: "",
    senha: "",
  });

  const [erroLogin, setErroLogin] = useState("");

  function atualizarCampoLogin(campo, valor) {
    setDadosLogin((anterior) => ({
      ...anterior,
      [campo]: valor,
    }));
  }

  async function entrarNoSistema(credenciais) {
    try {
      setErroLogin("");

      // Realiza o login na API
      const resposta = await logarUsuario(credenciais);

      // Salva o usuário logado e o token que a API pede nas próximas chamadas
      localStorage.setItem("usuario", JSON.stringify(resposta.usuario));
      localStorage.setItem("token", resposta.token);

      navegarAposLogin(resposta.usuario);

    } catch (erro) {
      if (erro.response?.status === 403) {
        setErroLogin("Usuário desativado.");
      } else {
        setErroLogin("E-mail ou senha inválidos.");
      }
    }
  }

  function submeterLogin() {
    entrarNoSistema(dadosLogin);
  }

  return (
    <section className="tela-login">
      <div className="cartoes-auth">
        <FormularioLogin
          dados={dadosLogin}
          erro={erroLogin}
          atualizarCampo={atualizarCampoLogin}
          submeter={submeterLogin}
          irParaRecuperarSenha={irParaRecuperarSenha}
        />
      </div>
    </section>
  );
}

export default LoginCadastro;