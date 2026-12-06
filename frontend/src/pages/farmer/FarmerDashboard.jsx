
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
    Plus,
    BriefcaseBusiness,
    MapPin,
    CalendarDays,
    IndianRupee,
    Users,
    RefreshCw,
    Sprout,
    Clock3,
    CheckCircle2,
    AlertCircle,
    Wallet,
    ArrowRight,
    TrendingUp,
    CheckCircle,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import { useAuth } from '../../context/AuthContext'
import Logo from '../../components/common/Logo'

const categories = [
    'SOWING',
    'HARVESTING',
    'WEEDING',
    'IRRIGATION',
    'PEST_CONTROL',
    'FERTILIZING',
    'VEGETABLE_PICKING',
    'FRUIT_PICKING',
    'LAND_PREPARATION',
    'OTHER',
]

const initialForm = {
    title: '',
    description: '',
    category: '',
    wagePerDay: '',
    startDate: '',
    endDate: '',
    requiredWorkers: '1',
    village: '',
    district: '',
    state: '',
    pinCode: '',
}

function formatCategory(category) {
    return category
        ?.replaceAll('_', ' ')
        .toLowerCase()
        .replace(/\b\w/g, (letter) => letter.toUpperCase())
}

function formatDate(date) {
    if (!date) return 'Not specified'

    return new Date(`${date}T00:00:00`).toLocaleDateString(
        'en-IN',
        {
            day: 'numeric',
            month: 'short',
            year: 'numeric',
        },
    )
}

function formatCurrency(amount) {
    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    }).format(Number(amount) || 0)
}

function getList(data) {
    if (Array.isArray(data)) return data
    if (Array.isArray(data?.content)) return data.content
    return []
}

function SummaryCard({ title, value, description, icon: Icon, accent }) {
    return (
        <div className="rounded-2xl border border-[#E4EDE2] bg-white p-5">
            <div className="flex items-center justify-between">
                <div>
                    <p className="text-sm font-medium text-[#829087]">
                        {title}
                    </p>

                    <p className="mt-2 text-3xl font-extrabold text-[#123D2B]">
                        {value}
                    </p>

                    <p className="mt-1 text-xs text-[#929D91]">
                        {description}
                    </p>
                </div>

                <div className={`rounded-xl p-3 ${accent}`}>
                    <Icon size={24} />
                </div>
            </div>
        </div>
    )
}

