
import { useCallback, useEffect, useMemo, useState } from 'react'
import {
    CalendarDays,
    CheckCircle2,
    XCircle,
    Clock3,
    RefreshCw,
    ClipboardCheck,
    MapPin,
    AlertCircle,
    CalendarCheck,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'

const statusConfig = {
    PRESENT: {
        label: 'Present',
        icon: CheckCircle2,
        className: 'bg-green-50 text-green-700 border-green-200',
    },
    ABSENT: {
        label: 'Absent',
        icon: XCircle,
        className: 'bg-red-50 text-red-700 border-red-200',
    },
    HALF_DAY: {
        label: 'Half Day',
        icon: Clock3,
        className: 'bg-amber-50 text-amber-700 border-amber-200',
    },
}

function formatDate(dateString) {
    if (!dateString) return 'Date unavailable'

    return new Date(`${dateString}T00:00:00`).toLocaleDateString(
        'en-IN',
        {
            day: 'numeric',
            month: 'short',
            year: 'numeric',
        },
    )
}

function SummaryCard({ title, value, icon: Icon, color, description }) {
    return (
        <div className="rounded-2xl border border-[#E8EDE5] bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
                <div>
                    <p className="text-sm font-medium text-[#758078]">
                        {title}
                    </p>
                    <p className="mt-2 text-3xl font-extrabold text-[#26332B]">
                        {value}
                    </p>
                </div>

                <div className={`rounded-xl p-3 ${color}`}>
                    <Icon size={23} />
                </div>
            </div>

            <p className="mt-3 text-xs text-[#89938B]">
                {description}
            </p>
        </div>
    )
}

export default function Attendance() {
    const [attendance, setAttendance] = useState([])
    const [loading, setLoading] = useState(true)
    const [refreshing, setRefreshing] = useState(false)
    const [error, setError] = useState('')

    const fetchAttendance = useCallback(async (isRefresh = false) => {
        try {
            if (isRefresh) {
                setRefreshing(true)
            } else {
                setLoading(true)
            }

            setError('')

            const response = await apiClient.get('/attendance/my-attendance')

            // An empty array is a successful response.
            if (Array.isArray(response.data)) {
                setAttendance(response.data)
            } else {
                throw new Error('Unexpected attendance response format.')
            }
        } catch (err) {
            console.error('Attendance API error:', err)

            setError(
                err.response?.data?.message ||
                err.message ||
                'Unable to load attendance records. Please try again.',
            )
        } finally {
            setLoading(false)
            setRefreshing(false)
        }
    }, [])

    useEffect(() => {
        fetchAttendance()
    }, [fetchAttendance])

    const summary = useMemo(() => ({
        total: attendance.length,
        present: attendance.filter(item => item.status === 'PRESENT').length,
        absent: attendance.filter(item => item.status === 'ABSENT').length,
        halfDay: attendance.filter(item => item.status === 'HALF_DAY').length,
    }), [attendance])

    const sortedAttendance = useMemo(() => {
        return [...attendance].sort((a, b) =>
            (b.attendanceDate || '').localeCompare(a.attendanceDate || ''),
        )
    }, [attendance])

    return (
        <div className="min-h-screen bg-[#F7F9F5] px-4 py-6 sm:px-6 lg:px-8">
            <div className="mx-auto max-w-7xl">

                <div className="mb-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                    <div>
                        <div className="mb-2 flex items-center gap-2 text-sm font-semibold text-[#238B45]">
                            <ClipboardCheck size={17} />
                            Worker Workspace
                        </div>

                        <h1 className="text-2xl font-extrabold tracking-tight text-[#123D2B] sm:text-3xl">
                            My Attendance
                        </h1>

                        <p className="mt-2 text-sm text-[#758078]">
                            Track your attendance records across agricultural jobs.
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={() => fetchAttendance(true)}
                        disabled={loading || refreshing}
                        className="inline-flex items-center justify-center gap-2 rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 text-sm font-bold text-[#31543B] shadow-sm transition hover:bg-[#F0F7EF] disabled:cursor-not-allowed disabled:opacity-60"
                    >
                        <RefreshCw
                            size={16}
                            className={refreshing ? 'animate-spin' : ''}
                        />
                        Refresh
                    </button>
                </div>

                <div className="mb-8 grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
                    <SummaryCard
                        title="Total Records"
                        value={loading ? '—' : summary.total}
                        icon={CalendarDays}
                        color="bg-[#E8F5E9] text-[#238B45]"
                        description="Recorded attendance entries"
                    />

                    <SummaryCard
                        title="Present Days"
                        value={loading ? '—' : summary.present}
                        icon={CheckCircle2}
                        color="bg-green-50 text-green-600"
                        description="Days marked present"
                    />

                    <SummaryCard
                        title="Absent Days"
                        value={loading ? '—' : summary.absent}
                        icon={XCircle}
                        color="bg-red-50 text-red-600"
                        description="Days marked absent"
                    />

                    <SummaryCard
                        title="Half Days"
                        value={loading ? '—' : summary.halfDay}
                        icon={Clock3}
                        color="bg-amber-50 text-amber-600"
                        description="Days marked as half day"
                    />
                </div>

                <section className="overflow-hidden rounded-2xl border border-[#E8EDE5] bg-white shadow-sm">
                    <div className="flex flex-col gap-2 border-b border-[#EDF1EA] px-5 py-5 sm:flex-row sm:items-center sm:justify-between sm:px-6">
                        <div>
                            <h2 className="text-lg font-extrabold text-[#26332B]">
                                Attendance History
                            </h2>
                            <p className="mt-1 text-sm text-[#89938B]">
                                Your recorded work attendance
                            </p>
                        </div>

                        <span className="w-fit rounded-full bg-[#E8F5E9] px-3 py-1 text-xs font-bold text-[#238B45]">
                            {loading ? 'Loading...' : `${attendance.length} Records`}
                        </span>
                    </div>

                    {error && (
                        <div className="m-5 flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                            <AlertCircle size={19} className="mt-0.5 shrink-0" />
                            <div>
                                <p className="font-bold">Unable to load attendance</p>
                                <p className="mt-1">{error}</p>
                                <button
                                    type="button"
                                    onClick={() => fetchAttendance()}
                                    className="mt-2 font-bold underline"
                                >
                                    Try again
                                </button>
                            </div>
                        </div>
                    )}

                    {loading ? (
                        <div className="flex flex-col items-center justify-center px-5 py-16">
                            <RefreshCw className="animate-spin text-[#238B45]" size={30} />
                            <p className="mt-4 text-sm text-[#758078]">
                                Loading your attendance records...
                            </p>
                        </div>
                    ) : !error && sortedAttendance.length === 0 ? (
                        <div className="flex flex-col items-center justify-center px-5 py-16 text-center">
                            <div className="rounded-2xl bg-[#F0F7EF] p-5">
                                <CalendarCheck size={34} className="text-[#238B45]" />
                            </div>

                            <h3 className="mt-5 text-lg font-bold text-[#26332B]">
                                No attendance records yet
                            </h3>

                            <p className="mt-2 max-w-md text-sm leading-6 text-[#89938B]">
                                Your attendance history will appear here once a farmer records your attendance for an accepted job.
                            </p>
                        </div>
                    ) : !error && (
                        <div className="divide-y divide-[#EDF1EA]">
                            {sortedAttendance.map(record => {
                                const config = statusConfig[record.status] || {
                                    label: record.status || 'Unknown',
                                    icon: AlertCircle,
                                    className: 'bg-gray-50 text-gray-700 border-gray-200',
                                }

                                const StatusIcon = config.icon

                                return (
                                    <div
                                        key={record.attendanceId}
                                        className="px-5 py-5 transition hover:bg-[#FCFDFB] sm:px-6"
                                    >
                                        <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
                                            <div className="min-w-0 flex-1">
                                                <div className="flex flex-wrap items-center gap-3">
                                                    <h3 className="text-base font-bold text-[#26332B]">
                                                        {record.jobTitle || `Job #${record.jobId}`}
                                                    </h3>

                                                    <span className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 text-xs font-bold ${config.className}`}>
                                                        <StatusIcon size={14} />
                                                        {config.label}
                                                    </span>
                                                </div>

                                                <div className="mt-3 flex flex-wrap gap-x-5 gap-y-2 text-sm text-[#758078]">
                                                    <span className="inline-flex items-center gap-2">
                                                        <CalendarDays size={15} />
                                                        {formatDate(record.attendanceDate)}
                                                    </span>

                                                    <span className="inline-flex items-center gap-2">
                                                        <MapPin size={15} />
                                                        Job ID: {record.jobId}
                                                    </span>
                                                </div>

                                                {record.remarks && (
                                                    <div className="mt-4 rounded-xl bg-[#F7F9F5] p-3">
                                                        <p className="text-xs font-bold uppercase tracking-wide text-[#89938B]">
                                                            Farmer's Remarks
                                                        </p>
                                                        <p className="mt-1 text-sm leading-6 text-[#526057]">
                                                            {record.remarks}
                                                        </p>
                                                    </div>
                                                )}
                                            </div>

                                            <div className="shrink-0 text-left sm:text-right">
                                                <p className="text-xs text-[#89938B]">
                                                    Attendance ID
                                                </p>
                                                <p className="mt-1 text-sm font-bold text-[#526057]">
                                                    #{record.attendanceId}
                                                </p>
                                            </div>
                                        </div>
                                    </div>
                                )
                            })}
                        </div>
                    )}
                </section>

                <p className="mt-5 text-center text-xs text-[#89938B]">
                    Krushi Saheli · Growing Together. Empowering Agriculture.
                </p>
            </div>
        </div>
    )
}
