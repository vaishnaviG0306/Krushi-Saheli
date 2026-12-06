
import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
    ArrowLeft,
    CalendarDays,
    CheckCircle2,
    XCircle,
    Clock3,
    RefreshCw,
    Users,
    MapPin,
    IndianRupee,
    AlertCircle,
    ClipboardCheck,
    UserRound,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import Logo from '../../components/common/Logo'

function getToday() {
    const date = new Date()
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')

    return `${year}-${month}-${day}`
}

function formatDate(date) {
    if (!date) return 'Not available'

    return new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}

const statusOptions = [
    { value: 'PRESENT', label: 'Present' },
    { value: 'ABSENT', label: 'Absent' },
    { value: 'HALF_DAY', label: 'Half Day' },
]

const statusStyles = {
    PRESENT: 'bg-green-100 text-green-800',
    ABSENT: 'bg-red-100 text-red-700',
    HALF_DAY: 'bg-amber-100 text-amber-800',
}

export default function AttendanceManagement() {
    const { jobId } = useParams()

    const [job, setJob] = useState(null)
    const [workers, setWorkers] = useState([])
    const [records, setRecords] = useState([])
    const [selectedDate, setSelectedDate] = useState(getToday())
    const [attendanceValues, setAttendanceValues] = useState({})
    const [remarksValues, setRemarksValues] = useState({})
    const [loading, setLoading] = useState(true)
    const [savingWorkerId, setSavingWorkerId] = useState(null)
    const [refreshing, setRefreshing] = useState(false)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const fetchData = useCallback(async (isRefresh = false) => {
        try {
            if (isRefresh) {
                setRefreshing(true)
            } else {
                setLoading(true)
            }

            setError('')

            const [jobResponse, applicantsResponse, attendanceResponse] =
                await Promise.all([
                    apiClient.get(`/jobs/${jobId}`),
                    apiClient.get(`/applications/jobs/${jobId}/applicants`),
                    apiClient.get(`/attendance/jobs/${jobId}`),
                ])

            setJob(jobResponse.data)

            const acceptedWorkers = Array.isArray(applicantsResponse.data)
                ? applicantsResponse.data.filter(
                    applicant => applicant.status === 'ACCEPTED',
                )
                : []

            setWorkers(acceptedWorkers)

            setRecords(
                Array.isArray(attendanceResponse.data)
                    ? attendanceResponse.data
                    : [],
            )
        } catch (err) {
            console.error('Farmer attendance loading error:', err)

            setError(
                err.response?.data?.message ||
                'Unable to load attendance information. Please try again.',
            )
        } finally {
            setLoading(false)
            setRefreshing(false)
        }
    }, [jobId])

    useEffect(() => {
        fetchData()
    }, [fetchData])

    const dateRecords = useMemo(() => {
        return records.filter(
            record => record.attendanceDate === selectedDate,
        )
    }, [records, selectedDate])

    const recordedWorkerIds = useMemo(() => {
        return new Set(dateRecords.map(record => record.workerId))
    }, [dateRecords])

    const summary = useMemo(() => ({
        total: dateRecords.length,
        present: dateRecords.filter(record => record.status === 'PRESENT').length,
        absent: dateRecords.filter(record => record.status === 'ABSENT').length,
        halfDay: dateRecords.filter(record => record.status === 'HALF_DAY').length,
    }), [dateRecords])

    const dateIsValid = Boolean(
        job &&
        selectedDate &&
        selectedDate <= getToday() &&
        selectedDate >= job.startDate &&
        selectedDate <= job.endDate,
    )

    const handleStatusChange = (workerId, status) => {
        setAttendanceValues(previous => ({
            ...previous,
            [workerId]: status,
        }))
    }

    const handleRemarksChange = (workerId, remarks) => {
        setRemarksValues(previous => ({
            ...previous,
            [workerId]: remarks,
        }))
    }

    const handleSubmit = async (workerId) => {
        const status = attendanceValues[workerId]

        if (!status) {
            setError('Please select an attendance status before submitting.')
            return
        }

        if (!dateIsValid) {
            setError('Select a date within this job period that is not in the future.')
            return
        }

        if (recordedWorkerIds.has(workerId)) {
            setError('Attendance has already been recorded for this worker on this date.')
            return
        }

        setSavingWorkerId(workerId)
        setError('')
        setSuccess('')

        try {
            await apiClient.post(`/attendance/jobs/${jobId}`, {
                workerId,
                attendanceDate: selectedDate,
                status,
                remarks: remarksValues[workerId]?.trim() || null,
            })

            setSuccess('Attendance recorded successfully.')

            setAttendanceValues(previous => ({
                ...previous,
                [workerId]: '',
            }))

            setRemarksValues(previous => ({
                ...previous,
                [workerId]: '',
            }))

            await fetchData(true)
        } catch (err) {
            console.error('Attendance submission error:', err)

            setError(
                err.response?.data?.message ||
                'Unable to record attendance. Please check the selected date and try again.',
            )
        } finally {
            setSavingWorkerId(null)
        }
    }

    return (
        <div className="min-h-screen bg-[#F5FAF4]">
            <header className="border-b border-[#E3EBE2] bg-white">
                <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 sm:px-8">
                    <Logo />

                    <Link
                        to="/farmer/dashboard"
                        className="rounded-xl border border-[#DCE8DC] px-4 py-2 text-sm font-semibold text-[#234332] transition hover:bg-[#F1F7F0]"
                    >
                        Farmer Dashboard
                    </Link>
                </div>
            </header>

            <main className="mx-auto max-w-7xl px-5 py-8 sm:px-8 lg:py-12">
                <Link
                    to="/farmer/dashboard"
                    className="mb-6 inline-flex items-center gap-2 text-sm font-semibold text-[#238B45] hover:text-[#123D2B]"
                >
                    <ArrowLeft size={17} />
                    Back to Dashboard
                </Link>

                <section className="mb-8">
                    <div className="mb-3 flex items-center gap-2 text-sm font-bold uppercase tracking-wider text-[#238B45]">
                        <ClipboardCheck size={17} />
                        Farmer Workspace
                    </div>

                    <h1 className="font-display text-3xl font-extrabold text-[#123D2B] sm:text-4xl">
                        Attendance Management
                    </h1>

                    <p className="mt-3 max-w-2xl text-sm leading-6 text-[#647267] sm:text-base">
                        Record daily attendance for workers accepted for this agricultural job.
                    </p>
                </section>

                {error && (
                    <div className="mb-5 flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                        <AlertCircle size={19} className="mt-0.5 shrink-0" />
                        <p>{error}</p>
                    </div>
                )}

                {success && (
                    <div className="mb-5 flex items-start gap-3 rounded-xl border border-green-200 bg-green-50 p-4 text-sm text-green-800">
                        <CheckCircle2 size={19} className="mt-0.5 shrink-0" />
                        <p>{success}</p>
                    </div>
                )}

                {loading ? (
                    <div className="rounded-2xl border border-[#E1EAE0] bg-white py-16 text-center">
                        <RefreshCw className="mx-auto animate-spin text-[#238B45]" size={30} />
                        <p className="mt-4 text-sm font-semibold text-[#647267]">
                            Loading job and workers...
                        </p>
                    </div>
                ) : job ? (
                    <>
                        <section className="mb-8 rounded-2xl border border-[#E1EAE0] bg-white p-5 shadow-sm sm:p-6">
                            <div className="flex flex-wrap items-start justify-between gap-3">
                                <div>
                                    <p className="text-xs font-bold uppercase tracking-wider text-[#829084]">
                                        Job #{job.id}
                                    </p>

                                    <h2 className="mt-2 text-2xl font-extrabold text-[#123D2B]">
                                        {job.title}
                                    </h2>

                                    <p className="mt-2 text-sm text-[#647267]">
                                        {job.description}
                                    </p>
                                </div>

                                <span className="rounded-full bg-[#E8F5E9] px-3 py-1.5 text-xs font-bold text-[#237A3D]">
                                    {job.status}
                                </span>
                            </div>

                            <div className="mt-6 grid gap-4 border-t border-[#EDF1EB] pt-5 sm:grid-cols-2 lg:grid-cols-3">
                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <IndianRupee size={17} className="text-[#238B45]" />
                                    ₹{Number(job.wagePerDay).toLocaleString('en-IN')}/day
                                </div>

                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <Users size={17} className="text-[#238B45]" />
                                    {workers.length} accepted workers
                                </div>

                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <MapPin size={17} className="text-[#238B45]" />
                                    {[job.village, job.district, job.state].filter(Boolean).join(', ')}
                                </div>

                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <CalendarDays size={17} className="text-[#238B45]" />
                                    {formatDate(job.startDate)} – {formatDate(job.endDate)}
                                </div>
                            </div>
                        </section>

                        <section className="mb-8 rounded-2xl border border-[#E1EAE0] bg-white p-5 shadow-sm sm:p-6">
                            <label
                                htmlFor="attendance-date"
                                className="block text-sm font-bold text-[#26332B]"
                            >
                                Select Attendance Date
                            </label>

                            <div className="mt-3 flex flex-col gap-3 sm:flex-row sm:items-center">
                                <input
                                    id="attendance-date"
                                    type="date"
                                    value={selectedDate}
                                    min={job.startDate}
                                    max={job.endDate < getToday() ? job.endDate : getToday()}
                                    onChange={event => {
                                        setSelectedDate(event.target.value)
                                        setError('')
                                        setSuccess('')
                                    }}
                                    className="w-full rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 text-sm text-[#26332B] outline-none focus:border-[#238B45] focus:ring-2 focus:ring-[#238B45]/10 sm:max-w-xs"
                                />

                                <span className="text-xs text-[#829084]">
                                    Attendance can only be recorded for dates within the job period and not in the future.
                                </span>
                            </div>

                            {!dateIsValid && (
                                <p className="mt-3 text-sm font-medium text-amber-700">
                                    Select a valid attendance date within this job's schedule.
                                </p>
                            )}
                        </section>

                        <section className="mb-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
                            {[
                                { label: 'Recorded', value: summary.total, icon: CalendarDays },
                                { label: 'Present', value: summary.present, icon: CheckCircle2 },
                                { label: 'Absent', value: summary.absent, icon: XCircle },
                                { label: 'Half Day', value: summary.halfDay, icon: Clock3 },
                            ].map(item => {
                                const Icon = item.icon

                                return (
                                    <div key={item.label} className="rounded-2xl border border-[#E1EAE0] bg-white p-5">
                                        <div className="flex items-center justify-between">
                                            <p className="text-sm font-medium text-[#718075]">
                                                {item.label}
                                            </p>
                                            <Icon size={20} className="text-[#238B45]" />
                                        </div>
                                        <p className="mt-2 text-3xl font-extrabold text-[#123D2B]">
                                            {item.value}
                                        </p>
                                    </div>
                                )
                            })}
                        </section>

                        <section>
                            <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
                                <div>
                                    <h2 className="text-xl font-extrabold text-[#183D2B]">
                                        Accepted Workers
                                    </h2>
                                    <p className="mt-1 text-sm text-[#718075]">
                                        Record attendance for {formatDate(selectedDate)}
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => fetchData(true)}
                                    disabled={refreshing}
                                    className="inline-flex items-center gap-2 rounded-xl border border-[#DCE6DA] bg-white px-4 py-2.5 text-sm font-semibold text-[#238B45] hover:bg-[#F1F7F0] disabled:opacity-50"
                                >
                                    <RefreshCw size={16} className={refreshing ? 'animate-spin' : ''} />
                                    Refresh
                                </button>
                            </div>

                            {workers.length === 0 ? (
                                <div className="rounded-2xl border border-dashed border-[#C9D9C8] bg-white px-5 py-16 text-center">
                                    <Users size={32} className="mx-auto text-[#238B45]" />
                                    <h3 className="mt-5 text-lg font-bold text-[#183D2B]">
                                        No accepted workers yet
                                    </h3>
                                    <p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[#718075]">
                                        Accept worker applications before recording attendance for this job.
                                    </p>
                                </div>
                            ) : (
                                <div className="space-y-5">
                                    {workers.map(worker => {
                                        const existingRecord = dateRecords.find(
                                            record => record.workerId === worker.workerId,
                                        )

                                        const alreadyRecorded = Boolean(existingRecord)
                                        const isSaving = savingWorkerId === worker.workerId

                                        return (
                                            <article
                                                key={worker.applicationId}
                                                className="rounded-2xl border border-[#E1EAE0] bg-white p-5 shadow-sm sm:p-6"
                                            >
                                                <div className="flex flex-wrap items-center justify-between gap-3">
                                                    <div className="flex items-center gap-3">
                                                        <div className="flex h-12 w-12 items-center justify-center rounded-full bg-[#E8F5E9] text-[#238B45]">
                                                            <UserRound size={23} />
                                                        </div>

                                                        <div>
                                                            <h3 className="text-lg font-extrabold text-[#183D2B]">
                                                                {worker.workerName || 'Worker'}
                                                            </h3>
                                                            <p className="mt-1 text-xs text-[#829084]">
                                                                Worker ID: {worker.workerId}
                                                            </p>
                                                        </div>
                                                    </div>

                                                    {alreadyRecorded && (
                                                        <span className={`rounded-full px-3 py-1.5 text-xs font-bold ${statusStyles[existingRecord.status] || 'bg-gray-100 text-gray-700'}`}>
                                                            {existingRecord.status.replace('_', ' ')}
                                                        </span>
                                                    )}
                                                </div>

                                                {alreadyRecorded ? (
                                                    <div className="mt-5 rounded-xl bg-[#F5FAF4] p-4">
                                                        <div className="flex items-center gap-2 text-sm font-bold text-green-800">
                                                            <CheckCircle2 size={17} />
                                                            Attendance already recorded
                                                        </div>

                                                        {existingRecord.remarks && (
                                                            <p className="mt-2 text-sm leading-6 text-[#526157]">
                                                                Remarks: {existingRecord.remarks}
                                                            </p>
                                                        )}

                                                        <p className="mt-2 text-xs text-[#829084]">
                                                            Attendance ID: #{existingRecord.attendanceId}
                                                        </p>
                                                    </div>
                                                ) : (
                                                    <div className="mt-5 grid gap-4 border-t border-[#EDF1EB] pt-5 md:grid-cols-2">
                                                        <div>
                                                            <label
                                                                htmlFor={`status-${worker.workerId}`}
                                                                className="mb-2 block text-sm font-semibold text-[#526157]"
                                                            >
                                                                Attendance Status
                                                            </label>

                                                            <select
                                                                id={`status-${worker.workerId}`}
                                                                value={attendanceValues[worker.workerId] || ''}
                                                                onChange={event => handleStatusChange(worker.workerId, event.target.value)}
                                                                disabled={!dateIsValid || isSaving}
                                                                className="w-full rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 text-sm outline-none focus:border-[#238B45] disabled:bg-gray-50"
                                                            >
                                                                <option value="">Select status</option>
                                                                {statusOptions.map(option => (
                                                                    <option key={option.value} value={option.value}>
                                                                        {option.label}
                                                                    </option>
                                                                ))}
                                                            </select>
                                                        </div>

                                                        <div>
                                                            <label
                                                                htmlFor={`remarks-${worker.workerId}`}
                                                                className="mb-2 block text-sm font-semibold text-[#526157]"
                                                            >
                                                                Remarks (Optional)
                                                            </label>

                                                            <input
                                                                id={`remarks-${worker.workerId}`}
                                                                type="text"
                                                                maxLength={500}
                                                                value={remarksValues[worker.workerId] || ''}
                                                                onChange={event => handleRemarksChange(worker.workerId, event.target.value)}
                                                                disabled={!dateIsValid || isSaving}
                                                                placeholder="Add a short note..."
                                                                className="w-full rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 text-sm outline-none focus:border-[#238B45] disabled:bg-gray-50"
                                                            />
                                                        </div>

                                                        <div className="md:col-span-2">
                                                            <button
                                                                type="button"
                                                                onClick={() => handleSubmit(worker.workerId)}
                                                                disabled={!dateIsValid || isSaving || !attendanceValues[worker.workerId]}
                                                                className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[#238B45] px-5 py-3 text-sm font-bold text-white transition hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:opacity-50 sm:w-auto"
                                                            >
                                                                {isSaving ? (
                                                                    <>
                                                                        <RefreshCw size={16} className="animate-spin" />
                                                                        Saving...
                                                                    </>
                                                                ) : (
                                                                    <>
                                                                        <CheckCircle2 size={17} />
                                                                        Save Attendance
                                                                    </>
                                                                )}
                                                            </button>
                                                        </div>
                                                    </div>
                                                )}
                                            </article>
                                        )
                                    })}
                                </div>
                            )}
                        </section>
                    </>
                ) : (
                    <div className="rounded-2xl border border-[#E1EAE0] bg-white p-8 text-center text-sm text-[#647267]">
                        Job details are unavailable.
                    </div>
                )}

                <footer className="mt-12 border-t border-[#E1EAE0] pt-6 text-center text-xs text-[#829084]">
                    Krushi Saheli · Growing Together. Empowering Agriculture.
                </footer>
            </main>
        </div>
    )
}
