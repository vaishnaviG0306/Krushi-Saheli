
import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
    LayoutDashboard,
    Users,
    BriefcaseBusiness,
    Search,
    RefreshCw,
    Eye,
    X,
    MapPin,
    CalendarDays,
    IndianRupee,
    UserRound,
    Clock3,
    CheckCircle2,
    AlertCircle,
    LogOut,
    ChevronDown,
    ChevronLeft,
    ChevronRight,
    ShieldCheck,
    Filter,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import { useAuth } from '../../context/AuthContext'

const STATUS_OPTIONS = ['ALL', 'OPEN', 'FILLED', 'CLOSED', 'CANCELLED']
const JOBS_PER_PAGE = 8

const STATUS_STYLES = {
    OPEN: 'bg-green-100 text-green-800',
    FILLED: 'bg-blue-100 text-blue-800',
    CLOSED: 'bg-gray-100 text-gray-700',
    CANCELLED: 'bg-red-100 text-red-700',
}

const numberFormat = new Intl.NumberFormat('en-IN')

function formatDate(value) {
    if (!value) return 'Not specified'

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) return value

    return date.toLocaleDateString('en-IN', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
    })
}

function formatCurrency(value) {
    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0,
    }).format(Number(value || 0))
}

function getErrorMessage(error) {
    return (
        error.response?.data?.message ||
        error.response?.data?.error ||
        error.message ||
        'Something went wrong. Please try again.'
    )
}

function normalizeStatus(status) {
    return String(status || '').toUpperCase()
}

function StatusBadge({ status }) {
    const normalized = normalizeStatus(status)

    return (
        <span
            className={`inline-flex rounded-full px-3 py-1 text-xs font-bold ${
                STATUS_STYLES[normalized] || 'bg-gray-100 text-gray-700'
            }`}
        >
            {normalized || 'UNKNOWN'}
        </span>
    )
}

function StatCard({ title, value, icon: Icon, description }) {
    return (
        <div className="rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-sm">
            <div className="flex items-start justify-between gap-3">
                <div>
                    <p className="text-sm font-medium text-[#758177]">
                        {title}
                    </p>

                    <p className="mt-2 text-3xl font-extrabold text-[#123D2B]">
                        {numberFormat.format(value)}
                    </p>

                    <p className="mt-1 text-xs text-[#89948B]">
                        {description}
                    </p>
                </div>

                <div className="rounded-xl bg-[#E8F5E9] p-3">
                    <Icon size={21} className="text-[#238B45]" />
                </div>
            </div>
        </div>
    )
}

