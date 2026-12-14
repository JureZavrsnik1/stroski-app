import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import Zavihki from './Zavihki.jsx'
import Avtentikacija from './Avtentikacija.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <Avtentikacija>
      <Zavihki />
    </Avtentikacija>
  </StrictMode>,
)
