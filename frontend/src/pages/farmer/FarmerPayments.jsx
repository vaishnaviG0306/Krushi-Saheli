
import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
    ArrowLeft,
    Wallet,
    IndianRupee,
    RefreshCw,
    CheckCircle2,
    AlertCircle,
    Clock3,
    UserRound,
    BriefcaseBusiness,
    CalendarDays,
    Banknote,
    CreditCard,
    Receipt,
    CircleDollarSign,
    Sprout,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import Logo from '../../components/common/Logo'

const paymentMethods = [
    { value: 'CASH', label: 'Cash', icon: Banknote },
    { value: 'UPI', label: 'UPI', icon: CreditCard },
    { value: 'BANK_TRANSFER', label: 'Bank Transfer', icon: Wallet },
    { value: 'OTHER', label: 'Other', icon: Receipt },
]

const initialPaymentForm = {
    paymentMethod: 'CASH',
    transactionReference: '',
    notes: '',
}

function formatCurrency(amount) {
    const value = Number(amount || 0)

    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    }).format(value)
}

function formatDate(date) {
    if (!date) return 'Not recorded'

    return new Date(date).toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}

function formatDateTime(date) {
    if (!date) return 'Not recorded'

    return new Date(date).toLocaleString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
        hour: 'numeric',
        minute: '2-digit',
    })
}

function formatMethod(method) {
    return paymentMethods.find((item) => item.value === method)?.label ||
        method?.replaceAll('_', ' ') ||
        'Not specified'
}

