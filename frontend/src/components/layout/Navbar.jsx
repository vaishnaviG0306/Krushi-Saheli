
import { useState, useEffect } from 'react'
import {
    Link,
    NavLink,
    useLocation,
    useNavigate,
} from 'react-router-dom'

import {
    Menu,
    X,
    ArrowUpRight,
    LogOut,
    LayoutDashboard,
} from 'lucide-react'

import Logo from '../common/Logo'
import { useAuth } from '../../context/AuthContext'

const navigationLinks = [
    { name: 'Home', path: '/' },
    { name: 'Find Jobs', path: '/jobs' },
    { name: 'Find Workers', path: '/workers' },
    { name: 'How It Works', path: '/#how-it-works', hashLink: true },
    { name: 'About Us', path: '/about' },
]

export default function Navbar() {
    const [mobileMenuOpen, setMobileMenuOpen] = useState(false)

    const location = useLocation()
    const navigate = useNavigate()

    const { user, isAuthenticated, logout } = useAuth()

    const closeMobileMenu = () => {
        setMobileMenuOpen(false)
    }

    const handleLogout = () => {
        logout()
        closeMobileMenu()
        navigate('/', { replace: true })
    }

    const handleNavigation = (event, item) => {
        if (!item.hashLink) {
            closeMobileMenu()
            return
        }

        event.preventDefault()
        closeMobileMenu()

        if (location.pathname !== '/') {
            navigate('/')

            setTimeout(() => {
                document.getElementById('how-it-works')?.scrollIntoView({
                    behavior: 'smooth',
                })
            }, 100)
        } else {
            document.getElementById('how-it-works')?.scrollIntoView({
                behavior: 'smooth',
            })
        }
    }

    useEffect(() => {
        if (location.pathname === '/' && location.hash === '#how-it-works') {
            setTimeout(() => {
                document.getElementById('how-it-works')?.scrollIntoView({
                    behavior: 'smooth',
                })
            }, 100)
        }
    }, [location.pathname, location.hash])

    const dashboardPath = user?.roles?.includes('ROLE_FARMER') ||
    user?.roles?.includes('FARMER')
        ? '/farmer/dashboard'
        : user?.roles?.includes('ROLE_WORKER') ||
        user?.roles?.includes('WORKER')
            ? '/worker/dashboard'
            : '/admin/dashboard'

    const displayName = user?.fullName?.split(' ')[0] || 'Account'

    return (
        <header className="sticky top-0 z-50 w-full border-b border-[#E8EFE7] bg-white/95 backdrop-blur-xl">
            <nav className="mx-auto flex h-20 max-w-[1440px] items-center justify-between px-5 sm:px-8 lg:px-12">

                <Logo />

                {/* Desktop Navigation */}
                <div className="hidden items-center gap-8 lg:flex">
                    {navigationLinks.map((item) =>
                        item.hashLink ? (
                            <a
                                key={item.name}
                                href={item.path}
                                onClick={(event) => handleNavigation(event, item)}
                                className="py-2 text-sm font-semibold text-[#526157] transition-colors hover:text-[#238B45]"
                            >
                                {item.name}
                            </a>
                        ) : (
                            <NavLink
                                key={item.name}
                                to={item.path}
                                className={({ isActive }) =>
                                    `relative py-2 text-sm font-semibold transition-colors duration-200 ${
                                        isActive
                                            ? 'text-[#238B45]'
                                            : 'text-[#526157] hover:text-[#238B45]'
                                    }`
                                }
                            >
                                {item.name}
                            </NavLink>
                        ),
                    )}
                </div>

                {/* Desktop Account Actions */}
                <div className="hidden items-center gap-3 lg:flex">
                    {isAuthenticated ? (
                        <>
                            <span className="text-sm font-semibold text-[#526157]">
                                Welcome, {displayName}
                            </span>

                            <Link
                                to={dashboardPath}
                                className="inline-flex items-center gap-2 rounded-xl border border-[#DCE8DC] px-4 py-3 text-sm font-bold text-[#123D2B] transition-colors hover:bg-[#F0F7F0]"
                            >
                                <LayoutDashboard size={17} />
                                Dashboard
                            </Link>

                            <button
                                type="button"
                                onClick={handleLogout}
                                className="inline-flex items-center gap-2 rounded-xl bg-[#123D2B] px-4 py-3 text-sm font-bold text-white transition-colors hover:bg-[#238B45]"
                            >
                                <LogOut size={17} />
                                Logout
                            </button>
                        </>
                    ) : (
                        <>
                            <Link
                                to="/login"
                                className="rounded-xl px-5 py-3 text-sm font-bold text-[#123D2B] transition-colors hover:bg-[#F0F7F0]"
                            >
                                Login
                            </Link>

                            <Link
                                to="/register"
                                className="group inline-flex items-center gap-2 rounded-xl bg-[#238B45] px-5 py-3 text-sm font-bold text-white shadow-lg shadow-[#238B45]/15 transition-all duration-300 hover:-translate-y-0.5 hover:bg-[#123D2B] hover:shadow-xl"
                            >
                                Get Started
                                <ArrowUpRight
                                    size={17}
                                    className="transition-transform group-hover:translate-x-0.5 group-hover:-translate-y-0.5"
                                />
                            </Link>
                        </>
                    )}
                </div>

                {/* Mobile Menu Button */}
                <button
                    type="button"
                    onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
                    aria-label={mobileMenuOpen ? 'Close menu' : 'Open menu'}
                    aria-expanded={mobileMenuOpen}
                    className="flex h-11 w-11 items-center justify-center rounded-xl border border-[#E5EDE5] text-[#123D2B] transition-colors hover:bg-[#E8F5E9] lg:hidden"
                >
                    {mobileMenuOpen ? <X size={23} /> : <Menu size={23} />}
                </button>
            </nav>

            {/* Mobile Navigation */}
            {mobileMenuOpen && (
                <div className="border-t border-[#E8EFE7] bg-white px-5 pb-6 pt-4 shadow-xl lg:hidden">
                    <div className="flex flex-col gap-1">
                        {navigationLinks.map((item) =>
                            item.hashLink ? (
                                <a
                                    key={item.name}
                                    href={item.path}
                                    onClick={(event) => handleNavigation(event, item)}
                                    className="rounded-xl px-4 py-3 text-sm font-semibold text-[#526157] transition-colors hover:bg-[#F5FAF4] hover:text-[#238B45]"
                                >
                                    {item.name}
                                </a>
                            ) : (
                                <NavLink
                                    key={item.name}
                                    to={item.path}
                                    onClick={closeMobileMenu}
                                    className={({ isActive }) =>
                                        `rounded-xl px-4 py-3 text-sm font-semibold transition-colors ${
                                            isActive
                                                ? 'bg-[#E8F5E9] text-[#238B45]'
                                                : 'text-[#526157] hover:bg-[#F5FAF4] hover:text-[#238B45]'
                                        }`
                                    }
                                >
                                    {item.name}
                                </NavLink>
                            ),
                        )}
                    </div>

                    <div className="mt-5">
                        {isAuthenticated ? (
                            <div className="flex flex-col gap-3">
                                <p className="px-2 text-sm font-semibold text-[#526157]">
                                    Welcome, {displayName}
                                </p>

                                <Link
                                    to={dashboardPath}
                                    onClick={closeMobileMenu}
                                    className="flex items-center justify-center gap-2 rounded-xl border border-[#DCE8DC] px-4 py-3 text-sm font-bold text-[#123D2B]"
                                >
                                    <LayoutDashboard size={17} />
                                    Dashboard
                                </Link>

                                <button
                                    type="button"
                                    onClick={handleLogout}
                                    className="flex items-center justify-center gap-2 rounded-xl bg-[#123D2B] px-4 py-3 text-sm font-bold text-white"
                                >
                                    <LogOut size={17} />
                                    Logout
                                </button>
                            </div>
                        ) : (
                            <div className="grid grid-cols-2 gap-3">
                                <Link
                                    to="/login"
                                    onClick={closeMobileMenu}
                                    className="flex items-center justify-center rounded-xl border border-[#DCE8DC] px-4 py-3 text-sm font-bold text-[#123D2B]"
                                >
                                    Login
                                </Link>

                                <Link
                                    to="/register"
                                    onClick={closeMobileMenu}
                                    className="flex items-center justify-center gap-1 rounded-xl bg-[#238B45] px-4 py-3 text-sm font-bold text-white"
                                >
                                    Get Started
                                    <ArrowUpRight size={16} />
                                </Link>
                            </div>
                        )}
                    </div>
                </div>
            )}
        </header>
    )
}
