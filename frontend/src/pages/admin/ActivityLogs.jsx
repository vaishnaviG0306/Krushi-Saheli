
import { useCallback, useEffect, useMemo, useState } from 'react'
import {
    Activity,
    AlertCircle,
    ArrowDownUp,
    CalendarDays,
    ChevronLeft,
    ChevronRight,
    Clock3,
    Filter,
    RefreshCw,
    Search,
    ShieldCheck,
    UserRound,
    X,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'

const PAGE_SIZE = 8

const actionStyles = {
    USER_ACTIVATED: {
        label: 'User Activated',
        className: 'bg-emerald-50 text-emerald-700',
    },
    USER_DEACTIVATED: {
        label: 'User Deactivated',
        className: 'bg-red-50 text-red-700',
    },
    JOB_STATUS_CHANGED: {
        label: 'Job Status Changed',
        className: 'bg-blue-50 text-blue-700',
    },
}

function formatDate(value) {
    if (!value) return 'Date unavailable'

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) return 'Invalid date'

    return date.toLocaleDateString('en-IN', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
    })
}

function formatTime(value) {
    if (!value) return '--:--'

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) return '--:--'

    return date.toLocaleTimeString('en-IN', {
        hour: '2-digit',
        minute: '2-digit',
        hour12: true,
    })
}

function getActionStyle(action) {
    return actionStyles[action] || {
        label: action?.replaceAll('_', ' ') || 'Activity',
        className: 'bg-gray-100 text-gray-700',
    }
}

function SummaryCard({ title, value, icon: Icon, accent }) {
    return (
        <div className="rounded-2xl border border-[#E5EDE4] bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
                <div>
                    <p className="text-sm font-medium text-gray-500">
                        {title}
                    </p>

                    <p className="mt-2 text-3xl font-bold text-[#123D2B]">
                        {value}
                    </p>
                </div>

                <div className={`rounded-xl p-3 ${accent}`}>
                    <Icon size={23} />
                </div>
            </div>
        </div>
    )
}

