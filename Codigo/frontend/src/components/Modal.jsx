import { useEffect, useId, useRef } from 'react';

function Modal({ titulo, subtitulo, fecharModal, children, className = '' }) {
    const dialogo = useRef(null);
    const tituloId = useId();
    const subtituloId = useId();

    useEffect(() => {
        const elemento = dialogo.current;
        const focoAnterior = document.activeElement;
        elemento.showModal();
        return () => {
            elemento.close();
            focoAnterior?.focus();
        };
    }, []);

    return (
        <dialog
            ref={dialogo}
            className={('modal-caixa modal-dialogo ' + className).trim()}
            aria-labelledby={tituloId}
            aria-describedby={subtitulo ? subtituloId : undefined}
            onCancel={(event) => {
                event.preventDefault();
                fecharModal();
            }}
            onClick={(event) => {
                if (event.target === event.currentTarget) fecharModal();
            }}
        >
            <div className="modal-topo">
                <div>
                    <h2 id={tituloId}>{titulo}</h2>
                    {subtitulo && <p id={subtituloId}>{subtitulo}</p>}
                </div>
                <button type="button" className="btn-fechar" aria-label="Fechar detalhes"
                    onClick={fecharModal}>
                    ×
                </button>
            </div>

            <div className="modal-corpo">{children}</div>
        </dialog>
    );
}

export default Modal;
