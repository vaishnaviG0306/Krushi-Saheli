
import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
    ArrowLeft,
    Users,
    MapPin,
    CalendarDays,
    IndianRupee,
    RefreshCw,
    AlertCircle,
    CheckCircle2,
    Clock,
    XCircle,
    UserRound,
    MessageSquare,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import Logo from '../../components/common/Logo'
import EmploymentCompletionCard from '../../components/common/EmploymentCompletionCard'

function formatDate(date) {
    if (!date) return 'Not available'

    return new Date(date).toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}

function getStatusStyle(status) {
    switch (status) {
        case 'ACCEPTED':
            return 'bg-green-100 text-green-800'
        case 'REJECTED':
            return 'bg-red-100 text-red-700'
        case 'WITHDRAWN':
            return 'bg-gray-100 text-gray-600'
        default:
            return 'bg-amber-100 text-amber-800'
    }
}

function StatusIcon({ status }) {
    if (status === 'ACCEPTED') return <CheckCircle2 size={15} />
    if (status === 'REJECTED') return <XCircle size={15} />
    if (status === 'WITHDRAWN') return <XCircle size={15} />

    return <Clock size={15} />
}

export default function ManageApplicants() {
    const { jobId } = useParams()

    const [job, setJob] = useState(null)
    const [applicants, setApplicants] = useState([])
    const [completions, setCompletions] = useState([])

    const [loading, setLoading] = useState(true)
    const [actionId, setActionId] = useState(null)
    const [confirmingId, setConfirmingId] = useState(null)

    const [error, setError] = useState('')
    const [completionError, setCompletionError] = useState('')
    const [success, setSuccess] = useState('')

    const fetchData = useCallback(async () => {
        setLoading(true)
        setError('')
        setCompletionError('')

        const [jobResult, applicantsResult, completionsResult] =
            await Promise.allSettled([
                apiClient.get(`/jobs/${jobId}`),
                apiClient.get(`/applications/jobs/${jobId}/applicants`),
                apiClient.get('/employment-completion/farmer'),
            ])

        if (jobResult.status === 'fulfilled') {
            setJob(jobResult.value.data)
        } else {
            setError(
                jobResult.reason?.response?.data?.message ||
                'Unable to load job details. Please try again.',
            )
        }

        if (applicantsResult.status === 'fulfilled') {
            setApplicants(
                Array.isArray(applicantsResult.value.data)
                    ? applicantsResult.value.data
                    : [],
            )
        } else {
            setError(
                applicantsResult.reason?.response?.data?.message ||
                'Unable to load job applicants. Please try again.',
            )
        }

        if (completionsResult.status === 'fulfilled') {
            setCompletions(
                Array.isArray(completionsResult.value.data)
                    ? completionsResult.value.data
                    : [],
            )
        } else {
            setCompletionError(
                completionsResult.reason?.response?.data?.message ||
                'Unable to load employment completion records.',
            )
        }

        setLoading(false)
    }, [jobId])

    useEffect(() => {
        fetchData()
    }, [fetchData])

    const handleDecision = async (applicationId, decision) => {
        setActionId(applicationId)
        setError('')
        setSuccess('')

        try {
            const endpoint =
                `/applications/jobs/${jobId}/${applicationId}/${decision}`

            const response = await apiClient.patch(endpoint)

            setApplicants((previous) =>
                previous.map((applicant) =>
                    applicant.applicationId === applicationId
                        ? response.data
                        : applicant,
                ),
            )

            try {
                const updatedJob = await apiClient.get(`/jobs/${jobId}`)
                setJob(updatedJob.data)
            } catch {
                // The application decision was successful.
                // Keep the existing job details if refreshing them fails.
            }

            setSuccess(
                decision === 'accept'
                    ? 'Applicant accepted successfully.'
                    : 'Applicant rejected successfully.',
            )
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to update this application. Please try again.',
            )
        } finally {
            setActionId(null)
        }
    }

    const handleConfirmCompletion = async (applicationId) => {
        setConfirmingId(applicationId)
        setError('')
        setSuccess('')

        try {
            const response = await apiClient.post(
                '/employment-completion/confirm',
                { applicationId },
            )

            setCompletions((previous) => [
                ...previous.filter(
                    (item) => item.applicationId !== applicationId,
                ),
                response.data,
            ])

            setSuccess(
                'Your employment completion confirmation has been recorded successfully.',
            )
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to confirm employment completion. Please try again.',
            )
        } finally {
            setConfirmingId(null)
        }
    }

    const totalWorkers = job?.requiredWorkers || 0
    const filledVacancies = job?.vacanciesFilled || 0

    const remainingVacancies = Math.max(
        0,
        totalWorkers - filledVacancies,
    )

    const pendingCount = applicants.filter(
        (applicant) => applicant.status === 'PENDING',
    ).length

    const acceptedCount = applicants.filter(
        (applicant) => applicant.status === 'ACCEPTED',
    ).length

    const rejectedCount = applicants.filter(
        (applicant) => applicant.status === 'REJECTED',
    ).length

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
                        <Users size={17} />
                        Applicant Management
                    </div>

                    <h1 className="font-display text-3xl font-extrabold text-[#123D2B] sm:text-4xl">
                        Manage Applicants
                    </h1>

                    <p className="mt-3 max-w-2xl text-sm leading-6 text-[#647267] sm:text-base">
                        Review worker applications, select workers, and
                        confirm completed agricultural employment.
                    </p>
                </section>

                {error && (
                    <div className="mb-5 flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                        <AlertCircle size={19} className="mt-0.5 shrink-0" />
                        <p>{error}</p>
                    </div>
                )}

                {completionError && (
                    <div className="mb-5 flex items-start gap-3 rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
                        <AlertCircle size={19} className="mt-0.5 shrink-0" />
                        <div>
                            <p>{completionError}</p>
                            <p className="mt-1 text-xs">
                                Applicant management is still available.
                                Refresh to retry loading completion records.
                            </p>
                        </div>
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
                        <div className="mx-auto h-9 w-9 animate-spin rounded-full border-4 border-[#DCEBDD] border-t-[#238B45]" />
                        <p className="mt-4 text-sm font-semibold text-[#647267]">
                            Loading applicants...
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

                                    <p className="mt-2 text-sm leading-6 text-[#647267]">
                                        {job.description}
                                    </p>
                                </div>

                                <span className="rounded-full bg-[#E8F5E9] px-3 py-1.5 text-xs font-bold text-[#237A3D]">
                                    {job.status}
                                </span>
                            </div>

                            <div className="mt-6 grid gap-4 border-t border-[#EDF1EB] pt-5 sm:grid-cols-2 lg:grid-cols-4">
                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <IndianRupee size={17} className="text-[#238B45]" />
                                    ₹{Number(job.wagePerDay).toLocaleString('en-IN')}/day
                                </div>

                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <Users size={17} className="text-[#238B45]" />
                                    {remainingVacancies} vacancies remaining
                                </div>

                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <MapPin size={17} className="text-[#238B45]" />
                                    {[job.village, job.district, job.state]
                                        .filter(Boolean)
                                        .join(', ')}
                                </div>

                                <div className="flex items-center gap-2 text-sm text-[#526157]">
                                    <CalendarDays size={17} className="text-[#238B45]" />
                                    {formatDate(job.startDate)}
                                </div>
                            </div>
                        </section>

                        <section className="mb-8 grid gap-4 sm:grid-cols-3">
                            <div className="rounded-2xl border border-[#E1EAE0] bg-white p-5">
                                <p className="text-sm font-medium text-[#718075]">
                                    Pending Applications
                                </p>
                                <p className="mt-2 text-3xl font-extrabold text-amber-600">
                                    {pendingCount}
                                </p>
                            </div>

                            <div className="rounded-2xl border border-[#E1EAE0] bg-white p-5">
                                <p className="text-sm font-medium text-[#718075]">
                                    Accepted Workers
                                </p>
                                <p className="mt-2 text-3xl font-extrabold text-green-700">
                                    {acceptedCount}
                                </p>
                            </div>

                            <div className="rounded-2xl border border-[#E1EAE0] bg-white p-5">
                                <p className="text-sm font-medium text-[#718075]">
                                    Rejected Applications
                                </p>
                                <p className="mt-2 text-3xl font-extrabold text-red-600">
                                    {rejectedCount}
                                </p>
                            </div>
                        </section>

                        <section>
                            <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
                                <div>
                                    <h2 className="text-xl font-extrabold text-[#183D2B]">
                                        Worker Applications
                                    </h2>
                                    <p className="mt-1 text-sm text-[#718075]">
                                        {applicants.length} application
                                        {applicants.length === 1 ? '' : 's'} received
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={fetchData}
                                    disabled={loading}
                                    className="inline-flex items-center gap-2 rounded-xl border border-[#DCE6DA] bg-white px-4 py-2.5 text-sm font-semibold text-[#238B45] hover:bg-[#F1F7F0] disabled:opacity-50"
                                >
                                    <RefreshCw
                                        size={16}
                                        className={loading ? 'animate-spin' : ''}
                                    />
                                    Refresh
                                </button>
                            </div>

                            {applicants.length === 0 ? (
                                <div className="rounded-2xl border border-dashed border-[#C9D9C8] bg-white px-5 py-16 text-center">
                                    <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                        <Users size={26} />
                                    </div>

                                    <h3 className="mt-5 text-lg font-bold text-[#183D2B]">
                                        No applications received yet
                                    </h3>

                                    <p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[#718075]">
                                        When workers apply for this job,
                                        their applications will appear here.
                                    </p>
                                </div>
                            ) : (
                                <div className="space-y-5">
                                    {applicants.map((applicant) => {
                                        const completion = completions.find(
                                            (item) =>
                                                item.applicationId ===
                                                applicant.applicationId,
                                        )

                                        return (
                                            <article
                                                key={applicant.applicationId}
                                                className="rounded-2xl border border-[#E1EAE0] bg-white p-5 shadow-sm sm:p-6"
                                            >
                                                <div className="flex flex-wrap items-start justify-between gap-3">
                                                    <div className="flex items-center gap-3">
                                                        <div className="flex h-12 w-12 items-center justify-center rounded-full bg-[#E8F5E9] text-[#238B45]">
                                                            <UserRound size={23} />
                                                        </div>

                                                        <div>
                                                            <p className="text-xs font-semibold uppercase tracking-wider text-[#829084]">
                                                                Application #{applicant.applicationId}
                                                            </p>

                                                            <h3 className="mt-1 text-lg font-extrabold text-[#183D2B]">
                                                                {applicant.workerName || 'Worker'}
                                                            </h3>
                                                        </div>
                                                    </div>

                                                    <span
                                                        className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold ${getStatusStyle(applicant.status)}`}
                                                    >
                                                        <StatusIcon status={applicant.status} />
                                                        {applicant.status}
                                                    </span>
                                                </div>

                                                <div className="mt-5 flex items-center gap-2 text-sm text-[#647267]">
                                                    <CalendarDays size={16} className="text-[#238B45]" />
                                                    Applied: {formatDate(applicant.appliedAt)}
                                                </div>

                                                {applicant.coverMessage && (
                                                    <div className="mt-5 rounded-xl bg-[#F5FAF4] p-4">
                                                        <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-[#718075]">
                                                            <MessageSquare size={15} />
                                                            Cover Message
                                                        </div>

                                                        <p className="mt-2 text-sm leading-6 text-[#405448]">
                                                            {applicant.coverMessage}
                                                        </p>
                                                    </div>
                                                )}

                                                {applicant.status === 'PENDING' && (
                                                    <div className="mt-5 flex flex-wrap justify-end gap-3 border-t border-[#EDF1EB] pt-4">
                                                        <button
                                                            type="button"
                                                            onClick={() =>
                                                                handleDecision(
                                                                    applicant.applicationId,
                                                                    'reject',
                                                                )
                                                            }
                                                            disabled={actionId === applicant.applicationId}
                                                            className="rounded-xl border border-red-200 px-5 py-2.5 text-sm font-bold text-red-600 transition hover:bg-red-50 disabled:opacity-50"
                                                        >
                                                            {actionId === applicant.applicationId
                                                                ? 'Please wait...'
                                                                : 'Reject'}
                                                        </button>

                                                        <button
                                                            type="button"
                                                            onClick={() =>
                                                                handleDecision(
                                                                    applicant.applicationId,
                                                                    'accept',
                                                                )
                                                            }
                                                            disabled={
                                                                actionId === applicant.applicationId ||
                                                                remainingVacancies === 0
                                                            }
                                                            title={
                                                                remainingVacancies === 0
                                                                    ? 'All vacancies have been filled'
                                                                    : 'Accept this worker'
                                                            }
                                                            className="rounded-xl bg-[#238B45] px-5 py-2.5 text-sm font-bold text-white transition hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:opacity-50"
                                                        >
                                                            {actionId === applicant.applicationId
                                                                ? 'Please wait...'
                                                                : 'Accept Applicant'}
                                                        </button>
                                                    </div>
                                                )}

                                                {applicant.status === 'ACCEPTED' && (
                                                    <EmploymentCompletionCard
                                                        completion={
                                                            completion || {
                                                                applicationId: applicant.applicationId,
                                                                status: 'IN_PROGRESS',
                                                            }
                                                        }
                                                        role="FARMER"
                                                        onConfirm={handleConfirmCompletion}
                                                        confirming={
                                                            confirmingId === applicant.applicationId
                                                        }
                                                    />
                                                )}
                                            </article>
                                        )
                                    })}
                                </div>
                            )}
                        </section>
                    </>
                ) : null}

                <footer className="mt-12 border-t border-[#E1EAE0] pt-6 text-center text-xs text-[#829084]">
                    Krushi Saheli · Growing Together. Empowering Agriculture.
                </footer>
            </main>
        </div>
    )
}
