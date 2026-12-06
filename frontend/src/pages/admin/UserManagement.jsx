
import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
    LayoutDashboard,
    Users,
    BriefcaseBusiness,
    Sprout,
    LogOut,
    Menu,
    X,
    UserRound,
    UserCheck,
    UserX,
    ShieldCheck,
    Search,
    RefreshCw,
    Eye,
    Power,
    ChevronDown,
    Mail,
    Phone,
    CalendarDays,
    Filter,
    AlertCircle,
    CheckCircle2,
    ArrowLeft,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import { useAuth } from '../../context/AuthContext'

const navigation = [
    {
        label: 'Overview',
        path: '/admin/dashboard',
        icon: LayoutDashboard,
    },
    {
        label: 'User Management',
        path: '/admin/users',
        icon: Users,
        active: true,
    },
    {
        label: 'Job Management',
        path: '/admin/jobs',
        icon: BriefcaseBusiness,
    },
]

const numberFormatter = new Intl.NumberFormat('en-IN')
const USERS_PER_PAGE = 8

function formatDate(value) {
    if (!value) return 'Not available'

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) return 'Not available'

    return date.toLocaleDateString('en-IN', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
    })
}

function getRoles(roles) {
    if (!Array.isArray(roles)) return []

    return roles.map((role) =>
        typeof role === 'string' ? role.replace('ROLE_', '') : String(role),
    )
}

