import {NavLink,Route,Routes}from 'react-router-dom';
import OrderPage from './pages/OrderPage';
import DashboardPage from "./pages/DashboardPage";

function navClass({isActive}:{isActive:boolean}):string{
  return `rounded-lg px-4 py-2 text-sm font-medium transition ${
    isActive?'bg-brand text-white':'text-slate-600 hover:bg-slate-100'
  }`
}

export default function App() {
  return (
    <div className="min-h-screen">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-6 py-4">
          <div>
            <h1 className="text-lg font-bold">員工餐廳高併發訂餐平台</h1>
            <p className="text-xs text-slate-400">High-Concurrency Ordering &amp;Perfoermance Verification</p>
          </div>
          <nav className="flex gap-2">
            <NavLink to="/" className={navClass} end>
              訂餐
            </NavLink>
            <NavLink to="/dashboard" className={navClass}>
              效能儀錶板
            </NavLink>
          </nav>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-6 py-8">
        <Routes>
          <Route path="/" element={<OrderPage/>}/>
          <Route path="/dashboard" element={<DashboardPage/>}/>
        </Routes>
      </main>
    </div>
  );
}