export default function FarmerDashboard() {
    const { user, logout } = useAuth()

    const [jobs, setJobs] = useState([])
    const [loading, setLoading] = useState(true)
    const [submitting, setSubmitting] = useState(false)
    const [showForm, setShowForm] = useState(false)
    const [form, setForm] = useState(initialForm)
    const [message, setMessage] = useState(null)

    const [acceptedWorkers, setAcceptedWorkers] = useState(null)
    const [completedJobs, setCompletedJobs] = useState(null)
    const [totalPaid, setTotalPaid] = useState(null)
    const [statsLoading, setStatsLoading] = useState(true)

    const today = new Date().toLocaleDateString('en-CA')

    const fetchDashboardStats = async (jobList) => {
        setStatsLoading(true)

        try {
            const completionPromise = apiClient.get(
                '/employment-completion/farmer',
            )

            const paymentsPromise = apiClient.get('/payments/farmer')

            const applicantPromises = jobList.map((job) =>
                apiClient.get(`/applications/jobs/${job.id}/applicants`),
            )

            const [completionResult, paymentsResult, ...applicantResults] =
                await Promise.allSettled([
                    completionPromise,
                    paymentsPromise,
                    ...applicantPromises,
                ])

            // Accepted worker count
            if (jobList.length === 0) {
                setAcceptedWorkers(0)
            } else {
                let acceptedCount = 0
                let applicantRequestFailed = false

                applicantResults.forEach((result) => {
                    if (result.status !== 'fulfilled') {
                        applicantRequestFailed = true
                        return
                    }

                    const applicants = getList(result.value.data)

                    acceptedCount += applicants.filter(
                        (application) => application.status === 'ACCEPTED',
                    ).length
                })

                setAcceptedWorkers(
                    applicantRequestFailed ? null : acceptedCount,
                )
            }

            // Completed employment count
            if (completionResult.status === 'fulfilled') {
                const completions = getList(completionResult.value.data)

                setCompletedJobs(
                    completions.filter(
                        (completion) => completion.status === 'COMPLETED',
                    ).length,
                )
            } else {
                console.error(
                    'Unable to fetch completed employment records:',
                    completionResult.reason,
                )
                setCompletedJobs(null)
            }

            // Total successfully paid amount
            if (paymentsResult.status === 'fulfilled') {
                const payments = getList(paymentsResult.value.data)

                const paidAmount = payments
                    .filter((payment) => payment.status === 'PAID')
                    .reduce(
                        (total, payment) =>
                            total + (Number(payment.amount) || 0),
                        0,
                    )

                setTotalPaid(paidAmount)
            } else {
                console.error(
                    'Unable to fetch farmer payments:',
                    paymentsResult.reason,
                )
                setTotalPaid(null)
            }
        } catch (error) {
            console.error('Unable to load farmer dashboard statistics:', error)
            setAcceptedWorkers(null)
            setCompletedJobs(null)
            setTotalPaid(null)
        } finally {
            setStatsLoading(false)
        }
    }

    const fetchJobs = async () => {
        setLoading(true)

        try {
            const response = await apiClient.get('/jobs/my-jobs')
            const jobList = getList(response.data)

            setJobs(jobList)

            await fetchDashboardStats(jobList)
        } catch (error) {
            console.error('Unable to load farmer jobs:', error)

            setMessage({
                type: 'error',
                text:
                    error.response?.data?.message ||
                    'Unable to load your jobs. Please try again.',
            })

            setAcceptedWorkers(null)
            setCompletedJobs(null)
            setTotalPaid(null)
            setStatsLoading(false)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        fetchJobs()
    }, [])

    const handleChange = (event) => {
        const { name, value } = event.target

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }))
    }

    const handleSubmit = async (event) => {
        event.preventDefault()
        setMessage(null)

        if (form.endDate < form.startDate) {
            setMessage({
                type: 'error',
                text: 'End date cannot be before start date.',
            })
            return
        }

        if (Number(form.wagePerDay) < 1) {
            setMessage({
                type: 'error',
                text: 'Daily wage must be at least ₹1.',
            })
            return
        }

        if (!/^\d{6}$/.test(form.pinCode)) {
            setMessage({
                type: 'error',
                text: 'Enter a valid 6-digit PIN code.',
            })
            return
        }

        const payload = {
            ...form,
            wagePerDay: Number(form.wagePerDay),
            requiredWorkers: Number(form.requiredWorkers),
        }

        setSubmitting(true)

        try {
            await apiClient.post('/jobs', payload)

            setForm(initialForm)
            setShowForm(false)

            setMessage({
                type: 'success',
                text: 'Your agricultural job has been published successfully.',
            })

            await fetchJobs()
        } catch (error) {
            setMessage({
                type: 'error',
                text:
                    error.response?.data?.message ||
                    'Unable to publish the job. Please check your details and try again.',
            })
        } finally {
            setSubmitting(false)
        }
    }

    const handleLogout = async () => {
        await logout()
    }

    const activeJobs = jobs.filter(
        (job) => job.status === 'OPEN',
    )

    return (
        <div className="min-h-screen bg-[#F5FAF4] text-[#26332B]">

            {/* Header */}
            <header className="sticky top-0 z-40 border-b border-[#E5EDE3] bg-white">
                <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 lg:px-8">
                    <Logo />

                    <div className="flex items-center gap-4">
                        <div className="hidden text-right sm:block">
                            <p className="text-xs text-[#829087]">
                                Farmer account
                            </p>
                            <p className="font-bold text-[#123D2B]">
                                {user?.fullName || 'Farmer'}
                            </p>
                        </div>

                        <button
                            onClick={handleLogout}
                            className="rounded-xl border border-[#DCE8DC] px-4 py-2 text-sm font-bold text-[#123D2B] transition hover:bg-[#F0F6EF]"
                        >
                            Logout
                        </button>
                    </div>
                </div>
            </header>

            <main className="mx-auto max-w-7xl px-5 py-8 lg:px-8">

                {/* Welcome section */}
                <section className="mb-8 flex flex-col justify-between gap-5 rounded-3xl bg-[#123D2B] p-7 text-white sm:flex-row sm:items-center lg:p-9">
                    <div>
                        <div className="mb-3 flex items-center gap-2 text-sm font-semibold text-[#B8E2C0]">
                            <Sprout size={17} />
                            Farmer Workspace
                        </div>

                        <h1 className="font-display text-3xl font-extrabold sm:text-4xl">
                            Welcome back, {user?.fullName?.split(' ')[0] || 'Farmer'}!
                        </h1>

                        <p className="mt-3 max-w-xl text-sm leading-6 text-[#D5E7D8]">
                            Connect with agricultural workers and manage
                            your farming opportunities from one place.
                        </p>
                    </div>

                    <button
                        onClick={() => {
                            setMessage(null)
                            setShowForm(!showForm)
                        }}
                        className="inline-flex shrink-0 items-center justify-center gap-2 rounded-xl bg-[#4CAF50] px-6 py-3.5 font-bold text-white transition hover:bg-[#3D9844]"
                    >
                        <Plus size={19} />
                        Post a Job
                    </button>
                </section>

                {/* Notifications */}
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

                {/* Summary cards */}
                <section className="mb-8">
                    <div className="mb-5">
                        <h2 className="text-xl font-extrabold text-[#123D2B]">
                            Your overview
                        </h2>
                        <p className="mt-1 text-sm text-[#829087]">
                            Track your jobs, workers and payments
                        </p>
                    </div>

                    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
                        <SummaryCard
                            title="Total Jobs Posted"
                            value={loading ? '...' : jobs.length}
                            description="Your published job listings"
                            icon={BriefcaseBusiness}
                            accent="bg-[#E8F5E9] text-[#238B45]"
                        />

                        <SummaryCard
                            title="Open Jobs"
                            value={loading ? '...' : activeJobs.length}
                            description="Jobs currently accepting applications"
                            icon={Users}
                            accent="bg-[#F0F5E8] text-[#718F36]"
                        />

                        <SummaryCard
                            title="Accepted Workers"
                            value={
                                statsLoading
                                    ? '...'
                                    : acceptedWorkers === null
                                        ? 'Unavailable'
                                        : acceptedWorkers
                            }
                            description="Workers accepted across your jobs"
                            icon={CheckCircle}
                            accent="bg-[#EDF2FF] text-[#5574B8]"
                        />

                        <SummaryCard
                            title="Completed Jobs"
                            value={
                                statsLoading
                                    ? '...'
                                    : completedJobs === null
                                        ? 'Unavailable'
                                        : completedJobs
                            }
                            description="Employment records completed"
                            icon={TrendingUp}
                            accent="bg-[#F3EDFF] text-[#8965BC]"
                        />

                        <SummaryCard
                            title="Total Paid"
                            value={
                                statsLoading
                                    ? '...'
                                    : totalPaid === null
                                        ? 'Unavailable'
                                        : formatCurrency(totalPaid)
                            }
                            description="Payments successfully marked as paid"
                            icon={Wallet}
                            accent="bg-[#FFF4E5] text-[#C58A38]"
                        />
                    </div>
                </section>

                {/* Payments shortcut */}
                <section className="mb-8">
                    <Link
                        to="/farmer/payments"
                        className="group flex flex-col justify-between gap-5 rounded-2xl border border-[#D8E9D8] bg-white p-6 shadow-sm transition hover:border-[#8FC99A] hover:shadow-md sm:flex-row sm:items-center sm:p-7"
                    >
                        <div className="flex items-center gap-4">
                            <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                <Wallet size={27} />
                            </div>

                            <div>
                                <h2 className="text-lg font-extrabold text-[#123D2B]">
                                    Payments & Earnings
                                </h2>
                                <p className="mt-1 text-sm leading-6 text-[#718078]">
                                    Create worker payment records, review completed work,
                                    and track paid and pending amounts.
                                </p>
                            </div>
                        </div>

                        <span className="inline-flex shrink-0 items-center justify-center gap-2 self-start rounded-xl bg-[#238B45] px-5 py-3 text-sm font-bold text-white transition group-hover:bg-[#123D2B] sm:self-center">
                            View Payments
                            <ArrowRight size={17} />
                        </span>
                    </Link>
                </section>

                {/* Job creation form */}
                {showForm && (
                    <section className="mb-8 rounded-2xl border border-[#E1EADF] bg-white p-6 shadow-sm sm:p-8">
                        <div className="mb-7 flex items-center justify-between gap-3">
                            <div>
                                <h2 className="text-xl font-extrabold text-[#123D2B]">
                                    Publish an Agricultural Job
                                </h2>
                                <p className="mt-1 text-sm text-[#829087]">
                                    Provide accurate details about the work.
                                </p>
                            </div>

                            <button
                                onClick={() => setShowForm(false)}
                                className="rounded-lg px-3 py-2 text-sm font-semibold text-[#647267] hover:bg-[#F2F6F0]"
                            >
                                Close
                            </button>
                        </div>

                        <form onSubmit={handleSubmit} className="space-y-6">

                            <div className="grid gap-5 sm:grid-cols-2">
                                <div className="sm:col-span-2">
                                    <label className="mb-2 block text-sm font-bold">
                                        Job Title *
                                    </label>
                                    <input
                                        name="title"
                                        value={form.title}
                                        onChange={handleChange}
                                        maxLength={150}
                                        required
                                        placeholder="e.g. Seasonal harvesting work"
                                        className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45] focus:ring-2 focus:ring-[#238B45]/10"
                                    />
                                </div>

                                <div className="sm:col-span-2">
                                    <label className="mb-2 block text-sm font-bold">
                                        Job Description *
                                    </label>
                                    <textarea
                                        name="description"
                                        value={form.description}
                                        onChange={handleChange}
                                        maxLength={2000}
                                        required
                                        rows={4}
                                        placeholder="Describe the agricultural work and responsibilities..."
                                        className="w-full resize-y rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45] focus:ring-2 focus:ring-[#238B45]/10"
                                    />
                                </div>

                                <div>
                                    <label className="mb-2 block text-sm font-bold">
                                        Job Category *
                                    </label>
                                    <select
                                        name="category"
                                        value={form.category}
                                        onChange={handleChange}
                                        required
                                        className="w-full rounded-xl border border-[#DCE6DA] bg-white px-4 py-3 outline-none focus:border-[#238B45]"
                                    >
                                        <option value="">Select category</option>
                                        {categories.map((category) => (
                                            <option key={category} value={category}>
                                                {formatCategory(category)}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                <div>
                                    <label className="mb-2 block text-sm font-bold">
                                        Daily Wage (₹) *
                                    </label>
                                    <input
                                        type="number"
                                        name="wagePerDay"
                                        value={form.wagePerDay}
                                        onChange={handleChange}
                                        min="1"
                                        step="0.01"
                                        required
                                        placeholder="Enter daily wage"
                                        className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                    />
                                </div>

                                <div>
                                    <label className="mb-2 block text-sm font-bold">
                                        Start Date *
                                    </label>
                                    <input
                                        type="date"
                                        name="startDate"
                                        value={form.startDate}
                                        onChange={handleChange}
                                        min={today}
                                        required
                                        className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                    />
                                </div>

                                <div>
                                    <label className="mb-2 block text-sm font-bold">
                                        End Date *
                                    </label>
                                    <input
                                        type="date"
                                        name="endDate"
                                        value={form.endDate}
                                        onChange={handleChange}
                                        min={form.startDate || today}
                                        required
                                        className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                    />
                                </div>

                                <div>
                                    <label className="mb-2 block text-sm font-bold">
                                        Number of Workers *
                                    </label>
                                    <input
                                        type="number"
                                        name="requiredWorkers"
                                        value={form.requiredWorkers}
                                        onChange={handleChange}
                                        min="1"
                                        max="1000"
                                        required
                                        className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                    />
                                </div>
                            </div>

                            <div className="border-t border-[#E8EEE6] pt-6">
                                <h3 className="mb-5 font-extrabold text-[#123D2B]">
                                    Work Location
                                </h3>

                                <div className="grid gap-5 sm:grid-cols-2">
                                    <div>
                                        <label className="mb-2 block text-sm font-bold">
                                            Village *
                                        </label>
                                        <input
                                            name="village"
                                            value={form.village}
                                            onChange={handleChange}
                                            maxLength={100}
                                            required
                                            placeholder="Village"
                                            className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                        />
                                    </div>

                                    <div>
                                        <label className="mb-2 block text-sm font-bold">
                                            District *
                                        </label>
                                        <input
                                            name="district"
                                            value={form.district}
                                            onChange={handleChange}
                                            maxLength={100}
                                            required
                                            placeholder="District"
                                            className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                        />
                                    </div>

                                    <div>
                                        <label className="mb-2 block text-sm font-bold">
                                            State *
                                        </label>
                                        <input
                                            name="state"
                                            value={form.state}
                                            onChange={handleChange}
                                            maxLength={100}
                                            required
                                            placeholder="State"
                                            className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                        />
                                    </div>

                                    <div>
                                        <label className="mb-2 block text-sm font-bold">
                                            PIN Code *
                                        </label>
                                        <input
                                            name="pinCode"
                                            value={form.pinCode}
                                            onChange={handleChange}
                                            maxLength={6}
                                            inputMode="numeric"
                                            pattern="[0-9]{6}"
                                            required
                                            placeholder="6-digit PIN code"
                                            className="w-full rounded-xl border border-[#DCE6DA] px-4 py-3 outline-none focus:border-[#238B45]"
                                        />
                                    </div>
                                </div>
                            </div>

                            <div className="flex flex-col gap-3 border-t border-[#E8EEE6] pt-6 sm:flex-row sm:justify-end">
                                <button
                                    type="button"
                                    onClick={() => setShowForm(false)}
                                    className="rounded-xl border border-[#DCE6DA] px-6 py-3 font-bold text-[#526157] hover:bg-[#F5F8F3]"
                                >
                                    Cancel
                                </button>

                                <button
                                    type="submit"
                                    disabled={submitting}
                                    className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#238B45] px-7 py-3 font-bold text-white transition hover:bg-[#176C34] disabled:cursor-not-allowed disabled:opacity-60"
                                >
                                    {submitting
                                        ? 'Publishing...'
                                        : <><Plus size={18} /> Publish Job</>
                                    }
                                </button>
                            </div>
                        </form>
                    </section>
                )}

                {/* My jobs */}
                <section>
                    <div className="mb-5 flex items-center justify-between">
                        <div>
                            <h2 className="text-2xl font-extrabold text-[#123D2B]">
                                My Posted Jobs
                            </h2>
                            <p className="mt-1 text-sm text-[#829087]">
                                Manage your agricultural job listings.
                            </p>
                        </div>

                        <button
                            onClick={fetchJobs}
                            disabled={loading}
                            title="Refresh jobs and dashboard statistics"
                            className="rounded-xl border border-[#DCE6DA] bg-white p-3 text-[#238B45] hover:bg-[#F0F6EF] disabled:opacity-50"
                        >
                            <RefreshCw
                                size={18}
                                className={loading ? 'animate-spin' : ''}
                            />
                        </button>
                    </div>

                    {loading ? (
                        <div className="rounded-2xl border border-[#E4EDE2] bg-white p-12 text-center">
                            <RefreshCw className="mx-auto animate-spin text-[#238B45]" size={28} />
                            <p className="mt-3 text-sm text-[#829087]">
                                Loading your jobs...
                            </p>
                        </div>
                    ) : jobs.length === 0 ? (
                        <div className="rounded-2xl border border-dashed border-[#C9D9C7] bg-white px-6 py-14 text-center">
                            <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                <BriefcaseBusiness size={27} />
                            </div>

                            <h3 className="mt-5 text-lg font-extrabold text-[#123D2B]">
                                No jobs posted yet
                            </h3>

                            <p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[#829087]">
                                Publish your first agricultural job to connect
                                with workers looking for opportunities.
                            </p>

                            <button
                                onClick={() => setShowForm(true)}
                                className="mt-6 rounded-xl bg-[#238B45] px-6 py-3 font-bold text-white hover:bg-[#176C34]"
                            >
                                Post Your First Job
                            </button>
                        </div>
                    ) : (
                        <div className="grid gap-5 lg:grid-cols-2">
                            {jobs.map((job) => (
                                <article
                                    key={job.id}
                                    className="rounded-2xl border border-[#E4EDE2] bg-white p-6 transition hover:border-[#B9D8BA] hover:shadow-md"
                                >
                                    <div className="flex items-start justify-between gap-3">
                                        <div>
                                            <span className="inline-block rounded-lg bg-[#E8F5E9] px-3 py-1 text-xs font-bold text-[#238B45]">
                                                {formatCategory(job.category)}
                                            </span>

                                            <h3 className="mt-3 text-lg font-extrabold text-[#123D2B]">
                                                {job.title}
                                            </h3>
                                        </div>

                                        <span className={`shrink-0 rounded-full px-3 py-1 text-xs font-bold ${
                                            job.status === 'OPEN'
                                                ? 'bg-[#E8F5E9] text-[#238B45]'
                                                : 'bg-[#F1F1EC] text-[#69736A]'
                                        }`}>
                                            {job.status}
                                        </span>
                                    </div>

                                    <p className="mt-3 line-clamp-2 text-sm leading-6 text-[#718078]">
                                        {job.description}
                                    </p>

                                    <div className="mt-5 grid grid-cols-2 gap-4 border-t border-[#EDF1EA] pt-5">
                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                            <IndianRupee size={17} className="text-[#238B45]" />
                                            <span>₹{job.wagePerDay}/day</span>
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                            <Users size={17} className="text-[#238B45]" />
                                            <span>
                                                {job.requiredWorkers - job.vacanciesFilled} vacancies
                                            </span>
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                            <MapPin size={17} className="text-[#238B45]" />
                                            <span>{job.village}, {job.district}</span>
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-[#526157]">
                                            <CalendarDays size={17} className="text-[#238B45]" />
                                            <span>{formatDate(job.startDate)}</span>
                                        </div>
                                    </div>

                                    <div className="mt-4 flex items-center gap-2 text-xs text-[#829087]">
                                        <Clock3 size={14} />
                                        Ends {formatDate(job.endDate)}
                                    </div>

                                    {/* Job Management Actions */}
                                    <div className="mt-5 grid gap-3 border-t border-[#EDF1EA] pt-4 sm:grid-cols-2">
                                        <Link
                                            to={`/farmer/jobs/${job.id}/applicants`}
                                            className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#238B45] px-4 py-3 text-sm font-bold text-white transition hover:bg-[#123D2B]"
                                        >
                                            <Users size={17} />
                                            Manage Applicants
                                        </Link>

                                        <Link
                                            to={`/farmer/jobs/${job.id}/attendance`}
                                            className="inline-flex items-center justify-center gap-2 rounded-xl border border-[#238B45] bg-white px-4 py-3 text-sm font-bold text-[#238B45] transition hover:bg-[#E8F5E9]"
                                        >
                                            <CalendarDays size={17} />
                                            Manage Attendance
                                        </Link>
                                    </div>
                                </article>
                            ))}
                        </div>
                    )}
                </section>

                <footer className="mt-12 border-t border-[#E1EADF] py-6 text-center text-xs text-[#829087]">
                    Krushi Saheli · Growing Together. Empowering Agriculture.
                </footer>
            </main>
        </div>
    )
}
