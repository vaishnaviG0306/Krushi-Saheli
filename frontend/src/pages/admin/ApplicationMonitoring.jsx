
import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
    LayoutDashboard,
    Users,
    BriefcaseBusiness,
    ClipboardList,
    Sprout,
    LogOut,
    Menu,
    X,
    Search,
    RefreshCw,
    Eye,
    CalendarDays,
    UserRound,
    ShieldCheck,
    AlertCircle,
    CheckCircle2,
    Clock,
    XCircle,
    Hourglass,
    Filter,
    FileText,
    ChevronRight,
    ChevronLeft,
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
    },
    {
        label: 'Job Management',
        path: '/admin/jobs',
        icon: BriefcaseBusiness,
    },
    {
        label: 'Application Monitoring',
        path: '/admin/applications',
        icon: ClipboardList,
    },
]

const statuses = [
    'ALL',
    'PENDING',
    'ACCEPTED',
    'REJECTED',
    'WITHDRAWN',
]

const numberFormat = new Intl.NumberFormat('en-IN')
const APPLICATIONS_PER_PAGE = 8

const formatDateTime = (value) => {
    if (!value) return 'Not available'

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) return 'Not available'

    return date.toLocaleString('en-IN', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
    })
}

const formatStatus = (status) => {
    if (!status) return 'Unknown'

    return status.charAt(0) + status.slice(1).toLowerCase()
}

const statusStyles = {
    PENDING: 'bg-amber-50 text-amber-700 border-amber-200',
    ACCEPTED: 'bg-green-50 text-green-700 border-green-200',
    REJECTED: 'bg-red-50 text-red-700 border-red-200',
    WITHDRAWN: 'bg-gray-100 text-gray-600 border-gray-200',
}

function StatusBadge({ status }) {
    return (
        <span
            className={`inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold ${
                statusStyles[status] ||
                'bg-gray-100 text-gray-600 border-gray-200'
            }`}
        >
            {formatStatus(status)}
        </span>
    )
}

function Sidebar({ mobileOpen, setMobileOpen, user, onLogout }) {
    return (
        <>
            {mobileOpen && (
                <button
                    type="button"
                    aria-label="Close navigation"
                    onClick={() => setMobileOpen(false)}
                    className="fixed inset-0 z-40 bg-black/40 lg:hidden"
                />
            )}

            <aside
                className={`fixed inset-y-0 left-0 z-50 flex w-[270px] flex-col border-r border-[#E7EDE5] bg-[#FFFDF5] transition-transform duration-300 lg:translate-x-0 ${
                    mobileOpen ? 'translate-x-0' : '-translate-x-full'
                }`}
            >
                <div className="flex h-20 items-center justify-between border-b border-[#E7EDE5] px-6">
                    <Link
                        to="/admin/dashboard"
                        className="flex items-center gap-3"
                    >
                        <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#123D2B] text-white">
                            <Sprout size={22} />
                        </div>

                        <div>
                            <p className="text-lg font-extrabold tracking-tight text-[#123D2B]">
                                Krushi Saheli
                            </p>
                            <p className="text-[10px] font-semibold uppercase tracking-[0.18em] text-[#8D6E45]">
                                Admin workspace
                            </p>
                        </div>
                    </Link>

                    <button
                        type="button"
                        onClick={() => setMobileOpen(false)}
                        aria-label="Close sidebar"
                        className="rounded-lg p-2 text-gray-500 hover:bg-[#E8F5E9] lg:hidden"
                    >
                        <X size={20} />
                    </button>
                </div>

                <div className="px-5 pb-3 pt-7">
                    <p className="px-3 text-[10px] font-bold uppercase tracking-[0.18em] text-gray-400">
                        Workspace
                    </p>
                </div>

                <nav className="flex-1 space-y-1 px-4">
                    {navigation.map((item) => {
                        const Icon = item.icon
                        const active =
                            item.path === '/admin/applications'

                        return (
                            <Link
                                key={item.path}
                                to={item.path}
                                onClick={() => setMobileOpen(false)}
                                className={`flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-semibold transition ${
                                    active
                                        ? 'bg-[#123D2B] text-white shadow-sm'
                                        : 'text-[#536357] hover:bg-[#E8F5E9] hover:text-[#123D2B]'
                                }`}
                            >
                                <Icon size={18} />
                                <span>{item.label}</span>

                                {active && (
                                    <ChevronRight
                                        size={16}
                                        className="ml-auto"
                                    />
                                )}
                            </Link>
                        )
                    })}
                </nav>

                <div className="border-t border-[#E7EDE5] p-4">
                    <div className="mb-3 flex items-center gap-3 rounded-xl bg-[#F5FAF4] p-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[#DCEBDD] text-[#123D2B]">
                            <ShieldCheck size={20} />
                        </div>

                        <div className="min-w-0">
                            <p className="truncate text-sm font-bold text-[#26332B]">
                                {user?.fullName || 'Administrator'}
                            </p>
                            <p className="text-xs text-gray-500">
                                Platform Admin
                            </p>
                        </div>
                    </div>

                    <button
                        type="button"
                        onClick={onLogout}
                        className="flex w-full items-center gap-3 rounded-xl px-4 py-3 text-sm font-semibold text-red-600 transition hover:bg-red-50"
                    >
                        <LogOut size={18} />
                        Sign out
                    </button>
                </div>
            </aside>
        </>
    )
}