export default function ActivityLogs() {
    const [activities, setActivities] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const [searchTerm, setSearchTerm] = useState('')
    const [selectedAction, setSelectedAction] = useState('ALL')
    const [currentPage, setCurrentPage] = useState(1)

    const fetchActivities = useCallback(async () => {
        try {
            setLoading(true)
            setError('')

            const response = await apiClient.get('/admin/activity-logs')

            setActivities(
                Array.isArray(response.data) ? response.data : [],
            )
        } catch (err) {
            console.error('Failed to fetch activity logs:', err)

            setError(
                err.response?.data?.message ||
                'Unable to load activity logs. Please try again.',
            )
        } finally {
            setLoading(false)
        }
    }, [])

    useEffect(() => {
        fetchActivities()
    }, [fetchActivities])

    // Filter activities using search and selected action.
    const filteredActivities = useMemo(() => {
        const normalizedSearch = searchTerm.trim().toLowerCase()

        return activities.filter((activity) => {
            const matchesAction =
                selectedAction === 'ALL' ||
                activity.action === selectedAction

            const searchableValues = [
                activity.adminName,
                activity.adminEmail,
                activity.action,
                activity.description,
                activity.targetType,
                activity.targetId,
            ]

            const matchesSearch =
                !normalizedSearch ||
                searchableValues.some((value) =>
                    String(value ?? '')
                        .toLowerCase()
                        .includes(normalizedSearch),
                )

            return matchesAction && matchesSearch
        })
    }, [activities, searchTerm, selectedAction])

    // Reset to the first page whenever filters change.
    useEffect(() => {
        setCurrentPage(1)
    }, [searchTerm, selectedAction])

    const totalActivities = activities.length

    const adminCount = new Set(
        activities.map((activity) => activity.adminUserId),
    ).size

    const totalPages = Math.ceil(
        filteredActivities.length / PAGE_SIZE,
    )

    const safeCurrentPage = Math.min(
        currentPage,
        Math.max(totalPages, 1),
    )

    const startIndex = (safeCurrentPage - 1) * PAGE_SIZE

    const paginatedActivities = filteredActivities.slice(
        startIndex,
        startIndex + PAGE_SIZE,
    )

    const startRecord = filteredActivities.length > 0
        ? startIndex + 1
        : 0

    const endRecord = Math.min(
        startIndex + PAGE_SIZE,
        filteredActivities.length,
    )

    const clearFilters = () => {
        setSearchTerm('')
        setSelectedAction('ALL')
        setCurrentPage(1)
    }

    const hasActiveFilters =
        searchTerm.trim() !== '' || selectedAction !== 'ALL'

    return (
        <div className="min-h-screen space-y-7">

            {/* Page Header */}
            <section className="relative overflow-hidden rounded-3xl bg-[#123D2B] p-7 text-white shadow-sm sm:p-9">
                <div className="relative z-10 max-w-2xl">
                    <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-white/10">
                        <ShieldCheck size={25} />
                    </div>

                    <p className="mb-2 text-xs font-semibold uppercase tracking-[0.2em] text-[#B7E4C7]">
                        Platform Governance
                    </p>

                    <h1 className="text-2xl font-bold tracking-tight sm:text-3xl">
                        Admin Activity Logs
                    </h1>

                    <p className="mt-3 text-sm leading-6 text-white/75 sm:text-base">
                        Monitor important administrative actions and maintain
                        accountability across the Krushi Saheli platform.
                    </p>
                </div>

                <Activity
                    className="absolute -bottom-8 -right-5 text-white/10"
                    size={190}
                    strokeWidth={1}
                />
            </section>

            {/* Summary Cards */}
            <section className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <SummaryCard
                    title="Recorded Activities"
                    value={totalActivities}
                    icon={Activity}
                    accent="bg-[#E8F5E9] text-[#238B45]"
                />

                <SummaryCard
                    title="Admins with Recorded Activity"
                    value={adminCount}
                    icon={UserRound}
                    accent="bg-[#FFF4DF] text-[#A56B18]"
                />
            </section>

            {/* Activity History */}
            <section className="overflow-hidden rounded-2xl border border-[#E5EDE4] bg-white shadow-sm">

                {/* Section Header */}
                <div className="flex flex-col gap-4 border-b border-gray-100 p-5 sm:flex-row sm:items-center sm:justify-between sm:p-6">
                    <div>
                        <h2 className="text-lg font-bold text-[#26332B]">
                            Activity History
                        </h2>

                        <p className="mt-1 text-sm text-gray-500">
                            Search, filter and review administrative actions
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={fetchActivities}
                        disabled={loading}
                        className="inline-flex items-center justify-center gap-2 rounded-xl border border-[#DCE8DC] px-4 py-2.5 text-sm font-semibold text-[#123D2B] transition hover:bg-[#F5FAF4] disabled:cursor-not-allowed disabled:opacity-60"
                    >
                        <RefreshCw
                            size={16}
                            className={loading ? 'animate-spin' : ''}
                        />
                        Refresh
                    </button>
                </div>

                {loading ? (
                    <div className="flex flex-col items-center justify-center px-5 py-20">
                        <RefreshCw
                            size={30}
                            className="animate-spin text-[#238B45]"
                        />

                        <p className="mt-4 text-sm text-gray-500">
                            Loading activity history...
                        </p>
                    </div>
                ) : error ? (
                    <div className="flex flex-col items-center justify-center px-5 py-16 text-center">
                        <AlertCircle size={34} className="text-red-500" />

                        <h3 className="mt-4 font-semibold text-gray-800">
                            Unable to load activity logs
                        </h3>

                        <p className="mt-2 max-w-md text-sm text-gray-500">
                            {error}
                        </p>

                        <button
                            type="button"
                            onClick={fetchActivities}
                            className="mt-5 rounded-xl bg-[#123D2B] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#1C563B]"
                        >
                            Try Again
                        </button>
                    </div>
                ) : (
                    <>
                        {/* Search and Filters */}
                        <div className="border-b border-gray-100 bg-[#FCFDFB] p-5 sm:p-6">
                            <div className="grid gap-3 md:grid-cols-[1fr_240px]">

                                {/* Search */}
                                <div className="relative">
                                    <Search
                                        size={18}
                                        className="absolute left-3.5 top-1/2 -translate-y-1/2 text-gray-400"
                                    />

                                    <input
                                        type="text"
                                        value={searchTerm}
                                        onChange={(event) =>
                                            setSearchTerm(event.target.value)
                                        }
                                        placeholder="Search admin, email, action, description or ID..."
                                        className="w-full rounded-xl border border-[#DCE8DC] bg-white py-3 pl-11 pr-10 text-sm text-[#26332B] outline-none transition placeholder:text-gray-400 focus:border-[#238B45] focus:ring-2 focus:ring-[#238B45]/10"
                                    />

                                    {searchTerm && (
                                        <button
                                            type="button"
                                            onClick={() => setSearchTerm('')}
                                            aria-label="Clear search"
                                            className="absolute right-3 top-1/2 -translate-y-1/2 rounded-md p-1 text-gray-400 hover:bg-gray-100 hover:text-gray-700"
                                        >
                                            <X size={16} />
                                        </button>
                                    )}
                                </div>

                                {/* Action Filter */}
                                <div className="relative">
                                    <Filter
                                        size={17}
                                        className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-gray-400"
                                    />

                                    <select
                                        value={selectedAction}
                                        onChange={(event) =>
                                            setSelectedAction(event.target.value)
                                        }
                                        className="w-full appearance-none rounded-xl border border-[#DCE8DC] bg-white py-3 pl-10 pr-4 text-sm font-medium text-[#26332B] outline-none transition focus:border-[#238B45] focus:ring-2 focus:ring-[#238B45]/10"
                                    >
                                        <option value="ALL">
                                            All Activities
                                        </option>

                                        <option value="USER_ACTIVATED">
                                            User Activated
                                        </option>

                                        <option value="USER_DEACTIVATED">
                                            User Deactivated
                                        </option>

                                        <option value="JOB_STATUS_CHANGED">
                                            Job Status Changed
                                        </option>
                                    </select>
                                </div>
                            </div>

                            <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
                                <p className="text-xs text-gray-500">
                                    Showing{' '}
                                    <span className="font-bold text-[#123D2B]">
                                        {filteredActivities.length}
                                    </span>{' '}
                                    of{' '}
                                    <span className="font-bold text-[#123D2B]">
                                        {totalActivities}
                                    </span>{' '}
                                    activities
                                </p>

                                {hasActiveFilters && (
                                    <button
                                        type="button"
                                        onClick={clearFilters}
                                        className="text-xs font-bold text-[#238B45] transition hover:text-[#123D2B]"
                                    >
                                        Clear all filters
                                    </button>
                                )}
                            </div>
                        </div>

                        {/* Empty State */}
                        {activities.length === 0 ? (
                            <div className="flex flex-col items-center justify-center px-5 py-20 text-center">
                                <div className="rounded-2xl bg-[#F5FAF4] p-5">
                                    <Activity
                                        size={34}
                                        className="text-[#238B45]"
                                    />
                                </div>

                                <h3 className="mt-5 font-semibold text-gray-800">
                                    No activities recorded yet
                                </h3>

                                <p className="mt-2 max-w-md text-sm leading-6 text-gray-500">
                                    Administrative actions will appear here when
                                    an Admin activates or deactivates user
                                    accounts or changes job statuses.
                                </p>
                            </div>
                        ) : filteredActivities.length === 0 ? (
                            <div className="flex flex-col items-center justify-center px-5 py-16 text-center">
                                <div className="rounded-2xl bg-[#F5FAF4] p-5">
                                    <Search
                                        size={32}
                                        className="text-[#238B45]"
                                    />
                                </div>

                                <h3 className="mt-5 font-semibold text-gray-800">
                                    No matching activities
                                </h3>

                                <p className="mt-2 max-w-md text-sm text-gray-500">
                                    Try another search term or change the
                                    selected action filter.
                                </p>

                                <button
                                    type="button"
                                    onClick={clearFilters}
                                    className="mt-5 rounded-xl bg-[#123D2B] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#1C563B]"
                                >
                                    Clear filters
                                </button>
                            </div>
                        ) : (
                            <>
                                {/* Activity List */}
                                <div className="divide-y divide-gray-100">
                                    {paginatedActivities.map((activity) => {
                                        const style = getActionStyle(
                                            activity.action,
                                        )

                                        return (
                                            <article
                                                key={activity.id}
                                                className="p-5 transition hover:bg-[#FAFCF9] sm:p-6"
                                            >
                                                <div className="flex flex-col gap-4 sm:flex-row sm:items-start">

                                                    <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[#E8F5E9] text-[#238B45]">
                                                        <Activity size={21} />
                                                    </div>

                                                    <div className="min-w-0 flex-1">

                                                        <div className="flex flex-wrap items-center gap-2">
                                                            <h3 className="font-semibold text-[#26332B]">
                                                                {style.label}
                                                            </h3>

                                                            <span
                                                                className={`rounded-full px-3 py-1 text-xs font-semibold ${style.className}`}
                                                            >
                                                                {activity.action}
                                                            </span>
                                                        </div>

                                                        <p className="mt-2 text-sm leading-6 text-gray-600">
                                                            {activity.description}
                                                        </p>

                                                        <div className="mt-4 flex flex-wrap gap-x-5 gap-y-2 text-xs text-gray-500">

                                                            <span className="inline-flex items-center gap-1.5">
                                                                <UserRound size={14} />
                                                                {activity.adminName || 'Unknown Admin'}
                                                            </span>

                                                            <span className="inline-flex items-center gap-1.5">
                                                                <CalendarDays size={14} />
                                                                {formatDate(activity.createdAt)}
                                                            </span>

                                                            <span className="inline-flex items-center gap-1.5">
                                                                <Clock3 size={14} />
                                                                {formatTime(activity.createdAt)}
                                                            </span>

                                                            <span className="inline-flex items-center gap-1.5">
                                                                <ArrowDownUp size={14} />
                                                                {activity.targetType}
                                                                {activity.targetId != null
                                                                    ? ` #${activity.targetId}`
                                                                    : ''}
                                                            </span>

                                                        </div>

                                                        <p className="mt-2 break-all text-xs text-gray-400">
                                                            {activity.adminEmail}
                                                        </p>

                                                    </div>
                                                </div>
                                            </article>
                                        )
                                    })}
                                </div>

                                {/* Pagination */}
                                <div className="flex flex-col gap-4 border-t border-gray-100 bg-[#FCFDFB] px-5 py-4 sm:flex-row sm:items-center sm:justify-between sm:px-6">

                                    <p className="text-xs font-medium text-gray-500">
                                        Showing{' '}
                                        <span className="font-bold text-[#123D2B]">
                                            {startRecord}–{endRecord}
                                        </span>{' '}
                                        of{' '}
                                        <span className="font-bold text-[#123D2B]">
                                            {filteredActivities.length}
                                        </span>{' '}
                                        results
                                    </p>

                                    <div className="flex items-center justify-between gap-3 sm:justify-end">

                                        <button
                                            type="button"
                                            disabled={safeCurrentPage === 1}
                                            onClick={() =>
                                                setCurrentPage((page) => page - 1)
                                            }
                                            className="inline-flex items-center gap-1.5 rounded-lg border border-[#DCE8DC] bg-white px-3 py-2 text-xs font-bold text-[#123D2B] transition hover:bg-[#F0F7ED] disabled:cursor-not-allowed disabled:opacity-40"
                                        >
                                            <ChevronLeft size={15} />
                                            Previous
                                        </button>

                                        <span className="text-xs font-semibold text-gray-600">
                                            Page {safeCurrentPage} of {totalPages}
                                        </span>

                                        <button
                                            type="button"
                                            disabled={safeCurrentPage >= totalPages}
                                            onClick={() =>
                                                setCurrentPage((page) => page + 1)
                                            }
                                            className="inline-flex items-center gap-1.5 rounded-lg border border-[#DCE8DC] bg-white px-3 py-2 text-xs font-bold text-[#123D2B] transition hover:bg-[#F0F7ED] disabled:cursor-not-allowed disabled:opacity-40"
                                        >
                                            Next
                                            <ChevronRight size={15} />
                                        </button>

                                    </div>
                                </div>
                            </>
                        )}
                    </>
                )}
            </section>
        </div>
    )
}
