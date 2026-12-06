
import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
    LayoutDashboard,
    Users,
    BriefcaseBusiness,
    FileText,
    ChartNoAxesCombined,
    Sprout,
    RefreshCw,
    LogOut,
    Menu,
    X,
    UserRound,
    ShieldCheck,
    Activity,
    TrendingUp,
    CheckCircle2,
    Clock3,
    Wallet,
    IndianRupee,
    CircleDot,
    CircleOff,
    Ban,
    UserCheck,
    UserX,
    ClipboardList,
    ArrowUpRight,
    Leaf,
    AlertCircle,
} from 'lucide-react'

import {
    ResponsiveContainer,
    PieChart,
    Pie,
    Cell,
    Tooltip,
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
} from 'recharts'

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
        icon: FileText,
    },
    {
        label: 'Reports & Analytics',
        path: '/admin/reports',
        icon: ChartNoAxesCombined,
        active: true,
    },
]

const COLORS = {
    green: '#238B45',
    darkGreen: '#123D2B',
    lightGreen: '#83BD79',
    blue: '#5B8DB8',
    yellow: '#C3A64B',
    red: '#C87560',
    grey: '#9AA59B',
    purple: '#8B78B8',
}

const numberFormatter = new Intl.NumberFormat('en-IN')

function formatNumber(value) {
    return numberFormatter.format(Number(value) || 0)
}

function formatCurrency(value) {
    return `₹${new Intl.NumberFormat('en-IN', {
        maximumFractionDigits: 2,
        minimumFractionDigits: 2,
    }).format(Number(value) || 0)}`
}

function percentage(value, total) {
    if (!Number(total)) return 0
    return Math.round((Number(value || 0) / Number(total)) * 100)
}

function Sidebar({ user, onLogout, mobileOpen, onClose }) {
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
                </div>

                <div className="mx-5 mt-8 rounded-2xl border border-[#DCEBDD] bg-[#F0F7ED] p-4">
                    <div className="flex items-center gap-2 text-[#238B45]">
                        <ShieldCheck size={17} />
                        <span className="text-xs font-extrabold">
                            Platform analytics
                        </span>
                    </div>

                    <p className="mt-2 text-xs leading-5 text-[#657468]">
                        Understand platform performance, employment activity and financial records.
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
                <p className="mt-1 text-sm leading-5 text-[#77847A]">
                    {description}
                </p>
            )}
        </div>
    )
}

