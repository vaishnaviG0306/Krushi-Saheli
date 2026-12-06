
import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import {
    LayoutDashboard,
    BriefcaseBusiness,
    ClipboardList,
    Wallet,
    UserRound,
    Bell,
    LogOut,
    Menu,
    X,
    ArrowUpRight,
    Sprout,
    ChevronRight,
    ShieldCheck,
    TrendingUp,
    Leaf,
    RefreshCw,
    AlertCircle,
    CalendarDays,
} from 'lucide-react'

import { useAuth } from '../../context/AuthContext'
import apiClient from '../../services/api/apiClient'
import Logo from '../../components/common/Logo'

const sidebarLinks = [
    { label: 'Overview', icon: LayoutDashboard, path: '/worker/dashboard' },
    { label: 'Find Jobs', icon: BriefcaseBusiness, path: '/jobs' },
    { label: 'My Applications', icon: ClipboardList, path: '/worker/applications' },
    { label: 'Attendance', icon: CalendarDays, path: '/worker/attendance' },
    { label: 'Earnings', icon: Wallet, path: '/worker/payments' },
    { label: 'My Profile', icon: UserRound, path: '/worker/profile' },
]

function getActiveLink(pathname) {
    if (pathname === '/jobs') return 'Find Jobs'
    if (pathname.startsWith('/worker/applications')) return 'My Applications'
    if (pathname.startsWith('/worker/attendance')) return 'Attendance'
    if (pathname.startsWith('/worker/payments')) return 'Earnings'
    if (pathname.startsWith('/worker/profile')) return 'My Profile'
    if (pathname.startsWith('/worker/dashboard')) return 'Overview'

    return 'Overview'
}

function formatDate(dateValue) {
    if (!dateValue) return 'Date unavailable'

    const date = new Date(dateValue)

    if (Number.isNaN(date.getTime())) return 'Date unavailable'

    return date.toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}

function formatCurrency(amount) {
    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    }).format(Number(amount) || 0)
}

function getStatusStyle(status) {
    switch (status) {
        case 'ACCEPTED':
            return 'bg-green-100 text-green-700'
        case 'REJECTED':
            return 'bg-red-100 text-red-700'
        case 'WITHDRAWN':
            return 'bg-gray-100 text-gray-600'
        case 'PENDING':
        default:
            return 'bg-amber-100 text-amber-700'
    }
}

function Sidebar({
                     activeLink,
                     setActiveLink,
                     onLogout,
                     mobileOpen,
                     setMobileOpen,
                     navigate,
                 }) {
    return (
        <>
            {mobileOpen && (
                <button
                    type="button"
                    aria-label="Close sidebar"
                    onClick={() => setMobileOpen(false)}
                    className="fixed inset-0 z-40 bg-black/40 lg:hidden"
                />
            )}

            <aside
                className={`fixed inset-y-0 left-0 z-50 flex w-[270px] flex-col border-r border-[#E7EEE6] bg-white transition-transform duration-300 lg:translate-x-0 ${
                    mobileOpen ? 'translate-x-0' : '-translate-x-full'
                }`}
            >
                <div className="flex h-20 items-center border-b border-[#EDF1EA] px-6">
                    <Logo compact />

                    <button
                        type="button"
                        onClick={() => setMobileOpen(false)}
                        className="ml-auto rounded-lg p-2 text-[#647267] hover:bg-[#F5FAF4] lg:hidden"
                        aria-label="Close menu"
                    >
                        <X size={20} />
                    </button>
                </div>

                <div className="px-5 pt-7">
                    <p className="mb-4 px-3 text-[10px] font-extrabold uppercase tracking-[0.18em] text-[#9AA69B]">
                        Workspace
                    </p>

                    <nav className="space-y-1">
                        {sidebarLinks.map((item) => {
                            const Icon = item.icon
                            const isActive = activeLink === item.label

                            return (
                                <button
                                    type="button"
                                    key={item.label}
                                    onClick={() => {
                                        setMobileOpen(false)
                                        setActiveLink(item.label)
                                        navigate(item.path)
                                    }}
                                    className={`flex w-full items-center gap-3 rounded-xl px-3.5 py-3 text-left text-sm font-semibold transition-all ${
                                        isActive
                                            ? 'bg-[#E8F5E9] text-[#1D783A]'
                                            : 'text-[#68766A] hover:bg-[#F5FAF4] hover:text-[#123D2B]'
                                    }`}
                                >
                                    <Icon
                                        size={19}
                                        strokeWidth={isActive ? 2.3 : 1.8}
                                    />

                                    {item.label}

                                    {isActive && (
                                        <span className="ml-auto h-1.5 w-1.5 rounded-full bg-[#238B45]" />
                                    )}
                                </button>
                            )
                        })}
                    </nav>
                </div>

                <div className="mt-auto px-5 pb-6">
                    <div className="mb-4 rounded-2xl bg-[#F5FAF4] p-4">
                        <div className="mb-2 flex h-9 w-9 items-center justify-center rounded-xl bg-white text-[#238B45]">
                            <ShieldCheck size={20} />
                        </div>

                        <p className="text-sm font-bold text-[#123D2B]">
                            Your safety matters
                        </p>

                        <p className="mt-1 text-xs leading-5 text-[#758276]">
                            Keep your profile updated and report suspicious activity.
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={onLogout}
                        className="flex w-full items-center gap-3 rounded-xl px-3.5 py-3 text-sm font-semibold text-[#A34D45] transition-colors hover:bg-red-50"
                    >
                        <LogOut size={19} />
                        Sign out
                    </button>
                </div>
            </aside>
        </>
    )
}