function DashboardSidebar({ user, onLogout, mobileOpen, onClose }) {
    return (
        <>
            {mobileOpen && (
                <button
                    type="button"
                    aria-label="Close navigation"
                    onClick={onClose}
                    className="fixed inset-0 z-40 bg-[#102B1E]/50 lg:hidden"
                />
            )}

            <aside
                className={`fixed inset-y-0 left-0 z-50 flex w-[270px] flex-col border-r border-[#E6EDE4] bg-[#FFFDF5] transition-transform duration-300 lg:translate-x-0 ${
                    mobileOpen ? 'translate-x-0' : '-translate-x-full'
                }`}
            >
                <div className="flex h-[82px] items-center justify-between border-b border-[#E8EEE5] px-6">
                    <Link
                        to="/admin/dashboard"
                        onClick={onClose}
                        className="flex items-center gap-3"
                    >
                        <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-[#123D2B] text-white">
                            <Sprout size={25} />
                        </div>

                        <div>
                            <p className="font-display text-lg font-extrabold text-[#123D2B]">
                                Krushi Saheli
                            </p>
                            <p className="text-[10px] font-bold uppercase tracking-[0.17em] text-[#819083]">
                                Admin workspace
                            </p>
                        </div>
                    </Link>

                    <button
                        type="button"
                        onClick={onClose}
                        aria-label="Close sidebar"
                        className="rounded-lg p-2 text-[#607064] hover:bg-[#EDF4EA] lg:hidden"
                    >
                        <X size={20} />
                    </button>
                </div>

                <div className="px-5 pt-8">
                    <p className="mb-3 px-3 text-[10px] font-extrabold uppercase tracking-[0.18em] text-[#9AA59B]">
                        Workspace
                    </p>

                    <nav className="space-y-1.5">
                        {navigation.map((item) => {
                            const Icon = item.icon

                            return (
                                <Link
                                    key={item.path}
                                    to={item.path}
                                    onClick={onClose}
                                    className={`flex items-center gap-3 rounded-xl px-3.5 py-3 text-sm font-bold transition ${
                                        item.active
                                            ? 'bg-[#123D2B] text-white shadow-md'
                                            : 'text-[#5D6B60] hover:bg-[#EDF4EA] hover:text-[#123D2B]'
                                    }`}
                                >
                                    <Icon size={18} />
                                    {item.label}

                                    {item.active && (
                                        <span className="ml-auto h-1.5 w-1.5 rounded-full bg-[#A9D7A8]" />
                                    )}
                                </Link>
                            )
                        })}
                    </nav>
                </div>

                <div className="mx-5 mt-8 rounded-2xl border border-[#DCEBDD] bg-[#F0F7ED] p-4">
                    <div className="flex items-center gap-2 text-[#238B45]">
                        <ShieldCheck size={17} />
                        <span className="text-xs font-extrabold">
                            Platform administration
                        </span>
                    </div>

                    <p className="mt-2 text-xs leading-5 text-[#657468]">
                        Manage platform accounts and monitor community access.
                    </p>
                </div>

                <div className="mt-auto border-t border-[#E8EEE5] p-5">
                    <div className="flex items-center gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[#DCEBDD] text-[#123D2B]">
                            <UserRound size={19} />
                        </div>

                        <div className="min-w-0 flex-1">
                            <p className="truncate text-sm font-extrabold text-[#26332B]">
                                {user?.fullName || 'Administrator'}
                            </p>
                            <p className="truncate text-xs text-[#849087]">
                                {user?.email || 'Admin account'}
                            </p>
                        </div>
                    </div>

                    <button
                        type="button"
                        onClick={onLogout}
                        className="mt-4 flex w-full items-center gap-2 rounded-xl px-3 py-2.5 text-sm font-bold text-[#8A5147] hover:bg-[#FBEDEA]"
                    >
                        <LogOut size={17} />
                        Sign out
                    </button>
                </div>
            </aside>
        </>
    )
}

function RoleBadge({ role }) {
    const styles = {
        FARMER: 'bg-[#F1F3DF] text-[#77813C]',
        WORKER: 'bg-[#E9F1FA] text-[#4775A5]',
        ADMIN: 'bg-[#EEEAF8] text-[#7255A5]',
    }

    return (
        <span
            className={`inline-flex rounded-full px-2.5 py-1 text-[10px] font-extrabold tracking-wide ${
                styles[role] || 'bg-[#EDF1EA] text-[#657468]'
            }`}
        >
            {role}
        </span>
    )
}

function StatusBadge({ enabled }) {
    return (
        <span
            className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-bold ${
                enabled
                    ? 'bg-[#E5F5EC] text-[#238B45]'
                    : 'bg-[#FCEDE9] text-[#B96A55]'
            }`}
        >
            <span
                className={`h-1.5 w-1.5 rounded-full ${
                    enabled ? 'bg-[#238B45]' : 'bg-[#B96A55]'
                }`}
            />
            {enabled ? 'Active' : 'Inactive'}
        </span>
    )
}

function UserDetailsModal({ user, onClose }) {
    if (!user) return null

    const roles = getRoles(user.roles)

    return (
        <div
            className="fixed inset-0 z-[70] flex items-center justify-center bg-[#102B1E]/55 p-4 backdrop-blur-sm"
            onMouseDown={(event) => {
                if (event.target === event.currentTarget) onClose()
            }}
        >
            <section
                role="dialog"
                aria-modal="true"
                aria-labelledby="user-details-title"
                className="w-full max-w-lg overflow-hidden rounded-3xl bg-white shadow-2xl"
            >
                <div className="flex items-center justify-between bg-[#123D2B] px-6 py-5 text-white">
                    <div>
                        <p className="text-[10px] font-bold uppercase tracking-[0.18em] text-[#B8D7BC]">
                            Account information
                        </p>
                        <h2
                            id="user-details-title"
                            className="mt-1 font-display text-xl font-extrabold"
                        >
                            User details
                        </h2>
                    </div>

                    <button
                        type="button"
                        onClick={onClose}
                        aria-label="Close details"
                        className="rounded-xl p-2 hover:bg-white/10"
                    >
                        <X size={20} />
                    </button>
                </div>

                <div className="p-6">
                    <div className="flex items-center gap-4 border-b border-[#EDF1EA] pb-5">
                        <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                            <UserRound size={26} />
                        </div>

                        <div className="min-w-0">
                            <h3 className="truncate font-display text-lg font-extrabold text-[#123D2B]">
                                {user.fullName || 'Unnamed user'}
                            </h3>
                            <p className="mt-1 text-sm text-[#849087]">
                                User ID: {user.userId}
                            </p>
                        </div>
                    </div>

                    <div className="mt-5 space-y-4">
                        <div className="flex items-start gap-3">
                            <Mail size={18} className="mt-0.5 text-[#238B45]" />
                            <div>
                                <p className="text-xs font-semibold text-[#89948B]">
                                    Email address
                                </p>
                                <p className="mt-1 break-all text-sm font-bold text-[#26332B]">
                                    {user.email || 'Not available'}
                                </p>
                            </div>
                        </div>

                        <div className="flex items-start gap-3">
                            <Phone size={18} className="mt-0.5 text-[#238B45]" />
                            <div>
                                <p className="text-xs font-semibold text-[#89948B]">
                                    Phone number
                                </p>
                                <p className="mt-1 text-sm font-bold text-[#26332B]">
                                    {user.phoneNumber || 'Not available'}
                                </p>
                            </div>
                        </div>

                        <div className="flex items-start gap-3">
                            <ShieldCheck size={18} className="mt-0.5 text-[#238B45]" />
                            <div>
                                <p className="text-xs font-semibold text-[#89948B]">
                                    Roles
                                </p>
                                <div className="mt-2 flex flex-wrap gap-2">
                                    {roles.length > 0 ? (
                                        roles.map((role) => (
                                            <RoleBadge key={role} role={role} />
                                        ))
                                    ) : (
                                        <span className="text-sm text-[#849087]">
                                            Not available
                                        </span>
                                    )}
                                </div>
                            </div>
                        </div>

                        <div className="flex items-start gap-3">
                            <CalendarDays size={18} className="mt-0.5 text-[#238B45]" />
                            <div>
                                <p className="text-xs font-semibold text-[#89948B]">
                                    Account created
                                </p>
                                <p className="mt-1 text-sm font-bold text-[#26332B]">
                                    {formatDate(user.createdAt)}
                                </p>
                            </div>
                        </div>

                        <div className="flex items-center justify-between border-t border-[#EDF1EA] pt-4">
                            <span className="text-sm font-bold text-[#536156]">
                                Account status
                            </span>
                            <StatusBadge enabled={user.enabled} />
                        </div>
                    </div>

                    <button
                        type="button"
                        onClick={onClose}
                        className="mt-6 w-full rounded-xl bg-[#123D2B] px-4 py-3 text-sm font-bold text-white transition hover:bg-[#1A573C]"
                    >
                        Close details
                    </button>
                </div>
            </section>
        </div>
    )
}

export default function UserManagement() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const [users, setUsers] = useState([])
    const [loading, setLoading] = useState(true)
    const [refreshing, setRefreshing] = useState(false)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')
    const [search, setSearch] = useState('')
    const [roleFilter, setRoleFilter] = useState('ALL')
    const [statusFilter, setStatusFilter] = useState('ALL')
    const [mobileOpen, setMobileOpen] = useState(false)
    const [selectedUser, setSelectedUser] = useState(null)
    const [updatingUserId, setUpdatingUserId] = useState(null)

    // Pagination state
    const [currentPage, setCurrentPage] = useState(1)

    const fetchUsers = useCallback(async (isRefresh = false) => {
        if (isRefresh) {
            setRefreshing(true)
        } else {
            setLoading(true)
        }

        setError('')
        setSuccess('')

        try {
            const response = await apiClient.get('/admin/users')

            if (!Array.isArray(response.data)) {
                throw new Error('Unexpected user data received from the server.')
            }

            setUsers(response.data)
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.message ||
                'Unable to load users. Please try again.',
            )
        } finally {
            setLoading(false)
            setRefreshing(false)
        }
    }, [])

    useEffect(() => {
        fetchUsers()
    }, [fetchUsers])

    const filteredUsers = useMemo(() => {
        const searchValue = search.trim().toLowerCase()

        return users.filter((item) => {
            const roles = getRoles(item.roles)

            const matchesRole =
                roleFilter === 'ALL' || roles.includes(roleFilter)

            const matchesStatus =
                statusFilter === 'ALL' ||
                (statusFilter === 'ACTIVE' && item.enabled === true) ||
                (statusFilter === 'INACTIVE' && item.enabled === false)

            const searchableText = [
                item.fullName,
                item.email,
                item.phoneNumber,
                item.userId,
                ...roles,
            ]
                .filter(Boolean)
                .join(' ')
                .toLowerCase()

            const matchesSearch =
                !searchValue || searchableText.includes(searchValue)

            return matchesRole && matchesStatus && matchesSearch
        })
    }, [users, search, roleFilter, statusFilter])

    // Reset pagination whenever search or filters change.
    useEffect(() => {
        setCurrentPage(1)
    }, [search, roleFilter, statusFilter])

    const totalPages = Math.ceil(filteredUsers.length / USERS_PER_PAGE)

    const paginatedUsers = useMemo(() => {
        const startIndex = (currentPage - 1) * USERS_PER_PAGE

        return filteredUsers.slice(
            startIndex,
            startIndex + USERS_PER_PAGE,
        )
    }, [filteredUsers, currentPage])

    const statistics = useMemo(() => {
        return {
            total: users.length,
            active: users.filter((item) => item.enabled === true).length,
            inactive: users.filter((item) => item.enabled === false).length,
            farmers: users.filter((item) =>
                getRoles(item.roles).includes('FARMER'),
            ).length,
            workers: users.filter((item) =>
                getRoles(item.roles).includes('WORKER'),
            ).length,
        }
    }, [users])

    const handleLogout = () => {
        logout()
        navigate('/login', { replace: true })
    }

    const handleStatusChange = async (selectedUser) => {
        const roles = getRoles(selectedUser.roles)

        if (roles.includes('ADMIN')) {
            setError('Administrator accounts cannot be modified.')
            return
        }

        const nextEnabled = !selectedUser.enabled
        const action = nextEnabled ? 'activate' : 'deactivate'

        const confirmed = window.confirm(
            `Are you sure you want to ${action} ${selectedUser.fullName}'s account?`,
        )

        if (!confirmed) return

        setUpdatingUserId(selectedUser.userId)
        setError('')
        setSuccess('')

        try {
            await apiClient.patch(
                `/admin/users/${selectedUser.userId}/status`,
                { enabled: nextEnabled },
            )

            setUsers((currentUsers) =>
                currentUsers.map((item) =>
                    item.userId === selectedUser.userId
                        ? { ...item, enabled: nextEnabled }
                        : item,
                ),
            )

            setSuccess(
                `${selectedUser.fullName}'s account has been ${nextEnabled ? 'activated' : 'deactivated'}.`,
            )
        } catch (err) {
            setError(
                err.response?.data?.message ||
                `Unable to ${action} this account. Please try again.`,
            )
        } finally {
            setUpdatingUserId(null)
        }
    }

    const handleViewDetails = async (item) => {
        setError('')

        try {
            const response = await apiClient.get(
                `/admin/users/${item.userId}`,
            )

            setSelectedUser(response.data)
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to load user details. Please try again.',
            )
        }
    }

    const handleClearFilters = () => {
        setSearch('')
        setRoleFilter('ALL')
        setStatusFilter('ALL')
        setCurrentPage(1)
    }

    const firstUserNumber =
        filteredUsers.length === 0
            ? 0
            : (currentPage - 1) * USERS_PER_PAGE + 1

    const lastUserNumber = Math.min(
        currentPage * USERS_PER_PAGE,
        filteredUsers.length,
    )

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">
            <DashboardSidebar
                user={user}
                onLogout={handleLogout}
                mobileOpen={mobileOpen}
                onClose={() => setMobileOpen(false)}
            />

            <main className="min-h-screen lg:pl-[270px]">
                <header className="sticky top-0 z-30 border-b border-[#E5EDE4] bg-[#FFFDF5]/95 backdrop-blur-md">
                    <div className="flex min-h-[82px] items-center justify-between gap-4 px-5 sm:px-8 lg:px-10">
                        <div className="flex items-center gap-3">
                            <button
                                type="button"
                                onClick={() => setMobileOpen(true)}
                                aria-label="Open navigation"
                                className="rounded-xl border border-[#E1EAE0] bg-white p-2.5 text-[#123D2B] lg:hidden"
                            >
                                <Menu size={20} />
                            </button>

                            <div>
                                <p className="text-xs font-semibold text-[#849087]">
                                    Krushi Saheli / Workspace
                                </p>
                                <h1 className="mt-0.5 font-display text-xl font-extrabold text-[#123D2B] sm:text-2xl">
                                    User Management
                                </h1>
                            </div>
                        </div>

                        <div className="flex items-center gap-3">
                            <div className="hidden text-right sm:block">
                                <p className="text-sm font-extrabold text-[#26332B]">
                                    {user?.fullName || 'Administrator'}
                                </p>
                                <p className="text-[11px] font-semibold text-[#849087]">
                                    Platform Admin
                                </p>
                            </div>

                            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-[#DCEBDD] text-[#123D2B]">
                                <ShieldCheck size={20} />
                            </div>
                        </div>
                    </div>
                </header>

                <div className="mx-auto max-w-[1500px] px-5 py-7 sm:px-8 lg:px-10 lg:py-9">
                    <Link
                        to="/admin/dashboard"
                        className="mb-6 inline-flex items-center gap-2 text-sm font-bold text-[#64806A] transition hover:text-[#123D2B]"
                    >
                        <ArrowLeft size={17} />
                        Back to Admin Overview
                    </Link>

                    <section className="relative mb-8 overflow-hidden rounded-[26px] bg-[#123D2B] px-6 py-7 text-white shadow-[0_14px_35px_rgba(18,61,43,0.12)] sm:px-9 sm:py-9">
                        <div className="pointer-events-none absolute -right-12 -top-24 h-72 w-72 rounded-full border-[35px] border-white/[0.045]" />

                        <div className="relative flex flex-col justify-between gap-5 sm:flex-row sm:items-center">
                            <div className="max-w-2xl">
                                <div className="mb-3 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3 py-1.5 text-[11px] font-bold text-[#D6EBD5]">
                                    <Users size={14} />
                                    COMMUNITY MANAGEMENT
                                </div>

                                <h2 className="font-display text-2xl font-extrabold sm:text-3xl">
                                    Manage your community.
                                </h2>

                                <p className="mt-3 max-w-xl text-sm leading-6 text-[#D5E5D8] sm:text-base">
                                    Review registered farmers and workers, monitor account activity and manage platform access.
                                </p>
                            </div>

                            <button
                                type="button"
                                onClick={() => fetchUsers(true)}
                                disabled={loading || refreshing}
                                className="inline-flex shrink-0 items-center justify-center gap-2 self-start rounded-xl border border-white/20 bg-white/10 px-4 py-3 text-sm font-bold text-white transition hover:bg-white/20 disabled:opacity-60 sm:self-center"
                            >
                                <RefreshCw
                                    size={16}
                                    className={refreshing ? 'animate-spin' : ''}
                                />
                                {refreshing ? 'Refreshing...' : 'Refresh users'}
                            </button>
                        </div>
                    </section>

                    {error && (
                        <div className="mb-6 flex items-start gap-3 rounded-2xl border border-[#F0D2CA] bg-[#FFF3EF] p-4">
                            <AlertCircle size={19} className="mt-0.5 shrink-0 text-[#984C3E]" />
                            <div className="min-w-0 flex-1">
                                <p className="text-sm font-bold text-[#984C3E]">
                                    Something went wrong
                                </p>
                                <p className="mt-1 text-sm text-[#9A6258]">
                                    {error}
                                </p>
                            </div>
                            <button
                                type="button"
                                onClick={() => setError('')}
                                aria-label="Dismiss error"
                                className="text-[#984C3E] hover:opacity-70"
                            >
                                <X size={18} />
                            </button>
                        </div>
                    )}

                    {success && (
                        <div className="mb-6 flex items-start gap-3 rounded-2xl border border-[#CDE5D0] bg-[#EFF8EF] p-4">
                            <CheckCircle2 size={19} className="mt-0.5 shrink-0 text-[#238B45]" />
                            <p className="flex-1 text-sm font-semibold text-[#23643A]">
                                {success}
                            </p>
                            <button
                                type="button"
                                onClick={() => setSuccess('')}
                                aria-label="Dismiss success message"
                                className="text-[#238B45] hover:opacity-70"
                            >
                                <X size={18} />
                            </button>
                        </div>
                    )}

                    <section className="mb-8 grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
                        {[
                            {
                                title: 'Total Users',
                                value: statistics.total,
                                icon: Users,
                                style: 'bg-[#E8F5E9] text-[#238B45]',
                            },
                            {
                                title: 'Active Accounts',
                                value: statistics.active,
                                icon: UserCheck,
                                style: 'bg-[#E5F5EC] text-[#238B45]',
                            },
                            {
                                title: 'Inactive Accounts',
                                value: statistics.inactive,
                                icon: UserX,
                                style: 'bg-[#FCEDE9] text-[#B96A55]',
                            },
                            {
                                title: 'Farmers',
                                value: statistics.farmers,
                                icon: Sprout,
                                style: 'bg-[#F2F3DF] text-[#7B873C]',
                            },
                            {
                                title: 'Workers',
                                value: statistics.workers,
                                icon: UserRound,
                                style: 'bg-[#E9F1FA] text-[#4775A5]',
                            },
                        ].map((stat) => {
                            const Icon = stat.icon

                            return (
                                <article
                                    key={stat.title}
                                    className="rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-[0_3px_14px_rgba(18,61,43,0.035)]"
                                >
                                    <div className="flex items-center justify-between gap-3">
                                        <p className="text-xs font-bold text-[#77847A]">
                                            {stat.title}
                                        </p>
                                        <span className={`flex h-10 w-10 items-center justify-center rounded-xl ${stat.style}`}>
                                            <Icon size={19} />
                                        </span>
                                    </div>

                                    <p className="mt-3 font-display text-3xl font-extrabold text-[#123D2B]">
                                        {numberFormatter.format(stat.value)}
                                    </p>
                                </article>
                            )
                        })}
                    </section>

                    <section className="overflow-hidden rounded-2xl border border-[#E5EDE4] bg-white shadow-[0_3px_14px_rgba(18,61,43,0.035)]">
                        <div className="border-b border-[#EDF1EA] p-5 sm:p-6">
                            <div className="flex flex-col justify-between gap-4 lg:flex-row lg:items-center">
                                <div>
                                    <h2 className="font-display text-xl font-extrabold text-[#123D2B]">
                                        Registered accounts
                                    </h2>
                                    <p className="mt-1 text-sm text-[#849087]">
                                        Review and manage platform members.
                                    </p>
                                </div>

                                <div className="text-sm font-semibold text-[#77847A]">
                                    Showing {numberFormatter.format(filteredUsers.length)} of {numberFormatter.format(users.length)} users
                                </div>
                            </div>

                            <div className="mt-5 grid gap-3 md:grid-cols-[1fr_190px_190px]">
                                <div className="relative">
                                    <Search
                                        size={18}
                                        className="absolute left-3.5 top-1/2 -translate-y-1/2 text-[#96A197]"
                                    />
                                    <input
                                        type="text"
                                        value={search}
                                        onChange={(event) => setSearch(event.target.value)}
                                        placeholder="Search name, email, phone or ID..."
                                        className="w-full rounded-xl border border-[#E1EAE0] bg-[#FCFDFB] py-3 pl-10 pr-4 text-sm text-[#26332B] outline-none transition placeholder:text-[#A0AAA1] focus:border-[#7CB88A] focus:ring-2 focus:ring-[#238B45]/10"
                                    />
                                </div>

                                <div className="relative">
                                    <Filter
                                        size={16}
                                        className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-[#849087]"
                                    />
                                    <select
                                        value={roleFilter}
                                        onChange={(event) => setRoleFilter(event.target.value)}
                                        className="w-full appearance-none rounded-xl border border-[#E1EAE0] bg-[#FCFDFB] py-3 pl-10 pr-9 text-sm font-semibold text-[#536156] outline-none focus:border-[#7CB88A]"
                                    >
                                        <option value="ALL">All roles</option>
                                        <option value="FARMER">Farmers</option>
                                        <option value="WORKER">Workers</option>
                                        <option value="ADMIN">Administrators</option>
                                    </select>
                                    <ChevronDown
                                        size={16}
                                        className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-[#849087]"
                                    />
                                </div>

                                <div className="relative">
                                    <select
                                        value={statusFilter}
                                        onChange={(event) => setStatusFilter(event.target.value)}
                                        className="w-full appearance-none rounded-xl border border-[#E1EAE0] bg-[#FCFDFB] px-4 py-3 pr-9 text-sm font-semibold text-[#536156] outline-none focus:border-[#7CB88A]"
                                    >
                                        <option value="ALL">All statuses</option>
                                        <option value="ACTIVE">Active</option>
                                        <option value="INACTIVE">Inactive</option>
                                    </select>
                                    <ChevronDown
                                        size={16}
                                        className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-[#849087]"
                                    />
                                </div>
                            </div>
                        </div>

                        {loading ? (
                            <div className="space-y-3 p-6">
                                {Array.from({ length: 5 }).map((_, index) => (
                                    <div
                                        key={index}
                                        className="h-16 animate-pulse rounded-xl bg-[#F1F5EF]"
                                    />
                                ))}
                            </div>
                        ) : users.length === 0 && !error ? (
                            <div className="px-6 py-16 text-center">
                                <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-[#EFF7EE] text-[#238B45]">
                                    <Users size={26} />
                                </div>
                                <h3 className="mt-4 font-display text-lg font-extrabold text-[#123D2B]">
                                    No registered users yet
                                </h3>
                                <p className="mt-2 text-sm text-[#849087]">
                                    User accounts will appear here when available.
                                </p>
                            </div>
                        ) : filteredUsers.length === 0 ? (
                            <div className="px-6 py-16 text-center">
                                <Search size={28} className="mx-auto text-[#A0AAA1]" />
                                <h3 className="mt-3 font-display text-lg font-extrabold text-[#123D2B]">
                                    No matching users
                                </h3>
                                <p className="mt-2 text-sm text-[#849087]">
                                    Try changing your search or filters.
                                </p>
                                <button
                                    type="button"
                                    onClick={handleClearFilters}
                                    className="mt-4 text-sm font-bold text-[#238B45] hover:underline"
                                >
                                    Clear filters
                                </button>
                            </div>
                        ) : (
                            <>
                                <div className="overflow-x-auto">
                                    <table className="w-full min-w-[900px] text-left">
                                        <thead className="bg-[#F7FAF5]">
                                        <tr className="text-[10px] font-extrabold uppercase tracking-[0.12em] text-[#849087]">
                                            <th className="px-6 py-4">User</th>
                                            <th className="px-6 py-4">Contact</th>
                                            <th className="px-6 py-4">Role</th>
                                            <th className="px-6 py-4">Joined</th>
                                            <th className="px-6 py-4">Status</th>
                                            <th className="px-6 py-4 text-right">Actions</th>
                                        </tr>
                                        </thead>

                                        <tbody className="divide-y divide-[#EDF1EA]">
                                        {paginatedUsers.map((item) => {
                                            const roles = getRoles(item.roles)
                                            const isAdmin = roles.includes('ADMIN')
                                            const isUpdating =
                                                updatingUserId === item.userId

                                            return (
                                                <tr
                                                    key={item.userId}
                                                    className="transition hover:bg-[#FBFDF9]"
                                                >
                                                    <td className="px-6 py-4">
                                                        <div className="flex items-center gap-3">
                                                            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#E8F5E9] text-[#238B45]">
                                                                <UserRound size={18} />
                                                            </div>
                                                            <div className="min-w-0">
                                                                <p className="max-w-[190px] truncate text-sm font-extrabold text-[#26332B]">
                                                                    {item.fullName || 'Unnamed user'}
                                                                </p>
                                                                <p className="mt-1 text-xs text-[#89948B]">
                                                                    ID: {item.userId}
                                                                </p>
                                                            </div>
                                                        </div>
                                                    </td>

                                                    <td className="px-6 py-4">
                                                        <p className="max-w-[190px] truncate text-sm font-semibold text-[#536156]">
                                                            {item.email || 'No email'}
                                                        </p>
                                                        <p className="mt-1 text-xs text-[#89948B]">
                                                            {item.phoneNumber || 'No phone'}
                                                        </p>
                                                    </td>

                                                    <td className="px-6 py-4">
                                                        <div className="flex max-w-[170px] flex-wrap gap-1.5">
                                                            {roles.length > 0 ? (
                                                                roles.map((role) => (
                                                                    <RoleBadge
                                                                        key={role}
                                                                        role={role}
                                                                    />
                                                                ))
                                                            ) : (
                                                                <span className="text-xs text-[#89948B]">
                                                                        Not assigned
                                                                    </span>
                                                            )}
                                                        </div>
                                                    </td>

                                                    <td className="whitespace-nowrap px-6 py-4 text-sm font-medium text-[#68766C]">
                                                        {formatDate(item.createdAt)}
                                                    </td>

                                                    <td className="px-6 py-4">
                                                        <StatusBadge enabled={item.enabled} />
                                                    </td>

                                                    <td className="px-6 py-4">
                                                        <div className="flex items-center justify-end gap-2">
                                                            <button
                                                                type="button"
                                                                onClick={() => handleViewDetails(item)}
                                                                title="View details"
                                                                className="flex h-9 w-9 items-center justify-center rounded-lg border border-[#DCEBDD] text-[#238B45] transition hover:bg-[#EFF7EE]"
                                                            >
                                                                <Eye size={17} />
                                                            </button>

                                                            <button
                                                                type="button"
                                                                disabled={isAdmin || isUpdating}
                                                                onClick={() => handleStatusChange(item)}
                                                                title={
                                                                    isAdmin
                                                                        ? 'Admin accounts cannot be modified'
                                                                        : item.enabled
                                                                            ? 'Deactivate account'
                                                                            : 'Activate account'
                                                                }
                                                                className={`flex h-9 w-9 items-center justify-center rounded-lg border transition ${
                                                                    isAdmin
                                                                        ? 'cursor-not-allowed border-[#E8E8E8] text-[#B6BDB7]'
                                                                        : item.enabled
                                                                            ? 'border-[#F0D2CA] text-[#B96A55] hover:bg-[#FFF3EF]'
                                                                            : 'border-[#CDE5D0] text-[#238B45] hover:bg-[#EFF8EF]'
                                                                } disabled:opacity-60`}
                                                            >
                                                                {isUpdating ? (
                                                                    <RefreshCw size={16} className="animate-spin" />
                                                                ) : (
                                                                    <Power size={16} />
                                                                )}
                                                            </button>
                                                        </div>
                                                    </td>
                                                </tr>
                                            )
                                        })}
                                        </tbody>
                                    </table>
                                </div>

                                {/* Pagination controls */}
                                <div className="flex flex-col gap-4 border-t border-[#EDF1EA] px-6 py-4 sm:flex-row sm:items-center sm:justify-between">
                                    <div>
                                        <p className="text-xs font-semibold text-[#89948B]">
                                            Showing{' '}
                                            <span className="font-extrabold text-[#26332B]">
                                                {numberFormatter.format(firstUserNumber)}–{numberFormatter.format(lastUserNumber)}
                                            </span>{' '}
                                            of{' '}
                                            <span className="font-extrabold text-[#26332B]">
                                                {numberFormatter.format(filteredUsers.length)}
                                            </span>{' '}
                                            users
                                        </p>

                                        <p className="mt-1 text-[11px] text-[#A0AAA1]">
                                            Account management is restricted to authorized administrators. Admin accounts cannot be modified here.
                                        </p>
                                    </div>

                                    <div className="flex items-center justify-between gap-3 sm:justify-end">
                                        <button
                                            type="button"
                                            disabled={currentPage === 1}
                                            onClick={() =>
                                                setCurrentPage((page) => Math.max(1, page - 1))
                                            }
                                            className="rounded-lg border border-[#DCEBDD] px-4 py-2.5 text-sm font-bold text-[#123D2B] transition hover:bg-[#EFF7EE] disabled:cursor-not-allowed disabled:opacity-40"
                                        >
                                            Previous
                                        </button>

                                        <span className="whitespace-nowrap text-sm font-bold text-[#536156]">
                                            Page {currentPage} of {Math.max(totalPages, 1)}
                                        </span>

                                        <button
                                            type="button"
                                            disabled={currentPage >= totalPages}
                                            onClick={() =>
                                                setCurrentPage((page) =>
                                                    Math.min(totalPages, page + 1),
                                                )
                                            }
                                            className="rounded-lg border border-[#DCEBDD] px-4 py-2.5 text-sm font-bold text-[#123D2B] transition hover:bg-[#EFF7EE] disabled:cursor-not-allowed disabled:opacity-40"
                                        >
                                            Next
                                        </button>
                                    </div>
                                </div>
                            </>
                        )}
                    </section>

                    <footer className="mt-10 border-t border-[#E4ECE2] pt-5 text-center">
                        <p className="text-xs font-medium text-[#89948B]">
                            Krushi Saheli · Growing Together. Empowering Agriculture.
                        </p>
                    </footer>
                </div>
            </main>

            <UserDetailsModal
                user={selectedUser}
                onClose={() => setSelectedUser(null)}
            />
        </div>
    )
}
