import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import Avtentikacija from './Avtentikacija.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <Avtentikacija>
      <App />
    </Avtentikacija>
  </StrictMode>,
)
