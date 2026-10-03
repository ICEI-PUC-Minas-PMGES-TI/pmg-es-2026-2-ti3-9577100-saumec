// function FormularioCadastro({
//     referenciaCartao,
//     dados,
//     grupos,
//     erro,
//     sucesso,
//     atualizarCampo,
//     submeter,
//     cancelar,
// }) {
//     function aoAlterarCampo(evento) {
//         const { name, value } = evento.target;
//         atualizarCampo(name, value);
//     }

//     function aoSubmeter(evento) {
//         evento.preventDefault();
//         submeter();
//     }

//     return (
//         <form
//             className="cartao-auth"
//             onSubmit={aoSubmeter}
//             ref={referenciaCartao}
//         >

//             <div className="cabecalho-cadastro">
//                 <h2>CADASTRO DE USUÁRIO</h2>
//             </div>

//             <div className="campo-formulario">
//                 <label htmlFor="cadastro-nome">NOME COMPLETO</label>

//                 <input
//                     id="cadastro-nome"
//                     name="nome"
//                     type="text"
//                     value={dados.nome}
//                     onChange={aoAlterarCampo}
//                     placeholder="Maria Souza"
//                     required
//                 />
//             </div>

//             <div className="campo-formulario">
//                 <label htmlFor="cadastro-email">E-MAIL</label>

//                 <input
//                     id="cadastro-email"
//                     name="email"
//                     type="email"
//                     value={dados.email}
//                     onChange={aoAlterarCampo}
//                     placeholder="maria.souza@empresa.com"
//                     required
//                 />
//             </div>

//             <div className="campo-formulario">
//                 <label htmlFor="cadastro-grupo">GRUPO / SETOR</label>

//                 <select
//                     id="cadastro-grupo"
//                     name="grupo"
//                     value={dados.grupo}
//                     onChange={aoAlterarCampo}
//                     required
//                 >
//                     <option value="">
//                         Selecione um grupo
//                     </option>

//                     {grupos.map((grupo) => (
//                         <option
//                             key={grupo.id}
//                             value={grupo.id}
//                         >
//                             {grupo.nome}
//                         </option>
//                     ))}
//                 </select>
//             </div>

//             <div className="linha-formulario">

//                 <div className="campo-formulario">
//                     <label htmlFor="cadastro-senha">
//                         SENHA
//                     </label>

//                     <input
//                         id="cadastro-senha"
//                         name="senha"
//                         type="password"
//                         value={dados.senha}
//                         onChange={aoAlterarCampo}
//                         placeholder="********"
//                         required
//                     />
//                 </div>

//                 <div className="campo-formulario">
//                     <label htmlFor="cadastro-confirmar-senha">
//                         CONFIRMAR SENHA
//                     </label>

//                     <input
//                         id="cadastro-confirmar-senha"
//                         name="confirmarSenha"
//                         type="password"
//                         value={dados.confirmarSenha}
//                         onChange={aoAlterarCampo}
//                         placeholder="********"
//                         required
//                     />
//                 </div>

//             </div>

//             {erro && (
//                 <span className="mensagem-erro">
//                     {erro}
//                 </span>
//             )}

//             {sucesso && (
//                 <span className="mensagem-sucesso">
//                     {sucesso}
//                 </span>
//             )}

//             <div className="acoes-cadastro">

//                 <button
//                     type="button"
//                     className="botao-secundario"
//                     onClick={cancelar}
//                 >
//                     Cancelar
//                 </button>

//                 <button
//                     type="submit"
//                     className="botao-primario botao-cadastrar"
//                 >
//                     Cadastrar
//                 </button>

//             </div>

//         </form>
//     );
// }

// export default FormularioCadastro;