function StatCard({ title, value, description, icon: Icon, color }) {
    return (
        <div className="rounded-2xl border border-[#E8EEE5] bg-white p-5 shadow-sm">
            <div className="flex items-start justify-between gap-3">
                <div>
                    <p className="text-sm font-medium text-gray-500">
                        {title}
                    </p>

                    <p className="mt-3 text-3xl font-extrabold tracking-tight text-[#26332B]">
                        {numberFormat.format(value)}
                    </p>

                    <p className="mt-1 text-xs text-gray-500">
                        {description}
                    </p>
                </div>

                <div
                    className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-xl ${color}`}
                >
                    <Icon size={21} />
                </div>
            </div>
        </div>
    )
}

function ApplicationDetailsModal({
                                     application,
                                     loading,
                                     onClose,
                                 }) {
    if (!application && !loading) return null

    return (
        <div
            className="fixed inset-0 z-[70] flex items-center justify-center bg-black/50 p-4"
            onMouseDown={(event) => {
                if (event.target === event.currentTarget) onClose()
            }}
        >
            <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-2xl bg-white shadow-2xl">
                <div className="sticky top-0 flex items-center justify-between border-b border-gray-100 bg-white px-6 py-5">
                    <div>
                        <p className="text-xs font-semibold uppercase tracking-wider text-[#8D6E45]">
                            Application details
                        </p>
                        <h2 className="mt-1 text-xl font-bold text-[#123D2B]">
                            Application #{application?.applicationId || ''}
                        </h2>
                    </div>

                    <button
                        type="button"
                        onClick={onClose}
                        aria-label="Close application details"
                        className="rounded-lg p-2 text-gray-500 hover:bg-gray-100"
                    >
                        <X size={20} />
                    </button>
                </div>

                {loading ? (
                    <div className="flex items-center justify-center gap-3 px-6 py-16 text-sm text-gray-500">
                        <RefreshCw size={18} className="animate-spin" />
                        Loading application details...
                    </div>
                ) : application ? (
                    <div className="space-y-6 p-6">
                        <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl bg-[#F5FAF4] p-4">
                            <div>
                                <p className="text-xs text-gray-500">
                                    Current application status
                                </p>
                                <div className="mt-2">
                                    <StatusBadge status={application.status} />
                                </div>
                            </div>

                            <div className="text-right">
                                <p className="text-xs text-gray-500">
                                    Job ID
                                </p>
                                <p className="mt-1 font-bold text-[#123D2B]">
                                    #{application.jobId}
                                </p>
                            </div>
                        </div>

                        <section>
                            <h3 className="mb-3 flex items-center gap-2 font-bold text-[#123D2B]">
                                <BriefcaseBusiness size={18} />
                                Job information
                            </h3>

                            <div className="grid gap-4 rounded-xl border border-gray-100 p-4 sm:grid-cols-2">
                                <DetailItem
                                    label="Job title"
                                    value={application.jobTitle}
                                />
                                <DetailItem
                                    label="Job ID"
                                    value={`#${application.jobId}`}
                                />
                            </div>
                        </section>

                        <section>
                            <h3 className="mb-3 flex items-center gap-2 font-bold text-[#123D2B]">
                                <Users size={18} />
                                Farmer information
                            </h3>

                            <div className="grid gap-4 rounded-xl border border-gray-100 p-4 sm:grid-cols-2">
                                <DetailItem
                                    label="Farmer name"
                                    value={application.farmerName}
                                />
                                <DetailItem
                                    label="Farmer ID"
                                    value={`#${application.farmerId}`}
                                />
                            </div>
                        </section>

                        <section>
                            <h3 className="mb-3 flex items-center gap-2 font-bold text-[#123D2B]">
                                <UserRound size={18} />
                                Worker information
                            </h3>

                            <div className="grid gap-4 rounded-xl border border-gray-100 p-4 sm:grid-cols-2">
                                <DetailItem
                                    label="Worker name"
                                    value={application.workerName}
                                />
                                <DetailItem
                                    label="Worker ID"
                                    value={`#${application.workerId}`}
                                />
                            </div>
                        </section>

                        <section>
                            <h3 className="mb-3 flex items-center gap-2 font-bold text-[#123D2B]">
                                <FileText size={18} />
                                Cover message
                            </h3>

                            <div className="rounded-xl border border-gray-100 bg-[#FAFCF9] p-4 text-sm leading-7 text-gray-600">
                                {application.coverMessage ||
                                    'No cover message was provided.'}
                            </div>
                        </section>

                        <section>
                            <h3 className="mb-3 flex items-center gap-2 font-bold text-[#123D2B]">
                                <CalendarDays size={18} />
                                Application timeline
                            </h3>

                            <div className="grid gap-4 rounded-xl border border-gray-100 p-4 sm:grid-cols-2">
                                <DetailItem
                                    label="Applied at"
                                    value={formatDateTime(application.appliedAt)}
                                />
                                <DetailItem
                                    label="Last updated"
                                    value={formatDateTime(application.updatedAt)}
                                />
                            </div>
                        </section>
                    </div>
                ) : null}

                <div className="border-t border-gray-100 px-6 py-4 text-right">
                    <button
                        type="button"
                        onClick={onClose}
                        className="rounded-xl bg-[#123D2B] px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-[#1B563C]"
                    >
                        Close
                    </button>
                </div>
            </div>
        </div>
    )
}