function JobDetailsModal({ job, onClose }) {
    if (!job) return null

    const location = [
        job.village,
        job.district,
        job.state,
        job.pinCode,
    ].filter(Boolean).join(', ')

    const requiredWorkers = Number(job.requiredWorkers || 0)
    const vacanciesFilled = Number(job.vacanciesFilled || 0)

    const progress = requiredWorkers > 0
        ? Math.min(100, (vacanciesFilled / requiredWorkers) * 100)
        : 0

    return (
        <div
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4"
            onMouseDown={(event) => {
                if (event.target === event.currentTarget) onClose()
            }}
        >
            <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-3xl bg-[#FFFDF5] shadow-2xl">
                <div className="sticky top-0 flex items-center justify-between border-b border-[#E5EDE4] bg-[#FFFDF5] px-6 py-5">
                    <div>
                        <p className="text-xs font-bold uppercase tracking-wider text-[#238B45]">
                            Job Information
                        </p>

                        <h2 className="mt-1 text-xl font-extrabold text-[#123D2B]">
                            Job #{job.id}
                        </h2>
                    </div>

                    <button
                        type="button"
                        onClick={onClose}
                        className="rounded-xl p-2 text-[#647267] hover:bg-[#E8F5E9]"
                        aria-label="Close job details"
                    >
                        <X size={21} />
                    </button>
                </div>

                <div className="space-y-6 p-6">
                    <div>
                        <div className="flex flex-wrap items-center gap-3">
                            <h3 className="text-2xl font-extrabold text-[#123D2B]">
                                {job.title || 'Untitled Job'}
                            </h3>

                            <StatusBadge status={job.status} />
                        </div>

                        <p className="mt-3 text-sm leading-7 text-[#647267]">
                            {job.description || 'No description provided.'}
                        </p>
                    </div>

                    <div className="grid gap-4 sm:grid-cols-2">
                        <DetailItem
                            icon={UserRound}
                            label="Farmer"
                            value={job.farmerName || 'Not available'}
                        />

                        <DetailItem
                            icon={BriefcaseBusiness}
                            label="Category"
                            value={job.category || 'Not specified'}
                        />

                        <DetailItem
                            icon={IndianRupee}
                            label="Daily Wage"
                            value={`${formatCurrency(job.wagePerDay)} / day`}
                        />

                        <DetailItem
                            icon={MapPin}
                            label="Location"
                            value={location || 'Not specified'}
                        />

                        <DetailItem
                            icon={CalendarDays}
                            label="Start Date"
                            value={formatDate(job.startDate)}
                        />

                        <DetailItem
                            icon={CalendarDays}
                            label="End Date"
                            value={formatDate(job.endDate)}
                        />

                        <DetailItem
                            icon={Users}
                            label="Required Workers"
                            value={requiredWorkers}
                        />

                        <DetailItem
                            icon={CheckCircle2}
                            label="Filled Vacancies"
                            value={vacanciesFilled}
                        />
                    </div>

                    <div className="rounded-2xl bg-[#F5FAF4] p-4">
                        <p className="text-sm font-bold text-[#123D2B]">
                            Vacancy Progress
                        </p>

                        <div className="mt-3 h-2 overflow-hidden rounded-full bg-[#DCEBDD]">
                            <div
                                className="h-full rounded-full bg-[#238B45]"
                                style={{ width: `${progress}%` }}
                            />
                        </div>

                        <p className="mt-2 text-xs text-[#647267]">
                            {vacanciesFilled} of {requiredWorkers} positions filled
                        </p>
                    </div>

                    <div className="border-t border-[#E5EDE4] pt-4">
                        <p className="text-xs font-semibold text-[#89948B]">
                            Job ID: {job.id}
                        </p>

                        <p className="mt-1 text-xs text-[#89948B]">
                            Farmer ID: {job.farmerId ?? 'Not available'}
                        </p>

                        <p className="mt-1 text-xs text-[#89948B]">
                            Created: {formatDate(job.createdAt)}
                        </p>
                    </div>
                </div>

                <div className="border-t border-[#E5EDE4] px-6 py-4 text-right">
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

function DetailItem({ icon: Icon, label, value }) {
    return (
        <div className="flex items-start gap-3 rounded-xl border border-[#E5EDE4] bg-white p-4">
            <div className="rounded-lg bg-[#E8F5E9] p-2">
                <Icon size={17} className="text-[#238B45]" />
            </div>

            <div className="min-w-0">
                <p className="text-xs font-medium text-[#89948B]">
                    {label}
                </p>

                <p className="mt-1 break-words text-sm font-bold text-[#26332B]">
                    {value}
                </p>
            </div>
        </div>
    )
}

function SidebarLink({ to, icon: Icon, label, active = false }) {
    return (
        <Link
            to={to}
            className={`flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-semibold transition ${
                active
                    ? 'bg-[#2D6844] text-white shadow-sm'
                    : 'text-[#D5E8D7] hover:bg-white/10 hover:text-white'
            }`}
        >
            <Icon size={18} />
            {label}
        </Link>
    )
}

export default function JobManagement() {
    const navigate = useNavigate()
    const { logout } = useAuth()

    const [jobs, setJobs] = useState([])
    const [loading, setLoading] = useState(true)
    const [refreshing, setRefreshing] = useState(false)
    const [error, setError] = useState('')
    const [search, setSearch] = useState('')
    const [statusFilter, setStatusFilter] = useState('ALL')
    const [selectedJob, setSelectedJob] = useState(null)
    const [updatingJobId, setUpdatingJobId] = useState(null)
    const [successMessage, setSuccessMessage] = useState('')

    const [currentPage, setCurrentPage] = useState(1)

    const fetchJobs = useCallback(async (isRefresh = false) => {
        if (isRefresh) {
            setRefreshing(true)
        } else {
            setLoading(true)
        }

        setError('')
        setSuccessMessage('')

        try {
            const response = await apiClient.get('/admin/jobs')

            if (!Array.isArray(response.data)) {
                throw new Error('Unexpected response received from the server.')
            }

            setJobs(response.data)
        } catch (err) {
            setError(getErrorMessage(err))
        } finally {
            setLoading(false)
            setRefreshing(false)
        }
    }, [])

    useEffect(() => {
        fetchJobs()
    }, [fetchJobs])

    const statistics = useMemo(() => ({
        total: jobs.length,
        open: jobs.filter((job) => normalizeStatus(job.status) === 'OPEN').length,
        filled: jobs.filter((job) => normalizeStatus(job.status) === 'FILLED').length,
        closed: jobs.filter((job) => normalizeStatus(job.status) === 'CLOSED').length,
        cancelled: jobs.filter((job) => normalizeStatus(job.status) === 'CANCELLED').length,
    }), [jobs])

    const filteredJobs = useMemo(() => {
        const query = search.trim().toLowerCase()

        return jobs.filter((job) => {
            const matchesStatus =
                statusFilter === 'ALL' ||
                normalizeStatus(job.status) === statusFilter

            const searchableText = [
                job.title,
                job.farmerName,
                job.category,
                job.village,
                job.district,
                job.state,
                job.id,
            ]
                .filter((value) => value !== null && value !== undefined)
                .join(' ')
                .toLowerCase()

            const matchesSearch =
                !query || searchableText.includes(query)

            return matchesStatus && matchesSearch
        })
    }, [jobs, search, statusFilter])

    // Reset pagination whenever filters change.
    useEffect(() => {
        setCurrentPage(1)
    }, [search, statusFilter])

    const totalPages = Math.ceil(filteredJobs.length / JOBS_PER_PAGE)

    const paginatedJobs = useMemo(() => {
        const startIndex = (currentPage - 1) * JOBS_PER_PAGE

        return filteredJobs.slice(
            startIndex,
            startIndex + JOBS_PER_PAGE,
        )
    }, [filteredJobs, currentPage])

    const firstJobNumber = filteredJobs.length === 0
        ? 0
        : (currentPage - 1) * JOBS_PER_PAGE + 1

    const lastJobNumber = Math.min(
        currentPage * JOBS_PER_PAGE,
        filteredJobs.length,
    )

    const handleStatusChange = async (job, nextStatus) => {
        const currentStatus = normalizeStatus(job.status)

        if (currentStatus === nextStatus) return

        const confirmation = window.confirm(
            `Are you sure you want to change job #${job.id} from ${currentStatus} to ${nextStatus}?`,
        )

        if (!confirmation) return

        setUpdatingJobId(job.id)
        setError('')
        setSuccessMessage('')

        try {
            const response = await apiClient.patch(
                `/admin/jobs/${job.id}/status`,
                { status: nextStatus },
            )

            setJobs((previousJobs) =>
                previousJobs.map((item) =>
                    item.id === job.id ? response.data : item,
                ),
            )

            if (selectedJob?.id === job.id) {
                setSelectedJob(response.data)
            }

            setSuccessMessage(
                `Job #${job.id} status updated to ${nextStatus}.`,
            )
        } catch (err) {
            setError(getErrorMessage(err))
        } finally {
            setUpdatingJobId(null)
        }
    }

    const handleClearFilters = () => {
        setSearch('')
        setStatusFilter('ALL')
        setCurrentPage(1)
    }

    const hasActiveFilters =
        search.trim() !== '' || statusFilter !== 'ALL'

    const handleLogout = () => {
        logout()
        navigate('/login', { replace: true })
    }

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">
            <div className="flex min-h-screen">
                {/* Sidebar */}
                <aside className="hidden w-64 shrink-0 flex-col border-r border-[#E1EADF] bg-[#123D2B] text-white lg:flex">
                    <div className="border-b border-white/10 px-6 py-7">
                        <Link to="/" className="flex items-center gap-3">
                            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#4CAF50]">
                                <BriefcaseBusiness size={23} />
                            </div>

                            <div>
                                <p className="text-lg font-extrabold tracking-tight">
                                    Krushi Saheli
                                </p>

                                <p className="text-xs text-[#B9D8BD]">
                                    Admin Workspace
                                </p>
                            </div>
                        </Link>
                    </div>

                    <div className="px-4 py-6">
                        <p className="mb-3 px-3 text-[10px] font-bold uppercase tracking-[0.18em] text-[#A8C8AE]">
                            Platform Management
                        </p>

                        <nav className="space-y-2">
                            <SidebarLink
                                to="/admin/dashboard"
                                icon={LayoutDashboard}
                                label="Overview"
                            />

                            <SidebarLink
                                to="/admin/users"
                                icon={Users}
                                label="User Management"
                            />

                            <SidebarLink
                                to="/admin/jobs"
                                icon={BriefcaseBusiness}
                                label="Job Management"
                                active
                            />

                            <SidebarLink
                                to="/admin/applications"
                                icon={ShieldCheck}
                                label="Application Monitoring"
                            />

                            <SidebarLink
                                to="/admin/reports"
                                icon={CheckCircle2}
                                label="Reports & Analytics"
                            />

                            <SidebarLink
                                to="/admin/activity-logs"
                                icon={Clock3}
                                label="Activity Logs"
                            />
                        </nav>
                    </div>

                    <div className="mt-auto border-t border-white/10 p-5">
                        <div className="mb-5 flex items-center gap-3">
                            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-[#2D6844]">
                                <ShieldCheck size={20} />
                            </div>

                            <div>
                                <p className="text-sm font-bold">Platform Admin</p>
                                <p className="text-xs text-[#B9D8BD]">
                                    Administrator access
                                </p>
                            </div>
                        </div>

                        <button
                            type="button"
                            onClick={handleLogout}
                            className="flex w-full items-center gap-3 rounded-xl px-3 py-3 text-sm font-semibold text-[#D5E8D7] transition hover:bg-white/10 hover:text-white"
                        >
                            <LogOut size={18} />
                            Sign out
                        </button>
                    </div>
                </aside>

                {/* Main Content */}
                <main className="min-w-0 flex-1">
                    <header className="flex flex-wrap items-center justify-between gap-4 border-b border-[#E5EDE4] bg-[#FFFDF5] px-5 py-5 sm:px-8">
                        <div>
                            <p className="text-xs font-semibold text-[#238B45]">
                                Krushi Saheli / Admin Workspace
                            </p>

                            <h1 className="mt-1 text-xl font-extrabold text-[#123D2B] sm:text-2xl">
                                Job Management
                            </h1>
                        </div>

                        <button
                            type="button"
                            onClick={() => fetchJobs(true)}
                            disabled={loading || refreshing}
                            className="flex items-center gap-2 rounded-xl border border-[#DCEBDD] bg-white px-4 py-2.5 text-sm font-bold text-[#238B45] transition hover:bg-[#E8F5E9] disabled:opacity-60"
                        >
                            <RefreshCw
                                size={16}
                                className={refreshing ? 'animate-spin' : ''}
                            />
                            Refresh
                        </button>
                    </header>

                    <div className="mx-auto max-w-7xl space-y-7 px-5 py-7 sm:px-8">
                        {/* Page introduction */}
                        <section>
                            <p className="text-sm text-[#647267]">
                                Monitor job postings across the platform and manage their statuses.
                            </p>
                        </section>

                        {/* Error */}
                        {error && (
                            <div className="flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                                <AlertCircle size={19} className="mt-0.5 shrink-0" />

                                <div className="flex-1">
                                    <p className="font-bold">
                                        Unable to complete the request
                                    </p>
                                    <p className="mt-1">{error}</p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => setError('')}
                                    aria-label="Dismiss error"
                                >
                                    <X size={18} />
                                </button>
                            </div>
                        )}

                        {/* Success */}
                        {successMessage && (
                            <div className="flex items-center gap-3 rounded-xl border border-green-200 bg-green-50 p-4 text-sm font-semibold text-green-800">
                                <CheckCircle2 size={19} />
                                {successMessage}
                            </div>
                        )}

                        {/* Statistics */}
                        <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
                            <StatCard
                                title="Total Jobs"
                                value={statistics.total}
                                icon={BriefcaseBusiness}
                                description="All platform postings"
                            />

                            <StatCard
                                title="Open Jobs"
                                value={statistics.open}
                                icon={Clock3}
                                description="Accepting applications"
                            />

                            <StatCard
                                title="Filled Jobs"
                                value={statistics.filled}
                                icon={CheckCircle2}
                                description="Vacancies filled"
                            />

                            <StatCard
                                title="Closed Jobs"
                                value={statistics.closed}
                                icon={ShieldCheck}
                                description="No longer active"
                            />

                            <StatCard
                                title="Cancelled Jobs"
                                value={statistics.cancelled}
                                icon={X}
                                description="Cancelled postings"
                            />
                        </section>

                        {/* Search and filters */}
                        <section className="rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-sm">
                            <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
                                <div>
                                    <h2 className="text-lg font-extrabold text-[#123D2B]">
                                        All Job Postings
                                    </h2>

                                    <p className="mt-1 text-sm text-[#89948B]">
                                        {numberFormat.format(filteredJobs.length)} of {numberFormat.format(jobs.length)} jobs displayed
                                    </p>
                                </div>

                                <div className="flex flex-col gap-3 sm:flex-row">
                                    <div className="relative">
                                        <Search
                                            size={18}
                                            className="absolute left-3 top-1/2 -translate-y-1/2 text-[#89948B]"
                                        />

                                        <input
                                            type="text"
                                            value={search}
                                            onChange={(event) => setSearch(event.target.value)}
                                            placeholder="Search jobs or farmers..."
                                            className="w-full rounded-xl border border-[#DCEBDD] bg-[#FFFDF5] py-3 pl-10 pr-4 text-sm outline-none transition focus:border-[#238B45] sm:w-64"
                                        />
                                    </div>

                                    <div className="relative">
                                        <Filter
                                            size={16}
                                            className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[#647267]"
                                        />

                                        <select
                                            value={statusFilter}
                                            onChange={(event) => setStatusFilter(event.target.value)}
                                            className="w-full appearance-none rounded-xl border border-[#DCEBDD] bg-[#FFFDF5] py-3 pl-9 pr-9 text-sm font-semibold text-[#26332B] outline-none focus:border-[#238B45] sm:w-44"
                                        >
                                            {STATUS_OPTIONS.map((status) => (
                                                <option key={status} value={status}>
                                                    {status === 'ALL' ? 'All Statuses' : status}
                                                </option>
                                            ))}
                                        </select>

                                        <ChevronDown
                                            size={15}
                                            className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-[#647267]"
                                        />
                                    </div>

                                    {hasActiveFilters && (
                                        <button
                                            type="button"
                                            onClick={handleClearFilters}
                                            className="rounded-xl border border-[#DCEBDD] px-4 py-3 text-sm font-bold text-[#238B45] transition hover:bg-[#E8F5E9]"
                                        >
                                            Clear filters
                                        </button>
                                    )}
                                </div>
                            </div>
                        </section>

                        {/* Job table */}
                        <section className="overflow-hidden rounded-2xl border border-[#E5EDE4] bg-white shadow-sm">
                            {loading ? (
                                <div className="flex min-h-64 flex-col items-center justify-center">
                                    <div className="h-10 w-10 animate-spin rounded-full border-4 border-[#DCEBDD] border-t-[#238B45]" />

                                    <p className="mt-4 text-sm font-semibold text-[#647267]">
                                        Loading job postings...
                                    </p>
                                </div>
                            ) : jobs.length === 0 && !error ? (
                                <div className="flex min-h-64 flex-col items-center justify-center px-6 text-center">
                                    <BriefcaseBusiness size={38} className="text-[#A9B7AA]" />

                                    <h3 className="mt-4 text-lg font-bold text-[#123D2B]">
                                        No job postings yet
                                    </h3>

                                    <p className="mt-2 max-w-sm text-sm text-[#89948B]">
                                        Jobs posted by farmers will appear here.
                                    </p>
                                </div>
                            ) : filteredJobs.length === 0 && !error ? (
                                <div className="flex min-h-56 flex-col items-center justify-center px-6 text-center">
                                    <Search size={32} className="text-[#A9B7AA]" />

                                    <h3 className="mt-3 font-bold text-[#123D2B]">
                                        No matching jobs
                                    </h3>

                                    <p className="mt-1 text-sm text-[#89948B]">
                                        Try changing your search or status filter.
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
                                        <table className="w-full min-w-[950px] text-left">
                                            <thead className="bg-[#F5FAF4]">
                                            <tr>
                                                {[
                                                    'Job Details',
                                                    'Farmer',
                                                    'Location',
                                                    'Wage / Day',
                                                    'Vacancies',
                                                    'Status',
                                                    'Actions',
                                                ].map((heading) => (
                                                    <th
                                                        key={heading}
                                                        className="px-5 py-4 text-xs font-bold uppercase tracking-wider text-[#647267]"
                                                    >
                                                        {heading}
                                                    </th>
                                                ))}
                                            </tr>
                                            </thead>

                                            <tbody className="divide-y divide-[#EDF2EB]">
                                            {paginatedJobs.map((job) => {
                                                const status = normalizeStatus(job.status)

                                                const terminalStatus =
                                                    status === 'FILLED' ||
                                                    status === 'CANCELLED'

                                                return (
                                                    <tr
                                                        key={job.id}
                                                        className="transition hover:bg-[#FAFCF8]"
                                                    >
                                                        <td className="px-5 py-4">
                                                            <p className="font-bold text-[#123D2B]">
                                                                {job.title || 'Untitled Job'}
                                                            </p>

                                                            <p className="mt-1 text-xs text-[#89948B]">
                                                                Job #{job.id} · {job.category || 'Uncategorized'}
                                                            </p>
                                                        </td>

                                                        <td className="px-5 py-4">
                                                            <p className="text-sm font-semibold text-[#26332B]">
                                                                {job.farmerName || 'Unknown farmer'}
                                                            </p>

                                                            <p className="mt-1 text-xs text-[#89948B]">
                                                                ID: {job.farmerId ?? 'N/A'}
                                                            </p>
                                                        </td>

                                                        <td className="px-5 py-4">
                                                            <div className="flex items-center gap-2 text-sm text-[#526157]">
                                                                <MapPin size={15} className="shrink-0 text-[#238B45]" />

                                                                <span>
                                                                        {[job.village, job.district]
                                                                            .filter(Boolean)
                                                                            .join(', ') || 'Not specified'}
                                                                    </span>
                                                            </div>
                                                        </td>

                                                        <td className="px-5 py-4 text-sm font-bold text-[#123D2B]">
                                                            {formatCurrency(job.wagePerDay)}
                                                        </td>

                                                        <td className="px-5 py-4">
                                                            <p className="text-sm font-bold text-[#26332B]">
                                                                {job.vacanciesFilled ?? 0} / {job.requiredWorkers ?? 0}
                                                            </p>

                                                            <p className="mt-1 text-xs text-[#89948B]">
                                                                Filled
                                                            </p>
                                                        </td>

                                                        <td className="px-5 py-4">
                                                            <StatusBadge status={status} />
                                                        </td>

                                                        <td className="px-5 py-4">
                                                            <div className="flex items-center gap-2">
                                                                <button
                                                                    type="button"
                                                                    onClick={() => setSelectedJob(job)}
                                                                    title="View job details"
                                                                    className="rounded-lg border border-[#DCEBDD] p-2 text-[#238B45] transition hover:bg-[#E8F5E9]"
                                                                >
                                                                    <Eye size={17} />
                                                                </button>

                                                                <select
                                                                    aria-label={`Change status for job ${job.id}`}
                                                                    value={status}
                                                                    disabled={
                                                                        updatingJobId === job.id ||
                                                                        terminalStatus
                                                                    }
                                                                    onChange={(event) =>
                                                                        handleStatusChange(job, event.target.value)
                                                                    }
                                                                    className="max-w-32 rounded-lg border border-[#DCEBDD] bg-white px-2 py-2 text-xs font-semibold text-[#26332B] outline-none focus:border-[#238B45] disabled:cursor-not-allowed disabled:bg-gray-100 disabled:opacity-60"
                                                                >
                                                                    {STATUS_OPTIONS
                                                                        .filter((option) => option !== 'ALL')
                                                                        .map((option) => (
                                                                            <option key={option} value={option}>
                                                                                {option}
                                                                            </option>
                                                                        ))}
                                                                </select>
                                                            </div>

                                                            {updatingJobId === job.id && (
                                                                <p className="mt-2 text-xs text-[#238B45]">
                                                                    Updating...
                                                                </p>
                                                            )}
                                                        </td>
                                                    </tr>
                                                )
                                            })}
                                            </tbody>
                                        </table>
                                    </div>

                                    {/* Pagination */}
                                    <div className="flex flex-col gap-4 border-t border-[#E5EDE4] px-5 py-4 sm:flex-row sm:items-center sm:justify-between">
                                        <div>
                                            <p className="text-xs font-medium text-[#647267]">
                                                Showing{' '}
                                                <span className="font-bold text-[#123D2B]">
                                                    {numberFormat.format(firstJobNumber)}–{numberFormat.format(lastJobNumber)}
                                                </span>{' '}
                                                of{' '}
                                                <span className="font-bold text-[#123D2B]">
                                                    {numberFormat.format(filteredJobs.length)}
                                                </span>{' '}
                                                jobs
                                            </p>

                                            <p className="mt-1 text-[11px] text-[#89948B]">
                                                {JOBS_PER_PAGE} jobs per page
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
                                                className="inline-flex items-center gap-1.5 rounded-lg border border-[#DCEBDD] px-3.5 py-2.5 text-sm font-semibold text-[#123D2B] transition hover:bg-[#E8F5E9] disabled:cursor-not-allowed disabled:opacity-40"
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
                                                className="inline-flex items-center gap-1.5 rounded-lg border border-[#DCEBDD] px-3.5 py-2.5 text-sm font-semibold text-[#123D2B] transition hover:bg-[#E8F5E9] disabled:cursor-not-allowed disabled:opacity-40"
                                            >
                                                Next
                                                <ChevronRight size={16} />
                                            </button>
                                        </div>
                                    </div>
                                </>
                            )}
                        </section>

                        <p className="text-center text-xs text-[#89948B]">
                            Krushi Saheli · Growing Together. Empowering Agriculture.
                        </p>
                    </div>
                </main>
            </div>

            <JobDetailsModal
                job={selectedJob}
                onClose={() => setSelectedJob(null)}
            />
        </div>
    )
}
