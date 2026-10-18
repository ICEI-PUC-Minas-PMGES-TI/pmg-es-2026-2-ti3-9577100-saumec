
function Modal({ titulo, subtitulo, fecharModal, children, className = '' }) {
    return (
        <div className="modal-fundo" onClick={fecharModal}>

            { }
            <div
                className={`modal-caixa ${className}`.trim()}
                onClick={(event) => event.stopPropagation()}
            >

                <div className="modal-topo">

                    <div>
                        <h2>{titulo}</h2>

                        {subtitulo && <p>{subtitulo}</p>}
                    </div>

                    <button
                        type="button"
                        className="btn-fechar"
                        onClick={fecharModal}
                    >
                        ×
                    </button>

                </div>

                <div className="modal-corpo">
                    {children}
                </div>

            </div>

        </div>
    );
}

export default Modal;