function DetailItem({ label, value }) {
    return (
        <div className="min-w-0">
            <p className="text-xs font-medium text-gray-400">{label}</p>
            <p className="mt-1 break-words text-sm font-semibold text-[#26332B]">
                {value || 'Not available'}
            </p>
        </div>
    )
}

export default function ApplicationMonitoring() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const [applications, setApplications] = useState([])
    const [loading, setLoading] = useState(true)
    const [refreshing, setRefreshing] = useState(false)
    const [error, setError] = useState('')
    const [search, setSearch] = useState('')
    const [statusFilter, setStatusFilter] = useState('ALL')
    const [mobileOpen, setMobileOpen] = useState(false)

    const [selectedApplication, setSelectedApplication] = useState(null)
    const [detailsLoading, setDetailsLoading] = useState(false)

    // Pagination state
    const [currentPage, setCurrentPage] = useState(1)

    const fetchApplications = useCallback(async (isRefresh = false) => {
        if (isRefresh) {
            setRefreshing(true)
        } else {
            setLoading(true)
        }

        setError('')

        try {
            const response = await apiClient.get('/admin/applications')

            if (!Array.isArray(response.data)) {
                throw new Error('Unexpected application data received.')
            }

            setApplications(response.data)
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.message ||
                'Unable to load applications. Please try again.',
            )
        } finally {
            setLoading(false)
            setRefreshing(false)
        }
    }, [])

    useEffect(() => {
        fetchApplications()
    }, [fetchApplications])

    const stats = useMemo(() => {
        const counts = {
            total: applications.length,
            pending: 0,
            accepted: 0,
            rejected: 0,
            withdrawn: 0,
        }

        applications.forEach((application) => {
            const status = application.status?.toUpperCase()

            if (status === 'PENDING') counts.pending += 1
            if (status === 'ACCEPTED') counts.accepted += 1
            if (status === 'REJECTED') counts.rejected += 1
            if (status === 'WITHDRAWN') counts.withdrawn += 1
        })

        return counts
    }, [applications])

    const filteredApplications = useMemo(() => {
        const query = search.trim().toLowerCase()

        return applications.filter((application) => {
            const matchesStatus =
                statusFilter === 'ALL' ||
                application.status?.toUpperCase() === statusFilter

            const searchableText = [
                application.applicationId,
                application.jobId,
                application.jobTitle,
                application.workerName,
                application.farmerName,
            ]
                .filter(Boolean)
                .join(' ')
                .toLowerCase()

            const matchesSearch =
                !query || searchableText.includes(query)

            return matchesStatus && matchesSearch
        })
    }, [applications, search, statusFilter])

    // Reset to the first page whenever search or status filter changes.
    useEffect(() => {
        setCurrentPage(1)
    }, [search, statusFilter])

    const totalPages = Math.ceil(
        filteredApplications.length / APPLICATIONS_PER_PAGE,
    )

    const paginatedApplications = useMemo(() => {
        const startIndex =
            (currentPage - 1) * APPLICATIONS_PER_PAGE

        return filteredApplications.slice(
            startIndex,
            startIndex + APPLICATIONS_PER_PAGE,
        )
    }, [filteredApplications, currentPage])

    const firstApplicationNumber =
        filteredApplications.length === 0
            ? 0
            : (currentPage - 1) * APPLICATIONS_PER_PAGE + 1

    const lastApplicationNumber = Math.min(
        currentPage * APPLICATIONS_PER_PAGE,
        filteredApplications.length,
    )

    const openApplicationDetails = async (applicationId) => {
        setSelectedApplication(null)
        setDetailsLoading(true)
        setError('')

        try {
            const response = await apiClient.get(
                `/admin/applications/${applicationId}`,
            )

            setSelectedApplication(response.data)
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to load application details.',
            )
        } finally {
            setDetailsLoading(false)
        }
    }

    const closeDetails = () => {
        setSelectedApplication(null)
        setDetailsLoading(false)
    }

    const handleLogout = () => {
        logout()
        navigate('/login')
    }

    const handleClearFilters = () => {
        setSearch('')
        setStatusFilter('ALL')
        setCurrentPage(1)
    }

    const hasActiveFilters =
        search.trim() !== '' || statusFilter !== 'ALL'

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">
            <Sidebar
                mobileOpen={mobileOpen}
                setMobileOpen={setMobileOpen}
                user={user}
                onLogout={handleLogout}
            />

            <main className="min-h-screen lg:pl-[270px]">
                <header className="sticky top-0 z-30 flex h-20 items-center justify-between border-b border-[#E7EDE5] bg-[#FFFDF5]/95 px-4 backdrop-blur-md sm:px-7 lg:px-9">
                    <div className="flex items-center gap-3">
                        <button
                            type="button"
                            onClick={() => setMobileOpen(true)}
                            aria-label="Open navigation"
                            className="rounded-lg p-2 text-[#123D2B] hover:bg-[#E8F5E9] lg:hidden"
                        >
                            <Menu size={22} />
                        </button>

                        <div>
                            <p className="text-xs text-gray-400">
                                Workspace / Application Monitoring
                            </p>
                            <h1 className="text-lg font-bold text-[#123D2B]">
                                Application Monitoring
                            </h1>
                        </div>
                    </div>

                    <div className="hidden items-center gap-2 rounded-full border border-[#DDE9DC] bg-white px-4 py-2 sm:flex">
                        <ShieldCheck size={16} className="text-[#238B45]" />
                        <span className="text-xs font-semibold text-[#536357]">
                            Administrator
                        </span>
                    </div>
                </header>

                <div className="mx-auto max-w-[1500px] space-y-7 p-4 sm:p-7 lg:p-9">
                    <section className="overflow-hidden rounded-2xl bg-[#123D2B] p-6 text-white shadow-sm sm:p-8">
                        <div className="flex flex-col justify-between gap-5 md:flex-row md:items-center">
                            <div className="max-w-2xl">
                                <p className="mb-2 text-xs font-bold uppercase tracking-[0.2em] text-[#B8D7B8]">
                                    Platform administration
                                </p>

                                <h2 className="text-2xl font-extrabold tracking-tight sm:text-3xl">
                                    Application Overview
                                </h2>

                                <p className="mt-3 max-w-xl text-sm leading-6 text-[#D8E8D9]">
                                    Monitor applications submitted by workers
                                    across the platform. Review application
                                    statuses, farmer details and worker
                                    information from one place.
                                </p>
                            </div>

                            <div className="flex h-16 w-16 shrink-0 items-center justify-center rounded-2xl bg-white/10">
                                <ClipboardList size={32} />
                            </div>
                        </div>
                    </section>

                    {error && (
                        <div className="flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                            <AlertCircle size={19} className="mt-0.5 shrink-0" />
                            <div className="flex-1">{error}</div>
                            <button
                                type="button"
                                onClick={() => setError('')}
                                aria-label="Dismiss error"
                                className="rounded p-1 hover:bg-red-100"
                            >
                                <X size={17} />
                            </button>
                        </div>
                    )}

                    <section>
                        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
                            <div>
                                <h2 className="text-lg font-bold text-[#123D2B]">
                                    Application statistics
                                </h2>
                                <p className="mt-1 text-sm text-gray-500">
                                    Summary of all recorded applications
                                </p>
                            </div>

                            <button
                                type="button"
                                onClick={() => fetchApplications(true)}
                                disabled={loading || refreshing}
                                className="inline-flex items-center gap-2 rounded-xl border border-[#DCE8DA] bg-white px-4 py-2.5 text-sm font-semibold text-[#123D2B] transition hover:bg-[#E8F5E9] disabled:cursor-not-allowed disabled:opacity-60"
                            >
                                <RefreshCw
                                    size={16}
                                    className={
                                        refreshing ? 'animate-spin' : ''
                                    }
                                />
                                Refresh
                            </button>
                        </div>

                        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
                            <StatCard
                                title="Total Applications"
                                value={stats.total}
                                description="All submitted applications"
                                icon={ClipboardList}
                                color="bg-[#E8F5E9] text-[#238B45]"
                            />

                            <StatCard
                                title="Pending"
                                value={stats.pending}
                                description="Awaiting farmer decision"
                                icon={Hourglass}
                                color="bg-amber-50 text-amber-600"
                            />

                            <StatCard
                                title="Accepted"
                                value={stats.accepted}
                                description="Approved applications"
                                icon={CheckCircle2}
                                color="bg-green-50 text-green-600"
                            />

                            <StatCard
                                title="Rejected"
                                value={stats.rejected}
                                description="Rejected applications"
                                icon={XCircle}
                                color="bg-red-50 text-red-600"
                            />

                            <StatCard
                                title="Withdrawn"
                                value={stats.withdrawn}
                                description="Withdrawn by workers"
                                icon={Clock}
                                color="bg-gray-100 text-gray-600"
                            />
                        </div>
                    </section>

                    <section className="overflow-hidden rounded-2xl border border-[#E7EDE5] bg-white shadow-sm">
                        <div className="border-b border-gray-100 p-5 sm:p-6">
                            <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
                                <div>
                                    <h2 className="text-lg font-bold text-[#123D2B]">
                                        All Applications
                                    </h2>
                                    <p className="mt-1 text-sm text-gray-500">
                                        Search and inspect application records.
                                    </p>
                                </div>

                                {hasActiveFilters && (
                                    <button
                                        type="button"
                                        onClick={handleClearFilters}
                                        className="text-xs font-bold text-[#238B45] transition hover:text-[#123D2B] hover:underline"
                                    >
                                        Clear filters
                                    </button>
                                )}
                            </div>

                            <div className="flex flex-col gap-3 lg:flex-row">
                                <div className="relative flex-1">
                                    <Search
                                        size={18}
                                        className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400"
                                    />

                                    <input
                                        type="text"
                                        value={search}
                                        onChange={(event) =>
                                            setSearch(event.target.value)
                                        }
                                        placeholder="Search by application ID, job ID, worker, farmer or job title..."
                                        className="w-full rounded-xl border border-[#E1E9DF] bg-[#FAFCF9] py-3 pl-11 pr-4 text-sm outline-none transition placeholder:text-gray-400 focus:border-[#238B45] focus:ring-2 focus:ring-[#238B45]/10"
                                    />
                                </div>

                                <div className="relative lg:w-56">
                                    <Filter
                                        size={17}
                                        className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400"
                                    />

                                    <select
                                        value={statusFilter}
                                        onChange={(event) =>
                                            setStatusFilter(event.target.value)
                                        }
                                        className="w-full appearance-none rounded-xl border border-[#E1E9DF] bg-[#FAFCF9] py-3 pl-11 pr-9 text-sm font-medium text-[#26332B] outline-none focus:border-[#238B45]"
                                    >
                                        {statuses.map((status) => (
                                            <option
                                                key={status}
                                                value={status}
                                            >
                                                {status === 'ALL'
                                                    ? 'All statuses'
                                                    : formatStatus(status)}
                                            </option>
                                        ))}
                                    </select>
                                </div>
                            </div>
                        </div>

                        <div className="overflow-x-auto">
                            <table className="w-full min-w-[950px] text-left">
                                <thead className="bg-[#F7FAF6]">
                                <tr className="text-xs font-bold uppercase tracking-wider text-gray-500">
                                    <th className="px-6 py-4">
                                        Application
                                    </th>
                                    <th className="px-6 py-4">
                                        Worker
                                    </th>
                                    <th className="px-6 py-4">
                                        Farmer
                                    </th>
                                    <th className="px-6 py-4">
                                        Job title
                                    </th>
                                    <th className="px-6 py-4">
                                        Applied on
                                    </th>
                                    <th className="px-6 py-4">
                                        Status
                                    </th>
                                    <th className="px-6 py-4 text-right">
                                        Action
                                    </th>
                                </tr>
                                </thead>

                                <tbody className="divide-y divide-gray-100">
                                {loading ? (
                                    <tr>
                                        <td
                                            colSpan="7"
                                            className="px-6 py-16 text-center"
                                        >
                                            <RefreshCw
                                                size={22}
                                                className="mx-auto animate-spin text-[#238B45]"
                                            />
                                            <p className="mt-3 text-sm text-gray-500">
                                                Loading applications...
                                            </p>
                                        </td>
                                    </tr>
                                ) : filteredApplications.length === 0 ? (
                                    <tr>
                                        <td
                                            colSpan="7"
                                            className="px-6 py-16 text-center"
                                        >
                                            <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-[#E8F5E9] text-[#238B45]">
                                                <ClipboardList size={22} />
                                            </div>

                                            <p className="mt-3 font-semibold text-[#26332B]">
                                                No applications found
                                            </p>

                                            <p className="mt-1 text-sm text-gray-500">
                                                {applications.length === 0
                                                    ? 'Applications will appear here when workers apply for jobs.'
                                                    : 'Try changing your search or status filter.'}
                                            </p>
                                        </td>
                                    </tr>
                                ) : (
                                    paginatedApplications.map(
                                        (application) => (
                                            <tr
                                                key={application.applicationId}
                                                className="transition hover:bg-[#FAFCF9]"
                                            >
                                                <td className="px-6 py-4">
                                                    <p className="font-bold text-[#123D2B]">
                                                        #{application.applicationId}
                                                    </p>
                                                    <p className="mt-1 text-xs text-gray-400">
                                                        Job #{application.jobId}
                                                    </p>
                                                </td>

                                                <td className="px-6 py-4">
                                                    <p className="text-sm font-semibold text-[#26332B]">
                                                        {application.workerName ||
                                                            'Unknown worker'}
                                                    </p>
                                                    <p className="mt-1 text-xs text-gray-400">
                                                        ID #{application.workerId}
                                                    </p>
                                                </td>

                                                <td className="px-6 py-4">
                                                    <p className="text-sm font-semibold text-[#26332B]">
                                                        {application.farmerName ||
                                                            'Unknown farmer'}
                                                    </p>
                                                    <p className="mt-1 text-xs text-gray-400">
                                                        ID #{application.farmerId}
                                                    </p>
                                                </td>

                                                <td className="max-w-[200px] px-6 py-4">
                                                    <p className="truncate text-sm font-medium text-[#26332B]">
                                                        {application.jobTitle ||
                                                            'Untitled job'}
                                                    </p>
                                                </td>

                                                <td className="px-6 py-4">
                                                    <p className="whitespace-nowrap text-sm text-gray-600">
                                                        {formatDateTime(
                                                            application.appliedAt,
                                                        )}
                                                    </p>
                                                </td>

                                                <td className="px-6 py-4">
                                                    <StatusBadge
                                                        status={application.status}
                                                    />
                                                </td>

                                                <td className="px-6 py-4 text-right">
                                                    <button
                                                        type="button"
                                                        onClick={() =>
                                                            openApplicationDetails(
                                                                application.applicationId,
                                                            )
                                                        }
                                                        className="inline-flex items-center gap-2 rounded-lg border border-[#DCE8DA] px-3 py-2 text-xs font-bold text-[#123D2B] transition hover:bg-[#E8F5E9]"
                                                    >
                                                        <Eye size={15} />
                                                        View
                                                    </button>
                                                </td>
                                            </tr>
                                        ),
                                    )
                                )}
                                </tbody>
                            </table>
                        </div>

                        {/* Pagination */}
                        {!loading && filteredApplications.length > 0 && (
                            <div className="flex flex-col gap-4 border-t border-gray-100 px-5 py-4 sm:flex-row sm:items-center sm:justify-between">
                                <div>
                                    <p className="text-xs font-medium text-gray-500">
                                        Showing{' '}
                                        <span className="font-bold text-[#26332B]">
                                            {numberFormat.format(firstApplicationNumber)}–{numberFormat.format(lastApplicationNumber)}
                                        </span>{' '}
                                        of{' '}
                                        <span className="font-bold text-[#26332B]">
                                            {numberFormat.format(filteredApplications.length)}
                                        </span>{' '}
                                        applications
                                    </p>

                                    <p className="mt-1 text-[11px] text-gray-400">
                                        Showing {APPLICATIONS_PER_PAGE} applications per page
                                    </p>
                                </div>

                                <div className="flex items-center justify-between gap-3 sm:justify-end">
                                    <button
                                        type="button"
                                        disabled={currentPage === 1}
                                        onClick={() =>
                                            setCurrentPage((page) =>
                                                Math.max(1, page - 1),
                                            )
                                        }
                                        className="inline-flex items-center gap-1.5 rounded-lg border border-[#DCE8DA] px-3.5 py-2.5 text-sm font-semibold text-[#123D2B] transition hover:bg-[#E8F5E9] disabled:cursor-not-allowed disabled:opacity-40"
                                    >
                                        <ChevronLeft size={16} />
                                        Previous
                                    </button>

                                    <span className="whitespace-nowrap text-sm font-bold text-[#536357]">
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
                                        className="inline-flex items-center gap-1.5 rounded-lg border border-[#DCE8DA] px-3.5 py-2.5 text-sm font-semibold text-[#123D2B] transition hover:bg-[#E8F5E9] disabled:cursor-not-allowed disabled:opacity-40"
                                    >
                                        Next
                                        <ChevronRight size={16} />
                                    </button>
                                </div>
                            </div>
                        )}

                        <div className="flex flex-col gap-2 border-t border-gray-100 px-5 py-4 text-xs text-gray-500 sm:flex-row sm:items-center sm:justify-between">
                            <p>
                                {numberFormat.format(filteredApplications.length)} matching applications out of{' '}
                                {numberFormat.format(applications.length)} total
                            </p>

                            <p className="flex items-center gap-1.5">
                                <ShieldCheck
                                    size={14}
                                    className="text-[#238B45]"
                                />
                                Read-only monitoring
                            </p>
                        </div>
                    </section>

                    <footer className="pb-3 text-center text-xs text-gray-400">
                        Krushi Saheli · Growing Together. Empowering
                        Agriculture.
                    </footer>
                </div>
            </main>

            {(selectedApplication || detailsLoading) && (
                <ApplicationDetailsModal
                    application={selectedApplication}
                    loading={detailsLoading}
                    onClose={closeDetails}
                />
            )}
        </div>
    )
}
