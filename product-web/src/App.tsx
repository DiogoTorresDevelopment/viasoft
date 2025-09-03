import { Link, NavLink, Outlet } from 'react-router-dom'

export default function App() {
  const navLink = ({ isActive }: { isActive: boolean }) =>
    `px-3 py-2 rounded ${isActive ? 'bg-gray-900 text-white' : 'text-gray-700 hover:bg-gray-200'}`
  return (
    <div className="min-h-dvh bg-gray-50">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-6xl px-4 py-4 flex items-center gap-6">
          <Link to="/" className="font-semibold text-lg">Product API</Link>
          <nav className="flex gap-2">
            <NavLink to="/" className={navLink} end>Produtos</NavLink>
            <NavLink to="/categories" className={navLink}>Categorias</NavLink>
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-6">
        <Outlet />
      </main>
    </div>
  )
}
