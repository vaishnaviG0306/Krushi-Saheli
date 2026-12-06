
import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
    Wallet,
    ArrowLeft,
    RefreshCw,
    IndianRupee,
    CalendarDays,
    BriefcaseBusiness,
    UserRound,
    CheckCircle2,
    Clock3,
    AlertCircle,
    Receipt,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'

function formatDate(dateValue) {
    if (!dateValue) return 'Not available'

    const date = new Date(dateValue)

    if (Number.isNaN(date.getTime())) return 'Not available'

    return date.toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}

function formatAmount(amount) {
    return Number(amount || 0).toLocaleString('en-IN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    })
}

function formatMethod(method) {
    if (!method) return 'Not specified'

    return method
        .replaceAll('_', ' ')
        .toLowerCase()
        .replace(/\b\w/g, (letter) => letter.toUpperCase())
}

function StatusBadge({ status }) {
    const isPaid = status === 'PAID'

    return (
        <span
            className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-extrabold ${
                isPaid
                    ? 'bg-[#E8F5E9] text-[#238B45]'
                    : 'bg-amber-50 text-amber-700'
            }`}
        >
            {isPaid ? (
                <CheckCircle2 size={14} />
            ) : (
                <Clock3 size={14} />
            )}

            {status || 'PENDING'}
        </span>
    )
}

export default function PaymentHistory() {
    const [payments, setPayments] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const fetchPayments = useCallback(async () => {
        try {
            setLoading(true)
            setError('')

            const response = await apiClient.get('/payments/my-payments')

            const data = response.data

            const paymentList = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : []

            setPayments(paymentList)
        } catch (err) {
            console.error('Unable to fetch payment history:', err)

            setError(
                err.response?.data?.message ||
                'Unable to load your payment history. Please try again.',
            )
        } finally {
            setLoading(false)
        }
    }, [])

    useEffect(() => {
        fetchPayments()
    }, [fetchPayments])

    const totalPaid = payments
        .filter((payment) => payment.status === 'PAID')
        .reduce((total, payment) => total + Number(payment.amount || 0), 0)

    const pendingAmount = payments
        .filter((payment) => payment.status === 'PENDING')
        .reduce((total, payment) => total + Number(payment.amount || 0), 0)

    const paidCount = payments.filter(
        (payment) => payment.status === 'PAID',
    ).length

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">

            {/* Header */}
            <header className="border-b border-[#E5EDE3] bg-white">
                <div className="mx-auto flex max-w-6xl items-center justify-between px-5 py-4 sm:px-8">
                    <Link
                        to="/worker/dashboard"
                        className="inline-flex items-center gap-2 text-sm font-bold text-[#238B45] transition hover:text-[#123D2B]"
                    >
                        <ArrowLeft size={18} />
                        Back to Dashboard
                    </Link>

                    <span className="hidden text-xs font-semibold text-[#829087] sm:block">
                        Worker Workspace
                    </span>
                </div>
            </header>

            <main className="mx-auto max-w-6xl px-5 py-8 sm:px-8 lg:py-10">

                {/* Page heading */}
                <section className="mb-8">
                    <div className="mb-3 flex items-center gap-2 text-sm font-semibold text-[#238B45]">
                        <Wallet size={18} />
                        Earnings & Payments
                    </div>

                    <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
                        <div>
                            <h1 className="text-3xl font-extrabold tracking-tight text-[#123D2B] sm:text-4xl">
                                My Payment History
                            </h1>

                            <p className="mt-3 max-w-2xl text-sm leading-6 text-[#829087]">
                                View your earnings, completed payments and
                                pending amounts from agricultural work.
                            </p>
                        </div>

                        <button
                            type="button"
                            onClick={fetchPayments}
                            disabled={loading}
                            className="inline-flex items-center justify-center gap-2 self-start rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 text-sm font-bold text-[#238B45] transition hover:bg-[#E8F5E9] disabled:opacity-50 sm:self-auto"
                        >
                            <RefreshCw
                                size={17}
                                className={loading ? 'animate-spin' : ''}
                            />
                            Refresh
                        </button>
                    </div>
                </section>

                {/* Summary */}
                <section className="mb-8 grid gap-4 sm:grid-cols-3">

                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-[#829087]">
                                    Total Earnings
                                </p>

                                <p className="mt-2 text-2xl font-extrabold text-[#123D2B]">
                                    {loading ? '—' : `₹${formatAmount(totalPaid)}`}
                                </p>

                                <p className="mt-1 text-xs text-[#829087]">
                                    Successfully paid
                                </p>
                            </div>

                            <div className="rounded-xl bg-[#E8F5E9] p-3 text-[#238B45]">
                                <IndianRupee size={23} />
                            </div>
                        </div>
                    </div>

                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-[#829087]">
                                    Pending Amount
                                </p>

                                <p className="mt-2 text-2xl font-extrabold text-[#123D2B]">
                                    {loading ? '—' : `₹${formatAmount(pendingAmount)}`}
                                </p>

                                <p className="mt-1 text-xs text-[#829087]">
                                    Awaiting payment
                                </p>
                            </div>

                            <div className="rounded-xl bg-[#FFF4E5] p-3 text-[#C58A38]">
                                <Clock3 size={23} />
                            </div>
                        </div>
                    </div>

                    <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-[#829087]">
                                    Completed Payments
                                </p>

                                <p className="mt-2 text-2xl font-extrabold text-[#123D2B]">
                                    {loading ? '—' : paidCount}
                                </p>

                                <p className="mt-1 text-xs text-[#829087]">
                                    Payments received
                                </p>
                            </div>

                            <div className="rounded-xl bg-[#EDF2FF] p-3 text-[#5574B8]">
                                <Receipt size={23} />
                            </div>
                        </div>
                    </div>

                </section>

                {/* Information */}
                <section className="mb-8 flex items-start gap-3 rounded-2xl border border-[#D8E9D8] bg-[#E8F5E9] p-5">
                    <CheckCircle2
                        size={21}
                        className="mt-0.5 shrink-0 text-[#238B45]"
                    />

                    <div>
                        <h2 className="text-sm font-extrabold text-[#123D2B]">
                            Transparent payment tracking
                        </h2>

                        <p className="mt-1 text-sm leading-6 text-[#526B56]">
                            Payment status is updated by the farmer after
                            completing the actual payment. A PENDING record
                            does not mean the money has been transferred.
                        </p>
                    </div>
                </section>

                {/* Error */}
                {error && (
                    <div className="mb-6 flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-red-700">
                        <AlertCircle size={20} />

                        <div>
                            <p className="text-sm font-bold">
                                Unable to load payment history
                            </p>

                            <p className="mt-1 text-sm">
                                {error}
                            </p>

                            <button
                                type="button"
                                onClick={fetchPayments}
                                className="mt-3 text-sm font-bold underline"
                            >
                                Try again
                            </button>
                        </div>
                    </div>
                )}

                {/* Payment history */}
                <section className="overflow-hidden rounded-2xl border border-[#E4EDE2] bg-white">

                    <div className="border-b border-[#EDF1EA] px-6 py-5">
                        <h2 className="text-lg font-extrabold text-[#123D2B]">
                            Payment Records
                        </h2>

                        <p className="mt-1 text-sm text-[#829087]">
                            Your payment history across all completed jobs.
                        </p>
                    </div>

                    {loading ? (
                        <div className="py-16 text-center">
                            <RefreshCw
                                size={28}
                                className="mx-auto animate-spin text-[#238B45]"
                            />

                            <p className="mt-3 text-sm text-[#829087]">
                                Loading your payment records...
                            </p>
                        </div>
                    ) : error ? (
                        <div className="px-6 py-12 text-center">
                            <p className="text-sm text-[#829087]">
                                Refresh the page after resolving the error.
                            </p>
                        </div>
                    ) : payments.length === 0 ? (
                        <div className="px-6 py-16 text-center">
                            <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                <Wallet size={30} />
                            </div>

                            <h3 className="mt-5 text-lg font-extrabold text-[#123D2B]">
                                No payment records yet
                            </h3>

                            <p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[#829087]">
                                Once a farmer creates a payment record for
                                your completed agricultural work, it will
                                appear here.
                            </p>

                            <Link
                                to="/worker/applications"
                                className="mt-6 inline-flex items-center gap-2 rounded-xl bg-[#238B45] px-5 py-3 text-sm font-bold text-white transition hover:bg-[#123D2B]"
                            >
                                View My Applications
                            </Link>
                        </div>
                    ) : (
                        <div className="divide-y divide-[#EDF1EA]">
                            {payments.map((payment) => (
                                <article
                                    key={payment.paymentId}
                                    className="p-6 transition hover:bg-[#FAFCF9] sm:p-7"
                                >
                                    <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-start">
                                        <div>
                                            <div className="flex flex-wrap items-center gap-3">
                                                <h3 className="text-lg font-extrabold text-[#123D2B]">
                                                    {payment.jobTitle || 'Agricultural Work'}
                                                </h3>

                                                <StatusBadge status={payment.status} />
                                            </div>

                                            <p className="mt-2 text-xs font-medium text-[#829087]">
                                                Payment #{payment.paymentId}
                                                {' · '}
                                                Application #{payment.applicationId}
                                            </p>
                                        </div>

                                        <div className="sm:text-right">
                                            <p className="text-xs font-semibold text-[#829087]">
                                                Payment Amount
                                            </p>

                                            <p className="mt-1 text-2xl font-extrabold text-[#238B45]">
                                                ₹{formatAmount(payment.amount)}
                                            </p>
                                        </div>
                                    </div>

                                    <div className="mt-6 grid gap-4 border-t border-[#EDF1EA] pt-5 sm:grid-cols-2 lg:grid-cols-3">

                                        <div className="flex items-start gap-3">
                                            <div className="rounded-lg bg-[#F0F6EF] p-2 text-[#238B45]">
                                                <BriefcaseBusiness size={17} />
                                            </div>

                                            <div>
                                                <p className="text-xs text-[#829087]">
                                                    Job ID
                                                </p>

                                                <p className="mt-1 text-sm font-bold text-[#26332B]">
                                                    #{payment.jobId}
                                                </p>
                                            </div>
                                        </div>

                                        <div className="flex items-start gap-3">
                                            <div className="rounded-lg bg-[#F0F6EF] p-2 text-[#238B45]">
                                                <UserRound size={17} />
                                            </div>

                                            <div>
                                                <p className="text-xs text-[#829087]">
                                                    Farmer
                                                </p>

                                                <p className="mt-1 text-sm font-bold text-[#26332B]">
                                                    {payment.farmerName || 'Not available'}
                                                </p>
                                            </div>
                                        </div>

                                        <div className="flex items-start gap-3">
                                            <div className="rounded-lg bg-[#F0F6EF] p-2 text-[#238B45]">
                                                <Wallet size={17} />
                                            </div>

                                            <div>
                                                <p className="text-xs text-[#829087]">
                                                    Payment Method
                                                </p>

                                                <p className="mt-1 text-sm font-bold text-[#26332B]">
                                                    {formatMethod(payment.paymentMethod)}
                                                </p>
                                            </div>
                                        </div>

                                        <div className="flex items-start gap-3">
                                            <div className="rounded-lg bg-[#F0F6EF] p-2 text-[#238B45]">
                                                <CalendarDays size={17} />
                                            </div>

                                            <div>
                                                <p className="text-xs text-[#829087]">
                                                    Record Created
                                                </p>

                                                <p className="mt-1 text-sm font-bold text-[#26332B]">
                                                    {formatDate(payment.createdAt)}
                                                </p>
                                            </div>
                                        </div>

                                        {payment.paymentDate && (
                                            <div className="flex items-start gap-3">
                                                <div className="rounded-lg bg-[#E8F5E9] p-2 text-[#238B45]">
                                                    <CheckCircle2 size={17} />
                                                </div>

                                                <div>
                                                    <p className="text-xs text-[#829087]">
                                                        Marked Paid
                                                    </p>

                                                    <p className="mt-1 text-sm font-bold text-[#26332B]">
                                                        {formatDate(payment.paymentDate)}
                                                    </p>
                                                </div>
                                            </div>
                                        )}

                                        {payment.transactionReference && (
                                            <div className="flex items-start gap-3">
                                                <div className="rounded-lg bg-[#F0F6EF] p-2 text-[#238B45]">
                                                    <Receipt size={17} />
                                                </div>

                                                <div>
                                                    <p className="text-xs text-[#829087]">
                                                        Transaction Reference
                                                    </p>

                                                    <p className="mt-1 break-all text-sm font-bold text-[#26332B]">
                                                        {payment.transactionReference}
                                                    </p>
                                                </div>
                                            </div>
                                        )}
                                    </div>

                                    {payment.notes && (
                                        <div className="mt-5 rounded-xl bg-[#F5FAF4] p-4">
                                            <p className="text-xs font-bold text-[#718078]">
                                                Farmer's Note
                                            </p>

                                            <p className="mt-1 text-sm leading-6 text-[#526157]">
                                                {payment.notes}
                                            </p>
                                        </div>
                                    )}
                                </article>
                            ))}
                        </div>
                    )}
                </section>

                <footer className="mt-10 border-t border-[#E1EADF] py-6 text-center text-xs text-[#829087]">
                    Krushi Saheli · Growing Together. Empowering Agriculture.
                </footer>
            </main>
        </div>
    )
}