function StatusBadge({ status }) {
    const paid = status === 'PAID'

    return (
        <span
            className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold ${
                paid
                    ? 'bg-[#E8F5E9] text-[#238B45]'
                    : 'bg-amber-50 text-amber-700'
            }`}
        >
            {paid ? <CheckCircle2 size={14} /> : <Clock3 size={14} />}
            {paid ? 'Paid' : 'Pending'}
        </span>
    )
}

export default function FarmerPayments() {
    const [payments, setPayments] = useState([])
    const [eligibleApplications, setEligibleApplications] = useState([])
    const [loading, setLoading] = useState(true)
    const [creatingId, setCreatingId] = useState(null)
    const [markingId, setMarkingId] = useState(null)
    const [expandedId, setExpandedId] = useState(null)
    const [forms, setForms] = useState({})
    const [message, setMessage] = useState(null)

    const fetchPaymentData = useCallback(async () => {
        setLoading(true)
        setMessage(null)

        try {
            const [paymentsResponse, jobsResponse, completionResponse] =
                await Promise.all([
                    apiClient.get('/payments/farmer'),
                    apiClient.get('/jobs/my-jobs'),
                    apiClient.get('/employment-completion/farmer'),
                ])

            const paymentList = Array.isArray(paymentsResponse.data)
                ? paymentsResponse.data
                : []

            const jobs = Array.isArray(jobsResponse.data)
                ? jobsResponse.data
                : []

            const completions = Array.isArray(completionResponse.data)
                ? completionResponse.data
                : []

            setPayments(paymentList)

            const completedApplicationIds = new Set(
                completions
                    .filter((item) => item.status === 'COMPLETED')
                    .map((item) => Number(item.applicationId)),
            )

            const alreadyPaidApplicationIds = new Set(
                paymentList.map((payment) => Number(payment.applicationId)),
            )

            const jobResults = await Promise.allSettled(
                jobs.map(async (job) => {
                    const response = await apiClient.get(
                        `/applications/jobs/${job.id}/applicants`,
                    )

                    return Array.isArray(response.data)
                        ? response.data
                        : []
                }),
            )

            const applicants = jobResults
                .filter((result) => result.status === 'fulfilled')
                .flatMap((result) => result.value)

            const eligible = applicants.filter((application) => {
                const applicationId = Number(application.applicationId)

                return (
                    application.status === 'ACCEPTED' &&
                    completedApplicationIds.has(applicationId) &&
                    !alreadyPaidApplicationIds.has(applicationId)
                )
            })

            setEligibleApplications(eligible)

        } catch (error) {
            setMessage({
                type: 'error',
                text:
                    error.response?.data?.message ||
                    'Unable to load payment information. Please refresh and try again.',
            })
        } finally {
            setLoading(false)
        }
    }, [])

    useEffect(() => {
        fetchPaymentData()
    }, [fetchPaymentData])

    const getForm = (applicationId) => (
        forms[applicationId] || initialPaymentForm
    )

    const handleFormChange = (applicationId, field, value) => {
        setForms((previous) => ({
            ...previous,
            [applicationId]: {
                ...getForm(applicationId),
                [field]: value,
            },
        }))
    }

    const handleCreatePayment = async (applicationId) => {
        const form = getForm(applicationId)

        setCreatingId(applicationId)
        setMessage(null)

        try {
            const payload = {
                applicationId: Number(applicationId),
                paymentMethod: form.paymentMethod,
                transactionReference:
                    form.transactionReference.trim() || null,
                notes: form.notes.trim() || null,
            }

            const response = await apiClient.post('/payments', payload)

            const createdPayment = response.data

            setPayments((previous) => [
                createdPayment,
                ...previous,
            ])

            setEligibleApplications((previous) =>
                previous.filter(
                    (item) =>
                        Number(item.applicationId) !== Number(applicationId),
                ),
            )

            setExpandedId(null)

            setMessage({
                type: 'success',
                text: `Payment record created successfully. Calculated amount: ${formatCurrency(createdPayment.amount)}.`,
            })

            setForms((previous) => ({
                ...previous,
                [applicationId]: initialPaymentForm,
            }))

        } catch (error) {
            setMessage({
                type: 'error',
                text:
                    error.response?.data?.message ||
                    'Unable to create the payment record. Make sure attendance has been recorded and employment is completed.',
            })
        } finally {
            setCreatingId(null)
        }
    }

    const handleMarkPaid = async (paymentId) => {
        setMarkingId(paymentId)
        setMessage(null)

        try {
            await apiClient.patch(
                `/payments/${paymentId}/mark-paid`,
            )

            setMessage({
                type: 'success',
                text: 'Payment status updated to Paid successfully.',
            })

            await fetchPaymentData()

        } catch (error) {
            setMessage({
                type: 'error',
                text:
                    error.response?.data?.message ||
                    'Unable to update payment status. Please try again.',
            })
        } finally {
            setMarkingId(null)
        }
    }

    const paidPayments = payments.filter(
        (payment) => payment.status === 'PAID',
    )

    const pendingPayments = payments.filter(
        (payment) => payment.status === 'PENDING',
    )

    const totalPaid = paidPayments.reduce(
        (total, payment) => total + Number(payment.amount || 0),
        0,
    )

    const totalPending = pendingPayments.reduce(
        (total, payment) => total + Number(payment.amount || 0),
        0,
    )

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">

            {/* Header */}
            <header className="sticky top-0 z-40 border-b border-[#E5EDE3] bg-white">
                <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 lg:px-8">
                    <Logo />

                    <Link
                        to="/farmer/dashboard"
                        className="inline-flex items-center gap-2 rounded-xl border border-[#DCE8DC] px-4 py-2.5 text-sm font-bold text-[#123D2B] transition hover:bg-[#F0F6EF]"
                    >
                        <ArrowLeft size={17} />
                        Dashboard
                    </Link>
                </div>
            </header>

            <main className="mx-auto max-w-7xl px-5 py-8 lg:px-8">

                {/* Page heading */}
                <section className="mb-8 flex flex-col justify-between gap-5 rounded-3xl bg-[#123D2B] p-7 text-white sm:flex-row sm:items-center lg:p-9">
                    <div>
                        <div className="mb-3 flex items-center gap-2 text-sm font-semibold text-[#B8E2C0]">
                            <Wallet size={18} />
                            Farmer Workspace
                        </div>

                        <h1 className="font-display text-3xl font-extrabold sm:text-4xl">
                            Payments & Earnings
                        </h1>

                        <p className="mt-3 max-w-xl text-sm leading-6 text-[#D5E7D8]">
                            Review completed employment, create worker
                            payment records, and track payment status.
                        </p>
                    </div>

                    <button
                        onClick={fetchPaymentData}
                        disabled={loading}
                        className="inline-flex shrink-0 items-center justify-center gap-2 rounded-xl bg-[#4CAF50] px-5 py-3.5 font-bold text-white transition hover:bg-[#3D9844] disabled:opacity-60"
                    >
                        <RefreshCw
                            size={18}
                            className={loading ? 'animate-spin' : ''}
                        />
                        Refresh
                    </button>
                </section>

                {/* Notification */}
                {message && (
                    <div
                        className={`mb-6 flex items-start gap-3 rounded-xl border p-4 ${
                            message.type === 'success'
                                ? 'border-[#B9DFC0] bg-[#E8F5E9] text-[#246B35]'
                                : 'border-red-200 bg-red-50 text-red-700'
                        }`}
                    >
                        {message.type === 'success'
                            ? <CheckCircle2 size={20} />
                            : <AlertCircle size={20} />
                        }

                        <p className="text-sm font-medium">
                            {message.text}
                        </p>
                    </div>
                )}

                {/* Payment summary */}
                <section className="mb-9 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">

                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-[#829087]">
                                    Total Payment Records
                                </p>
                                <p className="mt-2 text-3xl font-extrabold text-[#123D2B]">
                                    {loading ? '—' : payments.length}
                                </p>
                            </div>
                            <div className="rounded-xl bg-[#E8F5E9] p-3 text-[#238B45]">
                                <Receipt size={23} />
                            </div>
                        </div>
                    </div>

                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-[#829087]">
                                    Total Paid
                                </p>
                                <p className="mt-2 text-2xl font-extrabold text-[#238B45]">
                                    {loading ? '—' : formatCurrency(totalPaid)}
                                </p>
                            </div>
                            <div className="rounded-xl bg-[#E8F5E9] p-3 text-[#238B45]">
                                <CheckCircle2 size={23} />
                            </div>
                        </div>
                    </div>

                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-[#829087]">
                                    Pending Amount
                                </p>
                                <p className="mt-2 text-2xl font-extrabold text-amber-700">
                                    {loading ? '—' : formatCurrency(totalPending)}
                                </p>
                            </div>
                            <div className="rounded-xl bg-amber-50 p-3 text-amber-600">
                                <Clock3 size={23} />
                            </div>
                        </div>
                    </div>

                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-[#829087]">
                                    Ready for Payment
                                </p>
                                <p className="mt-2 text-3xl font-extrabold text-[#123D2B]">
                                    {loading ? '—' : eligibleApplications.length}
                                </p>
                            </div>
                            <div className="rounded-xl bg-[#F0F5E8] p-3 text-[#718F36]">
                                <CircleDollarSign size={23} />
                            </div>
                        </div>
                    </div>

                </section>

                {/* Payment instructions */}
                <div className="mb-8 flex items-start gap-3 rounded-2xl border border-[#DCE9D8] bg-[#E8F5E9] p-5">
                    <Sprout size={21} className="mt-0.5 shrink-0 text-[#238B45]" />
                    <div>
                        <h3 className="font-extrabold text-[#123D2B]">
                            How worker payments are recorded
                        </h3>
                        <p className="mt-1 text-sm leading-6 text-[#526157]">
                            Payment amounts are calculated by the server
                            using recorded attendance: Present counts as a
                            full day, Half Day as half the daily wage, and
                            Absent as zero. Create a payment record first,
                            then mark it as Paid after you have completed
                            the actual payment.
                        </p>
                        <p className="mt-2 text-xs font-semibold text-[#718078]">
                            This feature records payments; it does not
                            transfer money or connect to a payment gateway.
                        </p>
                    </div>
                </div>

                {/* Loading state */}
                {loading ? (
                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-14 text-center">
                        <RefreshCw
                            size={30}
                            className="mx-auto animate-spin text-[#238B45]"
                        />
                        <p className="mt-4 text-sm font-medium text-[#829087]">
                            Loading payment information...
                        </p>
                    </div>
                ) : (
                    <>
                        {/* Eligible applications */}
                        <section className="mb-10">
                            <div className="mb-5">
                                <h2 className="text-2xl font-extrabold text-[#123D2B]">
                                    Completed Work
                                </h2>
                                <p className="mt-1 text-sm text-[#829087]">
                                    Completed employments eligible for payment records.
                                </p>
                            </div>

                            {eligibleApplications.length === 0 ? (
                                <div className="rounded-2xl border border-dashed border-[#C9D9C7] bg-white px-6 py-12 text-center">
                                    <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                        <CheckCircle2 size={27} />
                                    </div>

                                    <h3 className="mt-4 text-lg font-extrabold text-[#123D2B]">
                                        No completed work awaiting payment
                                    </h3>

                                    <p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[#829087]">
                                        Once a worker and farmer both confirm
                                        employment completion, the application
                                        will appear here if no payment record
                                        exists yet.
                                    </p>
                                </div>
                            ) : (
                                <div className="grid gap-5 lg:grid-cols-2">
                                    {eligibleApplications.map((application) => {
                                        const applicationId = application.applicationId
                                        const expanded = expandedId === applicationId
                                        const form = getForm(applicationId)

                                        return (
                                            <article
                                                key={applicationId}
                                                className="overflow-hidden rounded-2xl border border-[#E4EDE2] bg-white"
                                            >
                                                <div className="p-6">
                                                    <div className="flex items-start justify-between gap-3">
                                                        <div>
                                                            <span className="rounded-lg bg-[#E8F5E9] px-3 py-1 text-xs font-bold text-[#238B45]">
                                                                Completed Employment
                                                            </span>

                                                            <h3 className="mt-3 text-lg font-extrabold text-[#123D2B]">
                                                                {application.jobTitle || 'Agricultural Job'}
                                                            </h3>
                                                        </div>

                                                        <CheckCircle2
                                                            size={23}
                                                            className="shrink-0 text-[#238B45]"
                                                        />
                                                    </div>

                                                    <div className="mt-5 grid grid-cols-2 gap-4">
                                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                                            <UserRound size={17} className="shrink-0 text-[#238B45]" />
                                                            <span>{application.workerName || 'Worker'}</span>
                                                        </div>

                                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                                            <BriefcaseBusiness size={17} className="shrink-0 text-[#238B45]" />
                                                            <span>Job #{application.jobId}</span>
                                                        </div>
                                                    </div>

                                                    <div className="mt-5 rounded-xl bg-[#F5FAF4] p-4">
                                                        <p className="text-xs font-semibold text-[#829087]">
                                                            Application ID
                                                        </p>
                                                        <p className="mt-1 font-bold text-[#123D2B]">
                                                            #{applicationId}
                                                        </p>
                                                        <p className="mt-2 text-xs leading-5 text-[#718078]">
                                                            Final payment amount will be calculated from the recorded attendance.
                                                        </p>
                                                    </div>

                                                    <button
                                                        onClick={() => {
                                                            setExpandedId(
                                                                expanded ? null : applicationId,
                                                            )
                                                            setMessage(null)
                                                        }}
                                                        className="mt-5 w-full rounded-xl bg-[#238B45] px-5 py-3 font-bold text-white transition hover:bg-[#176C34]"
                                                    >
                                                        {expanded
                                                            ? 'Close Payment Form'
                                                            : 'Create Payment Record'
                                                        }
                                                    </button>
                                                </div>

                                                {expanded && (
                                                    <div className="border-t border-[#E4EDE2] bg-[#FAFCF9] p-6">
                                                        <h4 className="mb-4 font-extrabold text-[#123D2B]">
                                                            Payment Details
                                                        </h4>

                                                        <div className="space-y-4">
                                                            <div>
                                                                <label className="mb-2 block text-sm font-bold text-[#26332B]">
                                                                    Payment Method *
                                                                </label>

                                                                <select
                                                                    value={form.paymentMethod}
                                                                    onChange={(event) =>
                                                                        handleFormChange(
                                                                            applicationId,
                                                                            'paymentMethod',
                                                                            event.target.value,
                                                                        )
                                                                    }
                                                                    className="w-full rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 outline-none focus:border-[#238B45]"
                                                                >
                                                                    {paymentMethods.map((method) => (
                                                                        <option
                                                                            key={method.value}
                                                                            value={method.value}
                                                                        >
                                                                            {method.label}
                                                                        </option>
                                                                    ))}
                                                                </select>
                                                            </div>

                                                            <div>
                                                                <label className="mb-2 block text-sm font-bold text-[#26332B]">
                                                                    Transaction Reference
                                                                </label>

                                                                <input
                                                                    type="text"
                                                                    maxLength={100}
                                                                    value={form.transactionReference}
                                                                    onChange={(event) =>
                                                                        handleFormChange(
                                                                            applicationId,
                                                                            'transactionReference',
                                                                            event.target.value,
                                                                        )
                                                                    }
                                                                    placeholder="Optional transaction ID or reference"
                                                                    className="w-full rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 outline-none focus:border-[#238B45]"
                                                                />
                                                            </div>

                                                            <div>
                                                                <label className="mb-2 block text-sm font-bold text-[#26332B]">
                                                                    Notes
                                                                </label>

                                                                <textarea
                                                                    rows={3}
                                                                    maxLength={500}
                                                                    value={form.notes}
                                                                    onChange={(event) =>
                                                                        handleFormChange(
                                                                            applicationId,
                                                                            'notes',
                                                                            event.target.value,
                                                                        )
                                                                    }
                                                                    placeholder="Optional payment notes..."
                                                                    className="w-full resize-y rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 outline-none focus:border-[#238B45]"
                                                                />
                                                            </div>

                                                            <button
                                                                onClick={() =>
                                                                    handleCreatePayment(applicationId)
                                                                }
                                                                disabled={creatingId === applicationId}
                                                                className="w-full rounded-xl bg-[#123D2B] px-5 py-3 font-bold text-white transition hover:bg-[#238B45] disabled:cursor-not-allowed disabled:opacity-60"
                                                            >
                                                                {creatingId === applicationId
                                                                    ? 'Creating Payment...'
                                                                    : 'Confirm & Create Payment'
                                                                }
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

                        {/* Existing payment records */}
                        <section>
                            <div className="mb-5">
                                <h2 className="text-2xl font-extrabold text-[#123D2B]">
                                    Payment History
                                </h2>
                                <p className="mt-1 text-sm text-[#829087]">
                                    View payment records and update pending payments.
                                </p>
                            </div>

                            {payments.length === 0 ? (
                                <div className="rounded-2xl border border-dashed border-[#C9D9C7] bg-white px-6 py-12 text-center">
                                    <Wallet
                                        size={30}
                                        className="mx-auto text-[#9BA99D]"
                                    />
                                    <h3 className="mt-4 font-extrabold text-[#123D2B]">
                                        No payment records yet
                                    </h3>
                                    <p className="mt-2 text-sm text-[#829087]">
                                        Payment records you create will appear here.
                                    </p>
                                </div>
                            ) : (
                                <div className="space-y-4">
                                    {payments.map((payment) => (
                                        <article
                                            key={payment.paymentId}
                                            className="rounded-2xl border border-[#E4EDE2] bg-white p-5 sm:p-6"
                                        >
                                            <div className="flex flex-col justify-between gap-5 sm:flex-row sm:items-start">
                                                <div className="min-w-0 flex-1">
                                                    <div className="flex flex-wrap items-center gap-3">
                                                        <h3 className="text-lg font-extrabold text-[#123D2B]">
                                                            {payment.jobTitle || 'Agricultural Job'}
                                                        </h3>

                                                        <StatusBadge status={payment.status} />
                                                    </div>

                                                    <div className="mt-4 grid gap-3 sm:grid-cols-2">
                                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                                            <UserRound size={17} className="shrink-0 text-[#238B45]" />
                                                            <span>
                                                                Worker: {payment.workerName || 'Worker'}
                                                            </span>
                                                        </div>

                                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                                            <BriefcaseBusiness size={17} className="shrink-0 text-[#238B45]" />
                                                            <span>
                                                                Job #{payment.jobId}
                                                            </span>
                                                        </div>

                                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                                            <Receipt size={17} className="shrink-0 text-[#238B45]" />
                                                            <span>
                                                                Payment #{payment.paymentId}
                                                            </span>
                                                        </div>

                                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                                            <CalendarDays size={17} className="shrink-0 text-[#238B45]" />
                                                            <span>
                                                                Created {formatDate(payment.createdAt)}
                                                            </span>
                                                        </div>
                                                    </div>

                                                    <div className="mt-4 flex flex-wrap gap-x-5 gap-y-2 text-xs text-[#829087]">
                                                        <span>
                                                            Method: {formatMethod(payment.paymentMethod)}
                                                        </span>

                                                        {payment.transactionReference && (
                                                            <span>
                                                                Reference: {payment.transactionReference}
                                                            </span>
                                                        )}
                                                    </div>

                                                    {payment.notes && (
                                                        <p className="mt-3 rounded-lg bg-[#F5FAF4] p-3 text-sm text-[#647267]">
                                                            {payment.notes}
                                                        </p>
                                                    )}

                                                    {payment.paymentDate && (
                                                        <p className="mt-3 text-xs text-[#829087]">
                                                            Marked paid: {formatDateTime(payment.paymentDate)}
                                                        </p>
                                                    )}
                                                </div>

                                                <div className="shrink-0 sm:min-w-48 sm:text-right">
                                                    <p className="text-xs font-semibold text-[#829087]">
                                                        Payment Amount
                                                    </p>

                                                    <p className="mt-1 text-2xl font-extrabold text-[#123D2B]">
                                                        {formatCurrency(payment.amount)}
                                                    </p>

                                                    {payment.status === 'PENDING' && (
                                                        <button
                                                            onClick={() =>
                                                                handleMarkPaid(payment.paymentId)
                                                            }
                                                            disabled={markingId === payment.paymentId}
                                                            className="mt-4 w-full rounded-xl bg-[#238B45] px-4 py-3 text-sm font-bold text-white transition hover:bg-[#176C34] disabled:cursor-not-allowed disabled:opacity-60"
                                                        >
                                                            {markingId === payment.paymentId
                                                                ? 'Updating...'
                                                                : 'Mark as Paid'
                                                            }
                                                        </button>
                                                    )}
                                                </div>
                                            </div>
                                        </article>
                                    ))}
                                </div>
                            )}
                        </section>
                    </>
                )}

                <footer className="mt-12 border-t border-[#E1EADF] py-6 text-center text-xs text-[#829087]">
                    Krushi Saheli · Growing Together. Empowering Agriculture.
                </footer>
            </main>
        </div>
    )
}