function SummaryCard({ title, value, description, icon: Icon, accent }) {
    return (
        <article className="rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-[0_3px_14px_rgba(18,61,43,0.035)] transition duration-200 hover:-translate-y-1 hover:shadow-[0_12px_28px_rgba(18,61,43,0.08)]">
            <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                    <p className="text-sm font-semibold text-[#68766C]">
                        {title}
                    </p>

                    <p className="mt-3 break-words font-display text-2xl font-extrabold tracking-tight text-[#123D2B] sm:text-3xl">
                        {value}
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

function ChartCard({ children, className = '' }) {
    return (
        <div className={`rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-[0_3px_14px_rgba(18,61,43,0.035)] sm:p-6 ${className}`}>
            {children}
        </div>
    )
}

function MetricBar({ label, value, total, color = COLORS.green }) {
    const amount = Number(value) || 0
    const percent = percentage(amount, total)

    return (
        <div>
            <div className="mb-2 flex items-center justify-between gap-3">
                <span className="text-sm font-semibold text-[#536156]">
                    {label}
                </span>

                <div className="flex items-center gap-2">
                    <span className="text-sm font-extrabold tabular-nums text-[#26332B]">
                        {formatNumber(amount)}
                    </span>
                    <span className="w-10 text-right text-xs font-semibold text-[#89948B]">
                        {percent}%
                    </span>
                </div>
            </div>

            <div className="h-2 overflow-hidden rounded-full bg-[#EDF2EA]">
                <div
                    className="h-full rounded-full transition-all duration-700"
                    style={{
                        width: `${percent}%`,
                        backgroundColor: color,
                    }}
                />
            </div>
        </div>
    )
}

function ChartTooltip({ active, payload, label }) {
    if (!active || !payload?.length) return null

    return (
        <div className="rounded-xl border border-[#E5EDE4] bg-white px-3 py-2.5 shadow-lg">
            <p className="text-xs font-bold text-[#536156]">
                {label || payload[0].name}
            </p>

            <p className="mt-1 text-sm font-extrabold text-[#123D2B]">
                {formatNumber(payload[0].value)}
            </p>
        </div>
    )
}

function DistributionChart({ data }) {
    const chartData = data.filter((item) => Number(item.value) > 0)

    if (chartData.length === 0) {
        return (
            <div className="flex h-[240px] items-center justify-center text-sm text-[#89948B]">
                No records available yet.
            </div>
        )
    }

    return (
        <div className="grid items-center gap-5 sm:grid-cols-[1fr_1fr]">
            <div className="h-[240px] min-w-0">
                <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                        <Pie
                            data={chartData}
                            dataKey="value"
                            nameKey="name"
                            cx="50%"
                            cy="50%"
                            innerRadius={62}
                            outerRadius={95}
                            paddingAngle={3}
                            stroke="none"
                        >
                            {chartData.map((entry) => (
                                <Cell
                                    key={entry.name}
                                    fill={entry.color}
                                />
                            ))}
                        </Pie>

                        <Tooltip content={<ChartTooltip />} />
                    </PieChart>
                </ResponsiveContainer>
            </div>

            <div className="space-y-3">
                {data.map((item) => (
                    <div
                        key={item.name}
                        className="flex items-center justify-between gap-3"
                    >
                        <div className="flex min-w-0 items-center gap-2">
                            <span
                                className="h-2.5 w-2.5 shrink-0 rounded-full"
                                style={{ backgroundColor: item.color }}
                            />

                            <span className="truncate text-xs font-semibold text-[#68766C]">
                                {item.name}
                            </span>
                        </div>

                        <span className="text-xs font-extrabold tabular-nums text-[#26332B]">
                            {formatNumber(item.value)}
                        </span>
                    </div>
                ))}
            </div>
        </div>
    )
}

function LoadingPanel() {
    return (
        <div className="space-y-7">
            <div className="h-36 animate-pulse rounded-[26px] bg-[#DDEBDD]" />

            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
                {Array.from({ length: 4 }).map((_, index) => (
                    <div
                        key={index}
                        className="h-36 animate-pulse rounded-2xl border border-[#E5EDE4] bg-white"
                    />
                ))}
            </div>

            <div className="grid gap-6 xl:grid-cols-2">
                {Array.from({ length: 4 }).map((_, index) => (
                    <div
                        key={index}
                        className="h-[330px] animate-pulse rounded-2xl border border-[#E5EDE4] bg-white"
                    />
                ))}
            </div>
        </div>
    )
}

export default function ReportsAnalytics() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const [analytics, setAnalytics] = useState(null)
    const [loading, setLoading] = useState(true)
    const [refreshing, setRefreshing] = useState(false)
    const [error, setError] = useState('')
    const [mobileOpen, setMobileOpen] = useState(false)

    const fetchAnalytics = useCallback(async (isRefresh = false) => {
        if (isRefresh) {
            setRefreshing(true)
        } else {
            setLoading(true)
        }

        setError('')

        try {
            const response = await apiClient.get('/admin/analytics')
            setAnalytics(response.data)
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to load analytics. Please try again.',
            )
        } finally {
            setLoading(false)
            setRefreshing(false)
        }
    }, [])

    useEffect(() => {
        fetchAnalytics()
    }, [fetchAnalytics])

    const userData = useMemo(() => {
        if (!analytics) return []

        return [
            {
                name: 'Farmers',
                value: Number(analytics.totalFarmers) || 0,
                color: COLORS.green,
            },
            {
                name: 'Workers',
                value: Number(analytics.totalWorkers) || 0,
                color: COLORS.blue,
            },
        ]
    }, [analytics])

    const jobData = useMemo(() => {
        if (!analytics) return []

        return [
            { name: 'Open', value: Number(analytics.openJobs) || 0, color: COLORS.green },
            { name: 'Filled', value: Number(analytics.filledJobs) || 0, color: COLORS.blue },
            { name: 'Closed', value: Number(analytics.closedJobs) || 0, color: COLORS.yellow },
            { name: 'Cancelled', value: Number(analytics.cancelledJobs) || 0, color: COLORS.red },
        ]
    }, [analytics])

    const applicationData = useMemo(() => {
        if (!analytics) return []

        return [
            { name: 'Pending', value: Number(analytics.pendingApplications) || 0, color: COLORS.yellow },
            { name: 'Accepted', value: Number(analytics.acceptedApplications) || 0, color: COLORS.green },
            { name: 'Rejected', value: Number(analytics.rejectedApplications) || 0, color: COLORS.red },
            { name: 'Withdrawn', value: Number(analytics.withdrawnApplications) || 0, color: COLORS.grey },
        ]
    }, [analytics])

    const employmentData = useMemo(() => {
        if (!analytics) return []

        return [
            { name: 'In progress', value: Number(analytics.inProgressEmployments) || 0, color: COLORS.blue },
            { name: 'Farmer confirmed', value: Number(analytics.farmerConfirmedEmployments) || 0, color: COLORS.yellow },
            { name: 'Worker confirmed', value: Number(analytics.workerConfirmedEmployments) || 0, color: COLORS.purple },
            { name: 'Completed', value: Number(analytics.completedEmployments) || 0, color: COLORS.green },
        ]
    }, [analytics])

    const employmentBarData = useMemo(() => {
        if (!analytics) return []

        return employmentData.map((item) => ({
            name: item.name,
            records: item.value,
        }))
    }, [analytics, employmentData])

    const paymentData = useMemo(() => {
        if (!analytics) return []

        return [
            { name: 'Paid', value: Number(analytics.paidPayments) || 0, color: COLORS.green },
            { name: 'Pending', value: Number(analytics.pendingPayments) || 0, color: COLORS.yellow },
        ]
    }, [analytics])

    const handleLogout = () => {
        logout()
        navigate('/login', { replace: true })
    }

    if (loading && !analytics) {
        return (
            <div className="min-h-screen bg-[#F5FAF4]">
                <Sidebar
                    user={user}
                    onLogout={handleLogout}
                    mobileOpen={mobileOpen}
                    onClose={() => setMobileOpen(false)}
                />

                <main className="min-h-screen px-5 py-7 lg:ml-[270px] sm:px-8 lg:px-10">
                    <LoadingPanel />
                </main>
            </div>
        )
    }

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">
            <Sidebar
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
                                className="rounded-xl border border-[#E1EAE0] bg-white p-2.5 text-[#123D2B] lg:hidden"
                                aria-label="Open navigation"
                            >
                                <Menu size={20} />
                            </button>

                            <div>
                                <p className="text-xs font-semibold text-[#849087]">
                                    Krushi Saheli / Workspace
                                </p>

                                <h1 className="mt-0.5 font-display text-xl font-extrabold text-[#123D2B] sm:text-2xl">
                                    Reports & Analytics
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
                    <section className="relative mb-8 overflow-hidden rounded-[26px] bg-[#123D2B] px-6 py-7 text-white shadow-[0_14px_35px_rgba(18,61,43,0.12)] sm:px-9 sm:py-9">
                        <div className="pointer-events-none absolute -right-12 -top-24 h-72 w-72 rounded-full border-[35px] border-white/[0.045]" />
                        <div className="pointer-events-none absolute -bottom-28 right-36 h-64 w-64 rounded-full border-[28px] border-white/[0.045]" />

                        <div className="relative flex flex-col justify-between gap-6 sm:flex-row sm:items-center">
                            <div className="max-w-2xl">
                                <div className="mb-3 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3 py-1.5 text-[11px] font-bold tracking-wide text-[#D6EBD5]">
                                    <Activity size={14} />
                                    PLATFORM INTELLIGENCE
                                </div>

                                <h2 className="font-display text-2xl font-extrabold leading-tight sm:text-3xl">
                                    Insights that help us grow stronger.
                                </h2>

                                <p className="mt-3 max-w-xl text-sm leading-6 text-[#D5E5D8] sm:text-base">
                                    Understand community growth, agricultural opportunities, employment progress and payment activity.
                                </p>

                                <p className="mt-5 flex items-center gap-2 text-xs font-semibold text-[#B8D7BC]">
                                    <Leaf size={15} />
                                    Growing Together. Empowering Agriculture.
                                </p>
                            </div>

                            <button
                                type="button"
                                onClick={() => fetchAnalytics(true)}
                                disabled={refreshing}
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

                    {error && (
                        <div className="mb-7 flex flex-col gap-3 rounded-2xl border border-[#F0D2CA] bg-[#FFF3EF] p-5 sm:flex-row sm:items-center sm:justify-between">
                            <div className="flex items-start gap-3">
                                <AlertCircle size={20} className="mt-0.5 shrink-0 text-[#984C3E]" />

                                <div>
                                    <p className="font-bold text-[#984C3E]">
                                        Analytics data unavailable
                                    </p>
                                    <p className="mt-1 text-sm text-[#9A6258]">
                                        {error}
                                    </p>
                                </div>
                            </div>

                            <button
                                type="button"
                                onClick={() => fetchAnalytics(true)}
                                className="rounded-lg bg-[#984C3E] px-4 py-2.5 text-sm font-bold text-white hover:bg-[#78392F]"
                            >
                                Try again
                            </button>
                        </div>
                    )}

                    {analytics && (
                        <>
                            <section className="mb-9">
                                <SectionHeading
                                    eyebrow="Platform overview"
                                    title="Key performance indicators"
                                    description="A consolidated view of the platform's current activity."
                                />

                                <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
                                    <SummaryCard
                                        title="Total Users"
                                        value={formatNumber(analytics.totalUsers)}
                                        description={`${formatNumber(analytics.totalFarmers)} farmers · ${formatNumber(analytics.totalWorkers)} workers`}
                                        icon={Users}
                                        accent="bg-[#E8F5E9] text-[#238B45]"
                                    />

                                    <SummaryCard
                                        title="Total Jobs"
                                        value={formatNumber(analytics.totalJobs)}
                                        description={`${formatNumber(analytics.openJobs)} currently open`}
                                        icon={BriefcaseBusiness}
                                        accent="bg-[#E9F1FA] text-[#4775A5]"
                                    />

                                    <SummaryCard
                                        title="Applications"
                                        value={formatNumber(analytics.totalApplications)}
                                        description={`${formatNumber(analytics.pendingApplications)} awaiting review`}
                                        icon={ClipboardList}
                                        accent="bg-[#F7F2E2] text-[#9C8139]"
                                    />

                                    <SummaryCard
                                        title="Completed Employments"
                                        value={formatNumber(analytics.completedEmployments)}
                                        description={`${formatNumber(analytics.totalEmployments)} total employment records`}
                                        icon={CheckCircle2}
                                        accent="bg-[#E5F5EC] text-[#238B45]"
                                    />
                                </div>
                            </section>

                            <section className="mb-9">
                                <SectionHeading
                                    eyebrow="Community insights"
                                    title="User analytics"
                                    description="Understand the distribution and account activity of the platform community."
                                />

                                <div className="grid gap-6 xl:grid-cols-2">
                                    <ChartCard>
                                        <SectionHeading
                                            eyebrow="Community composition"
                                            title="Farmers vs workers"
                                            description="Distribution of users by platform role."
                                        />

                                        <DistributionChart data={userData} />

                                        <div className="mt-5 grid grid-cols-2 gap-3 border-t border-[#EDF1EA] pt-4">
                                            <div>
                                                <p className="text-xs font-semibold text-[#849087]">
                                                    Farmers
                                                </p>
                                                <p className="mt-1 font-display text-xl font-extrabold text-[#123D2B]">
                                                    {percentage(analytics.totalFarmers, analytics.totalUsers)}%
                                                </p>
                                            </div>

                                            <div>
                                                <p className="text-xs font-semibold text-[#849087]">
                                                    Workers
                                                </p>
                                                <p className="mt-1 font-display text-xl font-extrabold text-[#123D2B]">
                                                    {percentage(analytics.totalWorkers, analytics.totalUsers)}%
                                                </p>
                                            </div>
                                        </div>
                                    </ChartCard>

                                    <ChartCard>
                                        <SectionHeading
                                            eyebrow="Account health"
                                            title="User account activity"
                                            description="Enabled and disabled accounts."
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
                                                    {formatNumber(analytics.activeUsers)}
                                                </p>

                                                <p className="mt-1 text-xs text-[#748174]">
                                                    {percentage(analytics.activeUsers, analytics.totalUsers)}% of users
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
                                                    {formatNumber(analytics.inactiveUsers)}
                                                </p>

                                                <p className="mt-1 text-xs text-[#748174]">
                                                    {percentage(analytics.inactiveUsers, analytics.totalUsers)}% of users
                                                </p>
                                            </div>
                                        </div>

                                        <MetricBar
                                            label="Active accounts"
                                            value={analytics.activeUsers}
                                            total={analytics.totalUsers}
                                            color={COLORS.green}
                                        />

                                        <div className="mt-5">
                                            <MetricBar
                                                label="Inactive accounts"
                                                value={analytics.inactiveUsers}
                                                total={analytics.totalUsers}
                                                color={COLORS.red}
                                            />
                                        </div>
                                    </ChartCard>
                                </div>
                            </section>

                            <section className="mb-9">
                                <SectionHeading
                                    eyebrow="Marketplace insights"
                                    title="Job and application analytics"
                                    description="Track agricultural opportunities and how workers engage with them."
                                />

                                <div className="grid gap-6 xl:grid-cols-2">
                                    <ChartCard>
                                        <SectionHeading
                                            eyebrow="Job distribution"
                                            title="Listings by status"
                                            description="Current status of all job listings."
                                        />

                                        <DistributionChart data={jobData} />

                                        <div className="mt-5 space-y-4 border-t border-[#EDF1EA] pt-5">
                                            {jobData.map((item) => (
                                                <MetricBar
                                                    key={item.name}
                                                    label={item.name}
                                                    value={item.value}
                                                    total={analytics.totalJobs}
                                                    color={item.color}
                                                />
                                            ))}
                                        </div>
                                    </ChartCard>

                                    <ChartCard>
                                        <SectionHeading
                                            eyebrow="Application activity"
                                            title="Application status"
                                            description="Breakdown of submitted worker applications."
                                        />

                                        <DistributionChart data={applicationData} />

                                        <div className="mt-5 space-y-4 border-t border-[#EDF1EA] pt-5">
                                            {applicationData.map((item) => (
                                                <MetricBar
                                                    key={item.name}
                                                    label={item.name}
                                                    value={item.value}
                                                    total={analytics.totalApplications}
                                                    color={item.color}
                                                />
                                            ))}
                                        </div>
                                    </ChartCard>
                                </div>
                            </section>

                            <section className="mb-9">
                                <SectionHeading
                                    eyebrow="Employment insights"
                                    title="Employment completion analytics"
                                    description="Monitor the progress of employment confirmations between farmers and workers."
                                />

                                <ChartCard>
                                    <div className="grid gap-7 lg:grid-cols-[1.15fr_0.85fr]">
                                        <div>
                                            <SectionHeading
                                                eyebrow="Employment lifecycle"
                                                title="Records by stage"
                                                description="Number of employment records at each confirmation stage."
                                            />

                                            <div className="h-[300px] min-w-0">
                                                <ResponsiveContainer width="100%" height="100%">
                                                    <BarChart
                                                        data={employmentBarData}
                                                        layout="vertical"
                                                        margin={{
                                                            top: 5,
                                                            right: 20,
                                                            left: 12,
                                                            bottom: 5,
                                                        }}
                                                    >
                                                        <CartesianGrid
                                                            strokeDasharray="3 3"
                                                            horizontal={false}
                                                            stroke="#E8EEE5"
                                                        />

                                                        <XAxis
                                                            type="number"
                                                            allowDecimals={false}
                                                            tick={{ fill: '#849087', fontSize: 11 }}
                                                            axisLine={false}
                                                            tickLine={false}
                                                        />

                                                        <YAxis
                                                            type="category"
                                                            dataKey="name"
                                                            width={125}
                                                            tick={{ fill: '#68766C', fontSize: 11 }}
                                                            axisLine={false}
                                                            tickLine={false}
                                                        />

                                                        <Tooltip content={<ChartTooltip />} />

                                                        <Bar
                                                            dataKey="records"
                                                            name="Employment records"
                                                            fill={COLORS.green}
                                                            radius={[0, 7, 7, 0]}
                                                            barSize={25}
                                                        />
                                                    </BarChart>
                                                </ResponsiveContainer>
                                            </div>
                                        </div>

                                        <div>
                                            <SectionHeading
                                                eyebrow="Progress summary"
                                                title="Employment stages"
                                                description="Current record counts by confirmation status."
                                            />

                                            <div className="space-y-5">
                                                {employmentData.map((item) => (
                                                    <MetricBar
                                                        key={item.name}
                                                        label={item.name}
                                                        value={item.value}
                                                        total={analytics.totalEmployments}
                                                        color={item.color}
                                                    />
                                                ))}
                                            </div>

                                            <div className="mt-7 rounded-xl bg-[#EFF7EE] p-4">
                                                <p className="text-xs font-bold text-[#68766C]">
                                                    Total employment records
                                                </p>

                                                <p className="mt-2 font-display text-3xl font-extrabold text-[#123D2B]">
                                                    {formatNumber(analytics.totalEmployments)}
                                                </p>

                                                <p className="mt-1 text-xs text-[#748174]">
                                                    {percentage(analytics.completedEmployments, analytics.totalEmployments)}% completed
                                                </p>
                                            </div>
                                        </div>
                                    </div>
                                </ChartCard>
                            </section>

                            <section className="mb-9">
                                <SectionHeading
                                    eyebrow="Financial insights"
                                    title="Payment analytics"
                                    description="A consolidated view of recorded worker payments and outstanding amounts."
                                />

                                <div className="mb-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
                                    <SummaryCard
                                        title="Total Payment Value"
                                        value={formatCurrency(analytics.totalPaymentAmount)}
                                        description={`${formatNumber(analytics.totalPayments)} payment records`}
                                        icon={Wallet}
                                        accent="bg-[#E9F1FA] text-[#4775A5]"
                                    />

                                    <SummaryCard
                                        title="Paid Amount"
                                        value={formatCurrency(analytics.paidPaymentAmount)}
                                        description={`${formatNumber(analytics.paidPayments)} paid records`}
                                        icon={CheckCircle2}
                                        accent="bg-[#E5F5EC] text-[#238B45]"
                                    />

                                    <SummaryCard
                                        title="Pending Amount"
                                        value={formatCurrency(analytics.pendingPaymentAmount)}
                                        description={`${formatNumber(analytics.pendingPayments)} pending records`}
                                        icon={Clock3}
                                        accent="bg-[#F7F2E2] text-[#9C8139]"
                                    />

                                    <SummaryCard
                                        title="Payment Records"
                                        value={formatNumber(analytics.totalPayments)}
                                        description="All recorded payments"
                                        icon={IndianRupee}
                                        accent="bg-[#F1ECF8] text-[#8B78B8]"
                                    />
                                </div>

                                <div className="grid gap-6 xl:grid-cols-2">
                                    <ChartCard>
                                        <SectionHeading
                                            eyebrow="Payment status"
                                            title="Paid vs pending"
                                            description="Distribution of payment records by status."
                                        />

                                        <DistributionChart data={paymentData} />
                                    </ChartCard>

                                    <ChartCard>
                                        <SectionHeading
                                            eyebrow="Financial breakdown"
                                            title="Payment amount overview"
                                            description="Comparison of paid and outstanding amounts."
                                        />

                                        <div className="space-y-6">
                                            <div>
                                                <div className="mb-2 flex items-center justify-between gap-3">
                                                    <span className="text-sm font-semibold text-[#536156]">
                                                        Paid amount
                                                    </span>

                                                    <span className="text-sm font-extrabold text-[#123D2B]">
                                                        {formatCurrency(analytics.paidPaymentAmount)}
                                                    </span>
                                                </div>

                                                <div className="h-3 overflow-hidden rounded-full bg-[#EDF2EA]">
                                                    <div
                                                        className="h-full rounded-full bg-[#238B45] transition-all duration-700"
                                                        style={{
                                                            width: `${percentage(
                                                                analytics.paidPaymentAmount,
                                                                analytics.totalPaymentAmount,
                                                            )}%`,
                                                        }}
                                                    />
                                                </div>
                                            </div>

                                            <div>
                                                <div className="mb-2 flex items-center justify-between gap-3">
                                                    <span className="text-sm font-semibold text-[#536156]">
                                                        Pending amount
                                                    </span>

                                                    <span className="text-sm font-extrabold text-[#123D2B]">
                                                        {formatCurrency(analytics.pendingPaymentAmount)}
                                                    </span>
                                                </div>

                                                <div className="h-3 overflow-hidden rounded-full bg-[#EDF2EA]">
                                                    <div
                                                        className="h-full rounded-full bg-[#C3A64B] transition-all duration-700"
                                                        style={{
                                                            width: `${percentage(
                                                                analytics.pendingPaymentAmount,
                                                                analytics.totalPaymentAmount,
                                                            )}%`,
                                                        }}
                                                    />
                                                </div>
                                            </div>

                                            <div className="rounded-xl border border-[#E5EDE4] bg-[#F8FAF6] p-4">
                                                <div className="flex items-center justify-between gap-3">
                                                    <span className="text-sm font-bold text-[#536156]">
                                                        Total recorded value
                                                    </span>

                                                    <span className="font-display text-lg font-extrabold text-[#123D2B]">
                                                        {formatCurrency(analytics.totalPaymentAmount)}
                                                    </span>
                                                </div>

                                                <p className="mt-2 text-xs leading-5 text-[#89948B]">
                                                    Based on payment records stored in the platform. Pending amounts are not confirmed receipts.
                                                </p>
                                            </div>
                                        </div>
                                    </ChartCard>
                                </div>
                            </section>

                            <section className="grid gap-4 sm:grid-cols-2">
                                <Link
                                    to="/admin/dashboard"
                                    className="group flex items-center justify-between gap-4 rounded-2xl border border-[#DCEBDD] bg-[#F0F7ED] p-5 transition hover:border-[#A9CDAA] hover:bg-[#E8F3E5]"
                                >
                                    <div className="flex items-center gap-3">
                                        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-white text-[#238B45]">
                                            <LayoutDashboard size={21} />
                                        </div>

                                        <div>
                                            <p className="font-extrabold text-[#123D2B]">
                                                Admin overview
                                            </p>

                                            <p className="mt-1 text-xs text-[#748174]">
                                                Return to the platform dashboard
                                            </p>
                                        </div>
                                    </div>

                                    <ArrowUpRight
                                        size={20}
                                        className="text-[#238B45] transition group-hover:-translate-y-1 group-hover:translate-x-1"
                                    />
                                </Link>

                                <Link
                                    to="/admin/applications"
                                    className="group flex items-center justify-between gap-4 rounded-2xl border border-[#E6E7D8] bg-[#F7F7EC] p-5 transition hover:border-[#D3D4B2] hover:bg-[#F1F2E2]"
                                >
                                    <div className="flex items-center gap-3">
                                        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-white text-[#7B873C]">
                                            <FileText size={21} />
                                        </div>

                                        <div>
                                            <p className="font-extrabold text-[#123D2B]">
                                                Application monitoring
                                            </p>

                                            <p className="mt-1 text-xs text-[#748174]">
                                                Review individual applications
                                            </p>
                                        </div>
                                    </div>

                                    <ArrowUpRight
                                        size={20}
                                        className="text-[#7B873C] transition group-hover:-translate-y-1 group-hover:translate-x-1"
                                    />
                                </Link>
                            </section>
                        </>
                    )}

                    {!analytics && !loading && !error && (
                        <div className="rounded-2xl border border-[#E5EDE4] bg-white p-10 text-center">
                            <ChartNoAxesCombined
                                size={38}
                                className="mx-auto text-[#238B45]"
                            />

                            <h2 className="mt-4 font-display text-xl font-extrabold text-[#123D2B]">
                                No analytics available
                            </h2>

                            <p className="mt-2 text-sm text-[#77847A]">
                                There is no platform data to display yet.
                            </p>
                        </div>
                    )}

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
