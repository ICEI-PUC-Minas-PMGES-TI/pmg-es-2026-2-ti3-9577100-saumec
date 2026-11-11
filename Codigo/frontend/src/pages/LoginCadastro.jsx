import { useState } from "react";

import FormularioLogin from "../components/Login/FormularioLogin";
import {
  logarUsuario,
} from "../services/solicitacoesApi";
import imagemLogin from "../assets/img-login.jpg";
import "../styles/loginCadastro.css";
import logoSaumec from '../assets/logo-saumec.png';

const usuariosDesenvolvimento = [
  { perfil: "Administrador", email: "admin@empresa.com" },
  { perfil: "Funcionário", email: "joao@empresa.com" },
  { perfil: "Comprador", email: "maria@empresa.com" },
  { perfil: "Almoxarifado", email: "carlos@empresa.com" },
  { perfil: "Comercial", email: "ana@empresa.com" },
  { perfil: "Projetista", email: "pedro@empresa.com" },
  { perfil: "Gestor", email: "rafael@empresa.com" },
];

function LoginCadastro({ navegarAposLogin }) {
  const [dadosLogin, setDadosLogin] = useState({
    email: "",
    senha: "",
  });

  const [erroLogin, setErroLogin] = useState("");
  const [perfilDesenvolvimento, setPerfilDesenvolvimento] = useState("");

  function atualizarCampoLogin(campo, valor) {
    setDadosLogin((anterior) => ({
      ...anterior,
      [campo]: valor,
    }));
    setErroLogin("");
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
      if (!erro.response) {
        setErroLogin("Não foi possível conectar ao servidor. Tente novamente em instantes.");
      } else if (erro.response.status === 403) {
        setErroLogin("Usuário desativado. Procure o administrador.");
      } else if (erro.response.status === 401) {
        setErroLogin("E-mail ou senha inválidos.");
      } else {
        setErroLogin("Não foi possível entrar agora. Tente novamente.");
      }
    }
  }

  function submeterLogin() {
    entrarNoSistema(dadosLogin);
  }

  function entrarComoPerfilDesenvolvimento(evento) {
    const email = evento.target.value;
    setPerfilDesenvolvimento("");

    if (email) {
      entrarNoSistema({ email, senha: "123123" });
    }
  }

  return (
    <section className="login-page">
      <aside className="login-visual">
        <div className="login-visual-content">
          <div className="login-kicker">Envase e cervejaria</div>

          <div className="login-illustration" aria-hidden="true">
            <img src={imagemLogin} alt="" />
          </div>

          <div className="login-visual-copy">
            <h2>Excelência em máquinas para bebidas e cervejaria.</h2>
            <p>
              Eficiência para pequenas e grandes produções, com soluções para
              garrafas de vidro, PET, latas e barris de chopp.
            </p>
          </div>

          <footer className="login-visual-footer">
            <span>Desde 1998 inovando no mercado de envase.</span>
            <span>© 2026 SAUMEC</span>
          </footer>
        </div>
      </aside>

      <main className="login-main">
        <div className="login-content">
          <header className="login-brand">
            <div className="logo">
    <img src={logoSaumec} alt="SAUMEC" />
</div>
            <p>Acesso ao sistema</p>
          </header>

          <FormularioLogin
            dados={dadosLogin}
            erro={erroLogin}
            atualizarCampo={atualizarCampoLogin}
            submeter={submeterLogin}
          />

          {import.meta.env.DEV && (
            <div className="login-quick-access">
              <label htmlFor="login-perfil-desenvolvimento">
                Acesso rápido <span>· provisório em desenvolvimento</span>
              </label>
              <select
                id="login-perfil-desenvolvimento"
                value={perfilDesenvolvimento}
                onChange={entrarComoPerfilDesenvolvimento}
              >
                <option value="">Escolha um perfil para entrar</option>
                {usuariosDesenvolvimento.map(({ perfil, email }) => (
                  <option key={email} value={email}>
                    {perfil} — {email}
                  </option>
                ))}
              </select>
            </div>
          )}

          <p className="login-disclaimer">
            Acesso restrito a colaboradores autorizados.
          </p>
        </div>
      </main>
    </section>
  );
}

export default LoginCadastro;