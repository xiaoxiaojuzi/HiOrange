import { Routes, Route, NavLink } from 'react-router-dom'
import SettingsPage from './pages/SettingsPage.jsx'
import EventsPage from './pages/EventsPage.jsx'
import AdvicePage from './pages/AdvicePage.jsx'
import './App.css'

function Nav() {
  return (
    <nav className="nav">
      <NavLink to="/settings" className={({ isActive }) => isActive ? 'active' : ''}>设置</NavLink>
      <NavLink to="/events" className={({ isActive }) => isActive ? 'active' : ''}>喂养记录</NavLink>
      <NavLink to="/advice" className={({ isActive }) => isActive ? 'active' : ''}>外出建议</NavLink>
    </nav>
  )
}

export default function App() {
  return (
    <>
      <Nav />
      <main className="main">
        <Routes>
          <Route path="/" element={<SettingsPage />} />
          <Route path="/settings" element={<SettingsPage />} />
          <Route path="/events" element={<EventsPage />} />
          <Route path="/advice" element={<AdvicePage />} />
        </Routes>
      </main>
    </>
  )
}