function SummaryCard({ icon: Icon, label, value, description, accent }) {
    return (
        <div className="rounded-2xl border border-[#E8EFE7] bg-white p-5 transition-all duration-300 hover:-translate-y-1 hover:shadow-lg hover:shadow-[#123D2B]/5 sm:p-6">
            <div className="flex items-start justify-between">
                <div className={`flex h-12 w-12 items-center justify-center rounded-2xl ${accent}`}>
                    <Icon size={22} />
                </div>

                <ArrowUpRight size={18} className="text-[#A5B0A4]" />
            </div>

            <p className="mt-5 text-sm font-semibold text-[#7A877B]">
                {label}
            </p>

            <p className="mt-1 text-3xl font-extrabold tracking-tight text-[#123D2B]">
                {value}
            </p>

            <p className="mt-2 text-xs text-[#929D91]">
                {description}
            </p>
        </div>
    )
}

function EmptyState({ icon: Icon, title, description, action, link }) {
    return (
        <div className="flex flex-col items-center px-5 py-10 text-center">
            <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-[#F0F7F0] text-[#238B45]">
                <Icon size={29} strokeWidth={1.7} />
            </div>

            <h3 className="mt-4 text-base font-bold text-[#26332B]">
                {title}
            </h3>

            <p className="mt-2 max-w-sm text-sm leading-6 text-[#829083]">
                {description}
            </p>

            {action && (
                <Link
                    to={link}
                    className="mt-5 inline-flex items-center gap-2 rounded-xl bg-[#238B45] px-5 py-3 text-sm font-bold text-white transition-colors hover:bg-[#123D2B]"
                >
                    {action}
                    <ArrowUpRight size={16} />
                </Link>
            )}
        </div>
    )
}

export default function WorkerDashboard() {
    const [mobileOpen, setMobileOpen] = useState(false)

    const [applications, setApplications] = useState([])
    const [applicationsLoading, setApplicationsLoading] = useState(true)
    const [applicationsError, setApplicationsError] = useState('')

    const [totalEarnings, setTotalEarnings] = useState(null)
    const [earningsLoading, setEarningsLoading] = useState(true)

    const [availableJobs, setAvailableJobs] = useState(null)
    const [availableJobsLoading, setAvailableJobsLoading] = useState(true)

    const [completedJobs, setCompletedJobs] = useState(null)
    const [completedJobsLoading, setCompletedJobsLoading] = useState(true)

    const { user, logout } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()

    const [activeLink, setActiveLink] = useState(
        () => getActiveLink(location.pathname),
    )

    useEffect(() => {
        setActiveLink(getActiveLink(location.pathname))
    }, [location.pathname])

    const fetchApplications = async () => {
        try {
            setApplicationsLoading(true)
            setApplicationsError('')

            const response = await apiClient.get('/applications/my-applications')
            const data = response.data

            const applicationList = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : []

            setApplications(applicationList)
        } catch (error) {
            console.error('Unable to fetch applications:', error)

            setApplicationsError(
                error.response?.data?.message ||
                'Unable to load your recent applications. Please try again.',
            )
        } finally {
            setApplicationsLoading(false)
        }
    }

    const fetchEarnings = async () => {
        try {
            setEarningsLoading(true)

            const response = await apiClient.get('/payments/my-payments')
            const data = response.data

            const paymentList = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : []

            const paidTotal = paymentList
                .filter((payment) => payment.status === 'PAID')
                .reduce(
                    (total, payment) => total + (Number(payment.amount) || 0),
                    0,
                )

            setTotalEarnings(paidTotal)
        } catch (error) {
            console.error('Unable to fetch worker earnings:', error)
            setTotalEarnings(null)
        } finally {
            setEarningsLoading(false)
        }
    }

    const fetchAvailableJobs = async () => {
        try {
            setAvailableJobsLoading(true)

            const response = await apiClient.get('/jobs/search', {
                params: {
                    page: 0,
                    size: 1,
                    sortBy: 'createdAt',
                    sortDirection: 'desc',
                },
            })

            const data = response.data

            const total = typeof data?.totalElements === 'number'
                ? data.totalElements
                : Array.isArray(data)
                    ? data.length
                    : Array.isArray(data?.content)
                        ? data.content.length
                        : null

            setAvailableJobs(total)
        } catch (error) {
            console.error('Unable to fetch available jobs:', error)
            setAvailableJobs(null)
        } finally {
            setAvailableJobsLoading(false)
        }
    }

    const fetchCompletedJobs = async () => {
        try {
            setCompletedJobsLoading(true)

            const response = await apiClient.get(
                '/employment-completion/my-completions',
            )

            const data = response.data

            const completionList = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : []

            const completedCount = completionList.filter(
                (completion) => completion.status === 'COMPLETED',
            ).length

            setCompletedJobs(completedCount)
        } catch (error) {
            console.error('Unable to fetch completed jobs:', error)
            setCompletedJobs(null)
        } finally {
            setCompletedJobsLoading(false)
        }
    }

    useEffect(() => {
        fetchApplications()
        fetchEarnings()
        fetchAvailableJobs()
        fetchCompletedJobs()
    }, [])

    const firstName = user?.fullName?.split(' ')[0] || 'Worker'

    const handleLogout = async () => {
        await logout()
        navigate('/')
    }

    const handleApplicationsNavigation = () => {
        setMobileOpen(false)
        navigate('/worker/applications')
    }

    const recentApplications = applications.slice(0, 3)

    return (
        <div className="min-h-screen bg-[#F7FAF6] text-[#26332B]">
            <Sidebar
                activeLink={activeLink}
                setActiveLink={setActiveLink}
                onLogout={handleLogout}
                mobileOpen={mobileOpen}
                setMobileOpen={setMobileOpen}
                navigate={navigate}
            />

            <div className="min-h-screen lg:pl-[270px]">
                <header className="sticky top-0 z-30 flex h-20 items-center justify-between border-b border-[#E8EFE7] bg-white/95 px-5 backdrop-blur-xl sm:px-8 lg:px-10">
                    <div className="flex items-center gap-3">
                        <button
                            type="button"
                            onClick={() => setMobileOpen(true)}
                            className="rounded-xl border border-[#E5EDE5] p-2.5 text-[#123D2B] lg:hidden"
                            aria-label="Open menu"
                        >
                            <Menu size={21} />
                        </button>

                        <div>
                            <p className="text-xs font-medium text-[#8A9689]">
                                Workspace / {activeLink}
                            </p>

                            <h1 className="text-lg font-extrabold text-[#123D2B]">
                                Worker Dashboard
                            </h1>
                        </div>
                    </div>

                    <div className="flex items-center gap-3">
                        <button
                            type="button"
                            aria-label="Notifications"
                            className="relative rounded-xl border border-[#E7EEE6] p-2.5 text-[#657366] transition-colors hover:bg-[#F5FAF4]"
                        >
                            <Bell size={19} />
                        </button>

                        <div className="hidden h-10 w-px bg-[#E8EFE7] sm:block" />

                        <div className="flex items-center gap-3">
                            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-[#E8F5E9] text-sm font-extrabold text-[#238B45]">
                                {firstName.charAt(0).toUpperCase()}
                            </div>

                            <div className="hidden sm:block">
                                <p className="text-sm font-bold text-[#26332B]">
                                    {user?.fullName || 'Worker'}
                                </p>

                                <p className="text-[11px] font-medium text-[#879386]">
                                    Worker Account
                                </p>
                            </div>
                        </div>
                    </div>
                </header>

                <main className="mx-auto max-w-[1500px] px-5 py-8 sm:px-8 lg:px-10 lg:py-10">
                    <section className="relative overflow-hidden rounded-[28px] bg-[#123D2B] p-7 text-white sm:p-9 lg:p-11">
                        <div className="pointer-events-none absolute -right-12 -top-24 h-80 w-80 rounded-full border-[45px] border-white/[0.04]" />
                        <div className="pointer-events-none absolute -bottom-36 right-40 h-80 w-80 rounded-full border-[45px] border-white/[0.04]" />

                        <div className="relative z-10 max-w-2xl">
                            <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3.5 py-1.5 text-xs font-semibold text-[#D6EAD7]">
                                <Leaf size={14} />
                                Your agricultural workspace
                            </div>

                            <h2 className="font-display text-3xl font-extrabold leading-tight tracking-tight sm:text-4xl lg:text-[42px]">
                                Welcome back, {firstName}!
                            </h2>

                            <p className="mt-4 max-w-xl text-sm leading-7 text-white/70 sm:text-base">
                                Find meaningful agricultural work, connect with
                                farmers and build a stronger future through
                                every opportunity.
                            </p>

                            <Link
                                to="/jobs"
                                className="mt-7 inline-flex items-center gap-2 rounded-xl bg-[#8BD39B] px-5 py-3.5 text-sm font-extrabold text-[#123D2B] transition-all hover:-translate-y-0.5 hover:bg-white"
                            >
                                Explore opportunities
                                <ArrowUpRight size={17} />
                            </Link>
                        </div>

                        <div className="pointer-events-none absolute bottom-0 right-5 hidden opacity-20 md:block lg:right-16">
                            <Sprout size={190} strokeWidth={0.8} />
                        </div>
                    </section>

                    <section className="mt-9">
                        <div className="mb-5 flex items-center justify-between">
                            <div>
                                <h2 className="text-xl font-extrabold text-[#123D2B]">
                                    Your overview
                                </h2>

                                <p className="mt-1 text-sm text-[#829083]">
                                    Your activity at a glance
                                </p>
                            </div>

                            <span className="rounded-lg bg-[#E8F5E9] px-3 py-1.5 text-xs font-bold text-[#238B45]">
                                Account overview
                            </span>
                        </div>

                        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
                            <SummaryCard
                                icon={BriefcaseBusiness}
                                label="Available Jobs"
                                value={
                                    availableJobsLoading
                                        ? '...'
                                        : availableJobs === null
                                            ? 'Unavailable'
                                            : availableJobs
                                }
                                description="Opportunities near you"
                                accent="bg-[#E8F5E9] text-[#238B45]"
                            />

                            <SummaryCard
                                icon={ClipboardList}
                                label="My Applications"
                                value={applicationsLoading ? '...' : applications.length}
                                description="Your submitted applications"
                                accent="bg-[#EDF2FF] text-[#5574B8]"
                            />

                            <SummaryCard
                                icon={Wallet}
                                label="Total Earnings"
                                value={
                                    earningsLoading
                                        ? '...'
                                        : totalEarnings === null
                                            ? 'Unavailable'
                                            : formatCurrency(totalEarnings)
                                }
                                description="Successfully paid earnings"
                                accent="bg-[#FFF4E5] text-[#C58A38]"
                            />

                            <SummaryCard
                                icon={TrendingUp}
                                label="Completed Jobs"
                                value={
                                    completedJobsLoading
                                        ? '...'
                                        : completedJobs === null
                                            ? 'Unavailable'
                                            : completedJobs
                                }
                                description="Your completed employment"
                                accent="bg-[#F3EDFF] text-[#8965BC]"
                            />
                        </div>
                    </section>

                    <section className="mt-9 grid gap-6 xl:grid-cols-[1.55fr_1fr]">
                        <div className="overflow-hidden rounded-2xl border border-[#E8EFE7] bg-white">
                            <div className="flex items-center justify-between border-b border-[#EDF1EA] px-6 py-5">
                                <div>
                                    <h2 className="font-extrabold text-[#123D2B]">
                                        Recent applications
                                    </h2>

                                    <p className="mt-1 text-xs text-[#929D91]">
                                        Track your job application activity
                                    </p>
                                </div>

                                <div className="flex items-center gap-3">
                                    <button
                                        type="button"
                                        onClick={fetchApplications}
                                        disabled={applicationsLoading}
                                        aria-label="Refresh applications"
                                        className="rounded-lg p-2 text-[#829083] transition hover:bg-[#F5FAF4] hover:text-[#238B45] disabled:opacity-50"
                                    >
                                        <RefreshCw
                                            size={16}
                                            className={applicationsLoading ? 'animate-spin' : ''}
                                        />
                                    </button>

                                    <button
                                        type="button"
                                        onClick={handleApplicationsNavigation}
                                        className="inline-flex items-center gap-1 text-xs font-bold text-[#238B45] hover:text-[#123D2B]"
                                    >
                                        View all
                                        <ChevronRight size={15} />
                                    </button>
                                </div>
                            </div>

                            {applicationsLoading ? (
                                <div className="flex flex-col items-center py-12">
                                    <RefreshCw size={26} className="animate-spin text-[#238B45]" />
                                    <p className="mt-3 text-sm text-[#829083]">
                                        Loading your applications...
                                    </p>
                                </div>
                            ) : applicationsError ? (
                                <div className="flex flex-col items-center px-5 py-10 text-center">
                                    <AlertCircle size={30} className="text-red-500" />

                                    <p className="mt-3 text-sm font-semibold text-[#26332B]">
                                        Unable to load applications
                                    </p>

                                    <p className="mt-2 max-w-sm text-xs leading-5 text-[#829083]">
                                        {applicationsError}
                                    </p>

                                    <button
                                        type="button"
                                        onClick={fetchApplications}
                                        className="mt-4 rounded-xl bg-[#238B45] px-5 py-2.5 text-sm font-bold text-white hover:bg-[#123D2B]"
                                    >
                                        Try again
                                    </button>
                                </div>
                            ) : recentApplications.length === 0 ? (
                                <EmptyState
                                    icon={ClipboardList}
                                    title="No applications yet"
                                    description="Once you apply for agricultural jobs, your application status and updates will appear here."
                                    action="Find your first job"
                                    link="/jobs"
                                />
                            ) : (
                                <div className="divide-y divide-[#EDF1EA]">
                                    {recentApplications.map((application) => (
                                        <div
                                            key={application.applicationId}
                                            className="flex flex-col gap-3 px-6 py-5 transition-colors hover:bg-[#FAFCF9] sm:flex-row sm:items-center sm:justify-between"
                                        >
                                            <div className="min-w-0">
                                                <h3 className="truncate text-sm font-bold text-[#26332B]">
                                                    {application.jobTitle || 'Agricultural job'}
                                                </h3>

                                                <p className="mt-1 text-xs text-[#929D91]">
                                                    Application #{application.applicationId}
                                                </p>

                                                <p className="mt-2 text-xs text-[#7B887B]">
                                                    Applied on {formatDate(application.appliedAt)}
                                                </p>
                                            </div>

                                            <div className="flex items-center gap-3">
                                                <span
                                                    className={`rounded-full px-3 py-1.5 text-[11px] font-extrabold ${getStatusStyle(application.status)}`}
                                                >
                                                    {application.status || 'PENDING'}
                                                </span>

                                                <button
                                                    type="button"
                                                    onClick={handleApplicationsNavigation}
                                                    className="rounded-lg p-2 text-[#238B45] transition hover:bg-[#E8F5E9]"
                                                    aria-label="View application details"
                                                >
                                                    <ArrowUpRight size={17} />
                                                </button>
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>

                        <div className="overflow-hidden rounded-2xl border border-[#E8EFE7] bg-white">
                            <div className="border-b border-[#EDF1EA] px-6 py-5">
                                <h2 className="font-extrabold text-[#123D2B]">
                                    Work activity
                                </h2>

                                <p className="mt-1 text-xs text-[#929D91]">
                                    Your attendance and employment
                                </p>
                            </div>

                            <div className="px-6 py-5">
                                <div className="flex items-center gap-3">
                                    <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#E8F5E9] text-[#238B45]">
                                        <CalendarDays size={21} />
                                    </div>

                                    <div>
                                        <h3 className="text-sm font-bold text-[#26332B]">
                                            Attendance history
                                        </h3>
                                        <p className="mt-1 text-xs text-[#929D91]">
                                            Review your recorded work days
                                        </p>
                                    </div>
                                </div>

                                <p className="mt-4 text-sm leading-6 text-[#7B887B]">
                                    Keep track of present days, absent days and
                                    half-day records across your accepted jobs.
                                </p>

                                <button
                                    type="button"
                                    onClick={() => navigate('/worker/attendance')}
                                    className="mt-5 inline-flex items-center gap-2 text-sm font-bold text-[#238B45] hover:text-[#123D2B]"
                                >
                                    View attendance
                                    <ArrowUpRight size={16} />
                                </button>
                            </div>
                        </div>
                    </section>

                    <section className="mt-6 grid gap-6 md:grid-cols-2">
                        <div className="rounded-2xl border border-[#E8EFE7] bg-white p-6">
                            <div className="flex items-center gap-3">
                                <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#E8F5E9] text-[#238B45]">
                                    <UserRound size={21} />
                                </div>

                                <div>
                                    <h3 className="font-extrabold text-[#123D2B]">
                                        Your worker profile
                                    </h3>

                                    <p className="mt-1 text-xs text-[#929D91]">
                                        Help farmers learn about you
                                    </p>
                                </div>
                            </div>

                            <p className="mt-4 text-sm leading-6 text-[#7B887B]">
                                Add your skills, work experience and location
                                to help farmers discover your profile.
                            </p>

                            <button
                                type="button"
                                onClick={() => navigate('/worker/profile')}
                                className="mt-5 inline-flex items-center gap-2 text-sm font-bold text-[#238B45] hover:text-[#123D2B]"
                            >
                                Complete your profile
                                <ArrowUpRight size={16} />
                            </button>
                        </div>

                        <div className="rounded-2xl border border-[#E8EFE7] bg-white p-6">
                            <div className="flex items-center gap-3">
                                <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#FFF4E5] text-[#C58A38]">
                                    <ShieldCheck size={21} />
                                </div>

                                <div>
                                    <h3 className="font-extrabold text-[#123D2B]">
                                        Work with confidence
                                    </h3>

                                    <p className="mt-1 text-xs text-[#929D91]">
                                        Stay informed and protected
                                    </p>
                                </div>
                            </div>

                            <p className="mt-4 text-sm leading-6 text-[#7B887B]">
                                Review job details carefully, confirm work
                                arrangements and keep your account information
                                up to date.
                            </p>

                            <Link
                                to="/about"
                                className="mt-5 inline-flex items-center gap-2 text-sm font-bold text-[#238B45] hover:text-[#123D2B]"
                            >
                                Learn about Krushi Saheli
                                <ArrowUpRight size={16} />
                            </Link>
                        </div>
                    </section>

                    <footer className="mt-10 border-t border-[#E8EFE7] py-6 text-center text-xs text-[#98A397]">
                        © {new Date().getFullYear()} Krushi Saheli. Growing Together. Empowering Agriculture.
                    </footer>
                </main>
            </div>
        </div>
    )
}
