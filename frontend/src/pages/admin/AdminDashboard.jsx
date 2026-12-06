
import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
    LayoutDashboard,
    Users,
    BriefcaseBusiness,
    Sprout,
    RefreshCw,
    LogOut,
    Menu,
    X,
    UserRound,
    UserCheck,
    UserX,
    ClipboardList,
    CheckCircle2,
    CircleDot,
    CircleOff,
    Ban,
    ShieldCheck,
    ArrowUpRight,
    Leaf,
    Activity,
    FileBarChart,
    ChevronRight,
    AlertCircle,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import { useAuth } from '../../context/AuthContext'

const navigation = [
    {
        label: 'Overview',
        path: '/admin/dashboard',
        icon: LayoutDashboard,
        active: true,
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
    {
        label: 'Reports & Analytics',
        path: '/admin/reports',
        icon: FileBarChart,
    },
    {
        label: 'Activity Logs',
        path: '/admin/activity-logs',
        icon: Activity,
    },
]

const numberFormatter = new Intl.NumberFormat('en-IN')

function formatNumber(value) {
    return numberFormatter.format(Number(value) || 0)
}

function StatCard({ title, value, description, icon: Icon, accent }) {
    return (
        <article className="group rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-[0_3px_14px_rgba(18,61,43,0.035)] transition duration-200 hover:-translate-y-1 hover:shadow-[0_12px_28px_rgba(18,61,43,0.08)]">
            <div className="flex items-start justify-between gap-3">
                <div>
                    <p className="text-sm font-semibold text-[#68766C]">
                        {title}
                    </p>

                    <p className="mt-3 font-display text-3xl font-extrabold tracking-tight text-[#123D2B]">
                        {formatNumber(value)}
                    </p>

                    <p className="mt-2 text-xs font-medium text-[#89948B]">
                        {description}
                    </p>
                </div>

                <div className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-xl ${accent}`}>
                    <Icon size={21} />
                </div>
            </div>
        </article>
    )
}

function SectionHeading({ eyebrow, title, description }) {
    return (
        <div className="mb-5">
            <p className="text-[11px] font-extrabold uppercase tracking-[0.18em] text-[#238B45]">
                {eyebrow}
            </p>

            <h2 className="mt-1 font-display text-xl font-extrabold text-[#123D2B]">
                {title}
            </h2>

            {description && (
                <p className="mt-1 text-sm text-[#77847A]">
                    {description}
                </p>
            )}
        </div>
    )
}

function DashboardSidebar({ user, onLogout, mobileOpen, onClose }) {
    useEffect(() => {
        if (!mobileOpen) return undefined

        const handleKeyDown = (event) => {
            if (event.key === 'Escape') onClose()
        }

        window.addEventListener('keydown', handleKeyDown)

        return () => window.removeEventListener('keydown', handleKeyDown)
    }, [mobileOpen, onClose])

    return (
        <>
            {mobileOpen && (
                <button
                    type="button"
                    aria-label="Close navigation overlay"
                    onClick={onClose}
                    className="fixed inset-0 z-40 bg-[#102B1E]/50 lg:hidden"
                />
            )}

            <aside
                id="admin-sidebar"
                aria-label="Admin navigation"
                className={`fixed inset-y-0 left-0 z-50 flex w-[270px] flex-col border-r border-[#E6EDE4] bg-[#FFFDF5] transition-transform duration-300 ${
                    mobileOpen ? 'translate-x-0' : '-translate-x-full'
                } lg:translate-x-0`}
            >
                <div className="flex h-[82px] items-center justify-between border-b border-[#E8EEE5] px-6">
                    <Link
                        to="/admin/dashboard"
                        onClick={onClose}
                        className="flex items-center gap-3"
                    >
                        <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-[#123D2B] text-white shadow-sm">
                            <Sprout size={25} />
                        </div>

                        <div>
                            <p className="font-display text-lg font-extrabold tracking-tight text-[#123D2B]">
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
                        className="rounded-lg p-2 text-[#607064] hover:bg-[#EDF4EA] lg:hidden"
                        aria-label="Close sidebar"
                    >
                        <X size={20} />
                    </button>
                </div>

                <div className="flex-1 overflow-y-auto px-5 pt-8 pb-5">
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
                                    aria-current={item.active ? 'page' : undefined}
                                    className={`flex items-center gap-3 rounded-xl px-3.5 py-3 text-sm font-bold transition ${
                                        item.active
                                            ? 'bg-[#123D2B] text-white shadow-md shadow-[#123D2B]/10'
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

                    <div className="mx-0 mt-8 rounded-2xl border border-[#DCEBDD] bg-[#F0F7ED] p-4">
                        <div className="flex items-center gap-2 text-[#238B45]">
                            <ShieldCheck size={17} />
                            <span className="text-xs font-extrabold">
                                Platform administration
                            </span>
                        </div>

                        <p className="mt-2 text-xs leading-5 text-[#657468]">
                            Monitor platform activity and manage users, agricultural job listings and applications.
                        </p>
                    </div>
                </div>

                <div className="border-t border-[#E8EEE5] p-5">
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
                        className="mt-4 flex w-full items-center gap-2 rounded-xl px-3 py-2.5 text-sm font-bold text-[#8A5147] transition hover:bg-[#FBEDEA]"
                    >
                        <LogOut size={17} />
                        Sign out
                    </button>
                </div>
            </aside>
        </>
    )
}

function MetricRow({ label, value, total, color, icon: Icon }) {
    const percentage = total > 0
        ? Math.min((Number(value) / total) * 100, 100)
        : 0

    return (
        <div>
            <div className="mb-2 flex items-center justify-between gap-3">
                <div className="flex items-center gap-2.5">
                    <span className={`flex h-8 w-8 items-center justify-center rounded-lg ${color}`}>
                        <Icon size={16} />
                    </span>

                    <span className="text-sm font-semibold text-[#536156]">
                        {label}
                    </span>
                </div>

                <span className="text-sm font-extrabold tabular-nums text-[#26332B]">
                    {formatNumber(value)}
                </span>
            </div>

            <div
                className="h-2 overflow-hidden rounded-full bg-[#EDF2EA]"
                role="progressbar"
                aria-label={label}
                aria-valuemin={0}
                aria-valuemax={100}
                aria-valuenow={Math.round(percentage)}
            >
                <div
                    className="h-full rounded-full bg-[#238B45] transition-all duration-700"
                    style={{ width: `${percentage}%` }}
                />
            </div>
        </div>
    )
}

function QuickAction({ to, icon: Icon, title, description, accent }) {
    return (
        <Link
            to={to}
            className="group flex items-center justify-between gap-4 rounded-2xl border border-[#E5EDE4] bg-white p-5 transition hover:-translate-y-0.5 hover:border-[#BBD6BB] hover:shadow-md"
        >
            <div className="flex min-w-0 items-center gap-3">
                <div className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-xl ${accent}`}>
                    <Icon size={21} />
                </div>

                <div className="min-w-0">
                    <p className="font-extrabold text-[#123D2B]">
                        {title}
                    </p>
                    <p className="mt-1 text-xs text-[#748174]">
                        {description}
                    </p>
                </div>
            </div>

            <ChevronRight
                size={19}
                className="shrink-0 text-[#89948B] transition group-hover:translate-x-1 group-hover:text-[#238B45]"
            />
        </Link>
    )
}

export default function AdminDashboard() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const [dashboard, setDashboard] = useState(null)
    const [loading, setLoading] = useState(true)
    const [refreshing, setRefreshing] = useState(false)
    const [error, setError] = useState('')
    const [mobileOpen, setMobileOpen] = useState(false)

    const fetchDashboard = useCallback(async (isRefresh = false) => {
        if (isRefresh) {
            setRefreshing(true)
        } else {
            setLoading(true)
        }

        setError('')

        try {
            const response = await apiClient.get('/admin/dashboard')

            if (!response.data || typeof response.data !== 'object') {
                throw new Error('Unexpected dashboard response received.')
            }

            setDashboard(response.data)
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                err.message ||
                'Unable to load platform statistics. Please try again.',
            )
        } finally {
            setLoading(false)
            setRefreshing(false)
        }
    }, [])

    useEffect(() => {
        fetchDashboard()
    }, [fetchDashboard])

    const userMetrics = useMemo(() => {
        if (!dashboard) return []

        return [
            {
                title: 'Total Users',
                value: dashboard.totalUsers,
                description: 'Registered platform accounts',
                icon: Users,
                accent: 'bg-[#E8F5E9] text-[#238B45]',
            },
            {
                title: 'Farmers',
                value: dashboard.totalFarmers,
                description: 'Accounts with farmer role',
                icon: Sprout,
                accent: 'bg-[#F2F3DF] text-[#7B873C]',
            },
            {
                title: 'Workers',
                value: dashboard.totalWorkers,
                description: 'Accounts with worker role',
                icon: UserRound,
                accent: 'bg-[#E9F1FA] text-[#4775A5]',
            },
            {
                title: 'Active Users',
                value: dashboard.activeUsers,
                description: 'Enabled platform accounts',
                icon: UserCheck,
                accent: 'bg-[#E5F5EC] text-[#238B45]',
            },
            {
                title: 'Inactive Users',
                value: dashboard.inactiveUsers,
                description: 'Disabled platform accounts',
                icon: UserX,
                accent: 'bg-[#FCEDE9] text-[#B96A55]',
            },
        ]
    }, [dashboard])

    const jobMetrics = useMemo(() => {
        if (!dashboard) return []

        return [
            {
                title: 'Total Jobs',
                value: dashboard.totalJobs,
                description: 'All posted job listings',
                icon: BriefcaseBusiness,
                accent: 'bg-[#E9F1FA] text-[#4775A5]',
            },
            {
                title: 'Open Jobs',
                value: dashboard.openJobs,
                description: 'Currently open listings',
                icon: CircleDot,
                accent: 'bg-[#E5F5EC] text-[#238B45]',
            },
            {
                title: 'Filled Jobs',
                value: dashboard.filledJobs,
                description: 'All vacancies filled',
                icon: CheckCircle2,
                accent: 'bg-[#E8F5E9] text-[#238B45]',
            },
            {
                title: 'Closed Jobs',
                value: dashboard.closedJobs,
                description: 'Closed listings',
                icon: CircleOff,
                accent: 'bg-[#F1F0EA] text-[#7C806E]',
            },
            {
                title: 'Cancelled Jobs',
                value: dashboard.cancelledJobs,
                description: 'Cancelled listings',
                icon: Ban,
                accent: 'bg-[#FCEDE9] text-[#B96A55]',
            },
        ]
    }, [dashboard])

    const handleLogout = () => {
        logout()
        navigate('/login', { replace: true })
    }

    const hasDashboardData = Boolean(dashboard)
    const jobTotal = Number(dashboard?.totalJobs) || 0
    const userTotal = Number(dashboard?.totalUsers) || 0

    const quickActions = [
        {
            to: '/admin/users',
            icon: Users,
            title: 'Manage users',
            description: 'Review accounts and access status',
            accent: 'bg-[#E8F5E9] text-[#238B45]',
        },
        {
            to: '/admin/jobs',
            icon: BriefcaseBusiness,
            title: 'Manage jobs',
            description: 'Review listings and moderate status',
            accent: 'bg-[#F2F3DF] text-[#7B873C]',
        },
        {
            to: '/admin/applications',
            icon: ClipboardList,
            title: 'Monitor applications',
            description: 'Review farmer-worker applications',
            accent: 'bg-[#E9F1FA] text-[#4775A5]',
        },
        {
            to: '/admin/reports',
            icon: FileBarChart,
            title: 'Reports & analytics',
            description: 'Explore platform performance metrics',
            accent: 'bg-[#F0EAF8] text-[#7957A6]',
        },
        {
            to: '/admin/activity-logs',
            icon: Activity,
            title: 'Activity logs',
            description: 'Review administrative actions',
            accent: 'bg-[#FCEDE9] text-[#B96A55]',
        },
    ]

    const closeMobileSidebar = useCallback(() => {
        setMobileOpen(false)
    }, [])

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">
            <DashboardSidebar
                user={user}
                onLogout={handleLogout}
                mobileOpen={mobileOpen}
                onClose={closeMobileSidebar}
            />

            <main className="min-h-screen lg:pl-[270px]">
                <header className="sticky top-0 z-30 border-b border-[#E5EDE4] bg-[#FFFDF5]/95 backdrop-blur-md">
                    <div className="flex min-h-[82px] items-center justify-between gap-4 px-5 sm:px-8 lg:px-10">
                        <div className="flex items-center gap-3">
                            <button
                                type="button"
                                onClick={() => setMobileOpen(true)}
                                aria-label="Open navigation"
                                aria-expanded={mobileOpen}
                                aria-controls="admin-sidebar"
                                className="rounded-xl border border-[#E1EAE0] bg-white p-2.5 text-[#123D2B] lg:hidden"
                            >
                                <Menu size={20} />
                            </button>

                            <div>
                                <p className="text-xs font-semibold text-[#849087]">
                                    Krushi Saheli / Workspace
                                </p>
                                <h1 className="mt-0.5 font-display text-xl font-extrabold text-[#123D2B] sm:text-2xl">
                                    Admin Overview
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
                    {/* Hero */}
                    <section className="relative mb-8 overflow-hidden rounded-[26px] bg-[#123D2B] px-6 py-7 text-white shadow-[0_14px_35px_rgba(18,61,43,0.12)] sm:px-9 sm:py-9">
                        <div className="pointer-events-none absolute -right-12 -top-24 h-72 w-72 rounded-full border-[35px] border-white/[0.045]" />
                        <div className="pointer-events-none absolute -bottom-28 right-36 h-64 w-64 rounded-full border-[28px] border-white/[0.045]" />

                        <div className="relative flex flex-col justify-between gap-6 sm:flex-row sm:items-center">
                            <div className="max-w-2xl">
                                <div className="mb-3 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3 py-1.5 text-[11px] font-bold tracking-wide text-[#D6EBD5]">
                                    <Activity size={14} />
                                    PLATFORM CONTROL CENTER
                                </div>

                                <h2 className="font-display text-2xl font-extrabold leading-tight sm:text-3xl">
                                    Growing together, managing smarter.
                                </h2>

                                <p className="mt-3 max-w-xl text-sm leading-6 text-[#D5E5D8] sm:text-base">
                                    Monitor farmers, workers, agricultural opportunities and platform activity from one place.
                                </p>

                                <p className="mt-5 flex items-center gap-2 text-xs font-semibold text-[#B8D7BC]">
                                    <Leaf size={15} />
                                    Growing Together. Empowering Agriculture.
                                </p>
                            </div>

                            <button
                                type="button"
                                onClick={() => fetchDashboard(true)}
                                disabled={loading || refreshing}
                                className="inline-flex shrink-0 items-center justify-center gap-2 self-start rounded-xl border border-white/20 bg-white/10 px-4 py-3 text-sm font-bold text-white transition hover:bg-white/20 disabled:cursor-not-allowed disabled:opacity-60 sm:self-center"
                            >
                                <RefreshCw
                                    size={16}
                                    className={refreshing ? 'animate-spin' : ''}
                                />
                                {refreshing ? 'Refreshing...' : 'Refresh data'}
                            </button>
                        </div>
                    </section>

                    {/* Error */}
                    {error && (
                        <div
                            role="alert"
                            className="mb-7 flex flex-col gap-3 rounded-2xl border border-[#F0D2CA] bg-[#FFF3EF] p-5 sm:flex-row sm:items-center sm:justify-between"
                        >
                            <div className="flex items-start gap-3">
                                <AlertCircle size={20} className="mt-0.5 shrink-0 text-[#984C3E]" />

                                <div>
                                    <p className="font-bold text-[#984C3E]">
                                        Dashboard data unavailable
                                    </p>
                                    <p className="mt-1 text-sm text-[#9A6258]">
                                        {error}
                                    </p>
                                </div>
                            </div>

                            <button
                                type="button"
                                onClick={() => fetchDashboard(true)}
                                disabled={refreshing}
                                className="rounded-lg bg-[#984C3E] px-4 py-2.5 text-sm font-bold text-white hover:bg-[#78392F] disabled:opacity-60"
                            >
                                {refreshing ? 'Retrying...' : 'Try again'}
                            </button>
                        </div>
                    )}

                    {/* User statistics */}
                    <section className="mb-9">
                        <SectionHeading
                            eyebrow="Community overview"
                            title="User statistics"
                            description="A snapshot of registered farmers, workers and account activity."
                        />

                        {loading && !hasDashboardData ? (
                            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-5">
                                {Array.from({ length: 5 }).map((_, index) => (
                                    <div
                                        key={index}
                                        className="h-[145px] animate-pulse rounded-2xl border border-[#E5EDE4] bg-white"
                                    />
                                ))}
                            </div>
                        ) : hasDashboardData ? (
                            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-5">
                                {userMetrics.map((metric) => (
                                    <StatCard
                                        key={metric.title}
                                        {...metric}
                                    />
                                ))}
                            </div>
                        ) : (
                            <div className="rounded-2xl border border-[#E5EDE4] bg-white p-8 text-center">
                                <Users size={30} className="mx-auto text-[#A9B7AA]" />
                                <p className="mt-3 text-sm font-semibold text-[#647267]">
                                    User statistics will appear when dashboard data loads.
                                </p>
                            </div>
                        )}
                    </section>

                    {/* Job statistics */}
                    <section className="mb-9">
                        <SectionHeading
                            eyebrow="Marketplace overview"
                            title="Job statistics"
                            description="Track job listings across their current platform statuses."
                        />

                        {loading && !hasDashboardData ? (
                            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-5">
                                {Array.from({ length: 5 }).map((_, index) => (
                                    <div
                                        key={index}
                                        className="h-[145px] animate-pulse rounded-2xl border border-[#E5EDE4] bg-white"
                                    />
                                ))}
                            </div>
                        ) : hasDashboardData ? (
                            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-5">
                                {jobMetrics.map((metric) => (
                                    <StatCard
                                        key={metric.title}
                                        {...metric}
                                    />
                                ))}
                            </div>
                        ) : (
                            <div className="rounded-2xl border border-[#E5EDE4] bg-white p-8 text-center">
                                <BriefcaseBusiness size={30} className="mx-auto text-[#A9B7AA]" />
                                <p className="mt-3 text-sm font-semibold text-[#647267]">
                                    Job statistics will appear when dashboard data loads.
                                </p>
                            </div>
                        )}
                    </section>

                    {/* Distribution and account activity */}
                    {hasDashboardData && (
                        <section className="grid gap-6 xl:grid-cols-[1.1fr_0.9fr]">
                            <div className="rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-[0_3px_14px_rgba(18,61,43,0.035)] sm:p-6">
                                <SectionHeading
                                    eyebrow="Platform activity"
                                    title="Job distribution"
                                    description="Current breakdown of job listings by status."
                                />

                                <div className="space-y-5">
                                    <MetricRow
                                        label="Open jobs"
                                        value={dashboard.openJobs}
                                        total={jobTotal}
                                        color="bg-[#E5F5EC] text-[#238B45]"
                                        icon={CircleDot}
                                    />

                                    <MetricRow
                                        label="Filled jobs"
                                        value={dashboard.filledJobs}
                                        total={jobTotal}
                                        color="bg-[#E8F5E9] text-[#238B45]"
                                        icon={CheckCircle2}
                                    />

                                    <MetricRow
                                        label="Closed jobs"
                                        value={dashboard.closedJobs}
                                        total={jobTotal}
                                        color="bg-[#F1F0EA] text-[#7C806E]"
                                        icon={CircleOff}
                                    />

                                    <MetricRow
                                        label="Cancelled jobs"
                                        value={dashboard.cancelledJobs}
                                        total={jobTotal}
                                        color="bg-[#FCEDE9] text-[#B96A55]"
                                        icon={Ban}
                                    />

                                    <div className="flex items-center justify-between border-t border-[#EDF1EA] pt-4">
                                        <span className="text-sm font-bold text-[#536156]">
                                            Total job listings
                                        </span>
                                        <span className="font-display text-lg font-extrabold text-[#123D2B]">
                                            {formatNumber(jobTotal)}
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <div className="rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-[0_3px_14px_rgba(18,61,43,0.035)] sm:p-6">
                                <SectionHeading
                                    eyebrow="Community health"
                                    title="Account activity"
                                    description="Enabled and disabled accounts across the platform."
                                />

                                <div className="mb-6 grid grid-cols-2 gap-3">
                                    <div className="rounded-xl bg-[#EFF7EE] p-4">
                                        <div className="flex items-center gap-2 text-[#238B45]">
                                            <UserCheck size={17} />
                                            <span className="text-xs font-bold">
                                                Active
                                            </span>
                                        </div>

                                        <p className="mt-3 font-display text-2xl font-extrabold text-[#123D2B]">
                                            {formatNumber(dashboard.activeUsers)}
                                        </p>
                                    </div>

                                    <div className="rounded-xl bg-[#FCF0EC] p-4">
                                        <div className="flex items-center gap-2 text-[#B96A55]">
                                            <UserX size={17} />
                                            <span className="text-xs font-bold">
                                                Inactive
                                            </span>
                                        </div>

                                        <p className="mt-3 font-display text-2xl font-extrabold text-[#123D2B]">
                                            {formatNumber(dashboard.inactiveUsers)}
                                        </p>
                                    </div>
                                </div>

                                <MetricRow
                                    label="Active accounts"
                                    value={dashboard.activeUsers}
                                    total={userTotal}
                                    color="bg-[#E5F5EC] text-[#238B45]"
                                    icon={UserCheck}
                                />

                                <div className="mt-5">
                                    <MetricRow
                                        label="Inactive accounts"
                                        value={dashboard.inactiveUsers}
                                        total={userTotal}
                                        color="bg-[#FCEDE9] text-[#B96A55]"
                                        icon={UserX}
                                    />
                                </div>

                                <div className="mt-6 flex items-center justify-between border-t border-[#EDF1EA] pt-4">
                                    <span className="text-sm font-bold text-[#536156]">
                                        Total applications
                                    </span>

                                    <span className="font-display text-xl font-extrabold text-[#123D2B]">
                                        {formatNumber(dashboard.totalApplications)}
                                    </span>
                                </div>
                            </div>
                        </section>
                    )}

                    {/* Quick navigation */}
                    <section className="mt-9">
                        <SectionHeading
                            eyebrow="Workspace shortcuts"
                            title="Quick actions"
                            description="Navigate directly to the main administration modules."
                        />

                        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
                            {quickActions.map((action) => (
                                <QuickAction
                                    key={action.to}
                                    {...action}
                                />
                            ))}
                        </div>
                    </section>

                    <footer className="mt-10 border-t border-[#E4ECE2] pt-5 text-center">
                        <p className="text-xs font-medium text-[#89948B]">
                            Krushi Saheli · Growing Together. Empowering Agriculture.
                        </p>
                    </footer>
                </div>
            </main>
        </div>
    )
}
