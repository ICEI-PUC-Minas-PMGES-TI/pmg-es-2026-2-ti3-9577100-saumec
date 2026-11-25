import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import './styles/layout.css'
import './styles/componentes.css'
import './styles/modal.css'
import './styles/painelSolicitacoes.css'
import './styles/solicitacaoMaterial.css'
import './styles/impressao.css'
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
    <StrictMode>
        <App />
    </StrictMode>,
)
