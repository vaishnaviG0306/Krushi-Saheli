
import { useCallback, useEffect, useState } from 'react'
import {
    Search,
    MapPin,
    CalendarDays,
    IndianRupee,
    Users,
    BriefcaseBusiness,
    SlidersHorizontal,
    ChevronLeft,
    ChevronRight,
    RefreshCw,
    AlertCircle,
    CheckCircle2,
    Send,
    X,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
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

const initialFilters = {
    category: '',
    village: '',
    district: '',
    state: '',
    pinCode: '',
    minWage: '',
    maxWage: '',
}

function formatDate(date) {
    if (!date) return 'Not specified'

    return new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    })
}

function formatCategory(category) {
    if (!category) return 'Other'

    return category
        .toLowerCase()
        .replaceAll('_', ' ')
        .replace(/\b\w/g, (letter) => letter.toUpperCase())
}

function getErrorMessage(error, fallback) {
    const data = error.response?.data

    if (typeof data === 'string') return data

    return data?.message || data?.error || fallback
}

export default function FindJobs() {
    const [jobs, setJobs] = useState([])
    const [applications, setApplications] = useState([])
    const [draftFilters, setDraftFilters] = useState(initialFilters)
    const [filters, setFilters] = useState(initialFilters)

    const [page, setPage] = useState(0)
    const [totalPages, setTotalPages] = useState(0)
    const [totalElements, setTotalElements] = useState(0)

    const [loading, setLoading] = useState(true)
    const [applicationsLoading, setApplicationsLoading] = useState(true)
    const [error, setError] = useState('')
    const [applicationLoadError, setApplicationLoadError] = useState('')

    const [selectedJob, setSelectedJob] = useState(null)
    const [coverMessage, setCoverMessage] = useState('')
    const [applying, setApplying] = useState(false)
    const [applicationError, setApplicationError] = useState('')
    const [applicationSuccess, setApplicationSuccess] = useState('')

    const fetchJobs = useCallback(async () => {
        setLoading(true)
        setError('')

        const params = {
            page,
            size: 10,
            sortBy: 'createdAt',
            sortDirection: 'desc',
        }

        Object.entries(filters).forEach(([key, value]) => {
            if (value !== '' && value !== null) {
                params[key] = value
            }
        })

        try {
            const response = await apiClient.get('/jobs/search', { params })
            const data = response.data

            setJobs(data.content || [])
            setTotalPages(data.totalPages || 0)
            setTotalElements(data.totalElements || 0)
        } catch (err) {
            setJobs([])
            setTotalPages(0)
            setTotalElements(0)
            setError(
                getErrorMessage(err, 'Unable to load jobs. Please try again.'),
            )
        } finally {
            setLoading(false)
        }
    }, [filters, page])

    const fetchApplications = useCallback(async () => {
        setApplicationsLoading(true)
        setApplicationLoadError('')

        try {
            const response = await apiClient.get(
                '/applications/my-applications',
            )

            setApplications(response.data || [])
        } catch (err) {
            setApplications([])
            setApplicationLoadError(
                getErrorMessage(
                    err,
                    'Unable to check your previous applications.',
                ),
            )
        } finally {
            setApplicationsLoading(false)
        }
    }, [])

    useEffect(() => {
        fetchJobs()
    }, [fetchJobs])

    useEffect(() => {
        fetchApplications()
    }, [fetchApplications])

    const getApplicationForJob = (jobId) => {
        return applications.find(
            (application) => application.jobId === jobId,
        )
    }

    const handleFilterChange = (event) => {
        const { name, value } = event.target

        setDraftFilters((previous) => ({
            ...previous,
            [name]: value,
        }))
    }

    const handleSearch = (event) => {
        event.preventDefault()

        if (
            draftFilters.minWage &&
            draftFilters.maxWage &&
            Number(draftFilters.minWage) > Number(draftFilters.maxWage)
        ) {
            setError('Minimum wage cannot be greater than maximum wage.')
            return
        }

        setError('')
        setFilters({ ...draftFilters })
        setPage(0)
    }

    const handleClearFilters = () => {
        setDraftFilters(initialFilters)
        setFilters(initialFilters)
        setPage(0)
    }

    const handlePreviousPage = () => {
        setPage((current) => Math.max(0, current - 1))
    }

    const handleNextPage = () => {
        setPage((current) => Math.min(totalPages - 1, current + 1))
    }

    const openApplicationForm = (job) => {
        setSelectedJob(job)
        setCoverMessage('')
        setApplicationError('')
        setApplicationSuccess('')
    }

    const closeApplicationForm = () => {
        if (applying) return

        setSelectedJob(null)
        setCoverMessage('')
        setApplicationError('')
    }

    const handleApply = async (event) => {
        event.preventDefault()

        if (!selectedJob) return

        if (coverMessage.trim().length > 1000) {
            setApplicationError(
                'Cover message cannot exceed 1000 characters.',
            )
            return
        }

        setApplying(true)
        setApplicationError('')
        setApplicationSuccess('')

        try {
            const response = await apiClient.post(
                `/applications/jobs/${selectedJob.id}`,
                {
                    coverMessage: coverMessage.trim() || null,
                },
            )

            const newApplication = response.data

            setApplications((previous) => [
                newApplication,
                ...previous.filter(
                    (application) =>
                        application.jobId !== newApplication.jobId,
                ),
            ])

            setApplicationSuccess(
                `Your application for "${selectedJob.title}" was submitted successfully.`,
            )

            setSelectedJob(null)
            setCoverMessage('')
        } catch (err) {
            setApplicationError(
                getErrorMessage(
                    err,
                    'Unable to submit your application. Please try again.',
                ),
            )
        } finally {
            setApplying(false)
        }
    }

    return (
        <div className="min-h-screen bg-[#F5FAF4]">
            <header className="border-b border-[#E3EBE2] bg-white">
                <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 sm:px-8">
                    <Logo />

                    <a
                        href="/worker/dashboard"
                        className="rounded-xl border border-[#DCE8DC] px-4 py-2 text-sm font-semibold text-[#234332] transition hover:bg-[#F1F7F0]"
                    >
                        My Dashboard
                    </a>
                </div>
            </header>

            <main className="mx-auto max-w-7xl px-5 py-8 sm:px-8 lg:py-12">
                <section className="mb-8">
                    <div className="mb-3 flex items-center gap-2 text-sm font-bold uppercase tracking-wider text-[#238B45]">
                        <BriefcaseBusiness size={16} />
                        Worker Marketplace
                    </div>

                    <h1 className="font-display text-3xl font-extrabold text-[#123D2B] sm:text-4xl">
                        Find Agricultural Jobs
                    </h1>

                    <p className="mt-3 max-w-2xl text-sm leading-6 text-[#647267] sm:text-base">
                        Explore available farming opportunities, compare daily
                        wages and find work near your location.
                    </p>
                </section>

                <section className="mb-8 rounded-2xl border border-[#E1EAE0] bg-white p-5 shadow-sm sm:p-6">
                    <div className="mb-5 flex items-center gap-2">
                        <SlidersHorizontal size={19} className="text-[#238B45]" />
                        <h2 className="text-lg font-bold text-[#183D2B]">
                            Search and Filters
                        </h2>
                    </div>

                    <form onSubmit={handleSearch}>
                        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                            <div>
                                <label className="mb-2 block text-sm font-semibold text-[#34483A]">
                                    Job Category
                                </label>
                                <select
                                    name="category"
                                    value={draftFilters.category}
                                    onChange={handleFilterChange}
                                    className="w-full rounded-xl border border-[#DCE6DA] bg-white px-3 py-3 text-sm outline-none focus:border-[#238B45]"
                                >
                                    <option value="">All categories</option>
                                    {categories.map((category) => (
                                        <option key={category} value={category}>
                                            {formatCategory(category)}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div>
                                <label className="mb-2 block text-sm font-semibold text-[#34483A]">
                                    Village
                                </label>
                                <input
                                    name="village"
                                    value={draftFilters.village}
                                    onChange={handleFilterChange}
                                    placeholder="Enter village"
                                    className="w-full rounded-xl border border-[#DCE6DA] px-3 py-3 text-sm outline-none focus:border-[#238B45]"
                                />
                            </div>

                            <div>
                                <label className="mb-2 block text-sm font-semibold text-[#34483A]">
                                    District
                                </label>
                                <input
                                    name="district"
                                    value={draftFilters.district}
                                    onChange={handleFilterChange}
                                    placeholder="Enter district"
                                    className="w-full rounded-xl border border-[#DCE6DA] px-3 py-3 text-sm outline-none focus:border-[#238B45]"
                                />
                            </div>

                            <div>
                                <label className="mb-2 block text-sm font-semibold text-[#34483A]">
                                    State
                                </label>
                                <input
                                    name="state"
                                    value={draftFilters.state}
                                    onChange={handleFilterChange}
                                    placeholder="Enter state"
                                    className="w-full rounded-xl border border-[#DCE6DA] px-3 py-3 text-sm outline-none focus:border-[#238B45]"
                                />
                            </div>

                            <div>
                                <label className="mb-2 block text-sm font-semibold text-[#34483A]">
                                    PIN Code
                                </label>
                                <input
                                    name="pinCode"
                                    value={draftFilters.pinCode}
                                    onChange={handleFilterChange}
                                    placeholder="6-digit PIN code"
                                    maxLength={6}
                                    className="w-full rounded-xl border border-[#DCE6DA] px-3 py-3 text-sm outline-none focus:border-[#238B45]"
                                />
                            </div>

                            <div className="grid grid-cols-2 gap-3">
                                <div>
                                    <label className="mb-2 block text-sm font-semibold text-[#34483A]">
                                        Min. Wage
                                    </label>
                                    <input
                                        type="number"
                                        name="minWage"
                                        min="0"
                                        value={draftFilters.minWage}
                                        onChange={handleFilterChange}
                                        placeholder="₹ Minimum"
                                        className="w-full rounded-xl border border-[#DCE6DA] px-3 py-3 text-sm outline-none focus:border-[#238B45]"
                                    />
                                </div>

                                <div>
                                    <label className="mb-2 block text-sm font-semibold text-[#34483A]">
                                        Max. Wage
                                    </label>
                                    <input
                                        type="number"
                                        name="maxWage"
                                        min="0"
                                        value={draftFilters.maxWage}
                                        onChange={handleFilterChange}
                                        placeholder="₹ Maximum"
                                        className="w-full rounded-xl border border-[#DCE6DA] px-3 py-3 text-sm outline-none focus:border-[#238B45]"
                                    />
                                </div>
                            </div>
                        </div>

                        <div className="mt-5 flex flex-wrap gap-3">
                            <button
                                type="submit"
                                className="inline-flex items-center gap-2 rounded-xl bg-[#238B45] px-6 py-3 text-sm font-bold text-white transition hover:bg-[#123D2B]"
                            >
                                <Search size={17} />
                                Search Jobs
                            </button>

                            <button
                                type="button"
                                onClick={handleClearFilters}
                                className="rounded-xl border border-[#DCE6DA] px-5 py-3 text-sm font-semibold text-[#405448] transition hover:bg-[#F5FAF4]"
                            >
                                Clear Filters
                            </button>

                            <button
                                type="button"
                                onClick={() => {
                                    fetchJobs()
                                    fetchApplications()
                                }}
                                className="inline-flex items-center gap-2 rounded-xl px-4 py-3 text-sm font-semibold text-[#238B45] transition hover:bg-[#F1F7F0]"
                            >
                                <RefreshCw size={16} />
                                Refresh
                            </button>
                        </div>
                    </form>
                </section>

                {applicationSuccess && (
                    <div className="mb-5 flex items-start gap-3 rounded-xl border border-green-200 bg-green-50 p-4 text-sm text-green-800">
                        <CheckCircle2 size={20} className="shrink-0" />
                        <p>{applicationSuccess}</p>
                    </div>
                )}

                {applicationLoadError && (
                    <div className="mb-5 flex items-start gap-3 rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
                        <AlertCircle size={19} className="shrink-0" />
                        <p>{applicationLoadError} Your jobs are still available to browse.</p>
                    </div>
                )}

                <section>
                    <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
                        <div>
                            <h2 className="text-xl font-extrabold text-[#183D2B]">
                                Available Opportunities
                            </h2>
                            <p className="mt-1 text-sm text-[#718075]">
                                {totalElements} job{totalElements === 1 ? '' : 's'} found
                            </p>
                        </div>
                    </div>

                    {error && (
                        <div className="mb-5 flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                            <AlertCircle size={19} className="mt-0.5 shrink-0" />
                            <p>{error}</p>
                        </div>
                    )}

                    {loading ? (
                        <div className="rounded-2xl border border-[#E1EAE0] bg-white py-16 text-center">
                            <div className="mx-auto h-9 w-9 animate-spin rounded-full border-4 border-[#DCEBDD] border-t-[#238B45]" />
                            <p className="mt-4 text-sm font-semibold text-[#647267]">
                                Finding available jobs...
                            </p>
                        </div>
                    ) : jobs.length === 0 ? (
                        <div className="rounded-2xl border border-dashed border-[#C9D9C8] bg-white px-5 py-16 text-center">
                            <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                <BriefcaseBusiness size={26} />
                            </div>

                            <h3 className="mt-5 text-lg font-bold text-[#183D2B]">
                                No jobs found
                            </h3>

                            <p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[#718075]">
                                There are currently no matching open jobs with
                                available vacancies. Try changing your filters
                                or check again later.
                            </p>
                        </div>
                    ) : (
                        <div className="grid gap-5 lg:grid-cols-2">
                            {jobs.map((job) => {
                                const vacancies = Math.max(
                                    0,
                                    (job.requiredWorkers || 0) -
                                    (job.vacanciesFilled || 0),
                                )

                                const application = getApplicationForJob(job.id)
                                const isApplied = Boolean(application)

                                return (
                                    <article
                                        key={job.id}
                                        className="rounded-2xl border border-[#E1EAE0] bg-white p-5 shadow-sm transition hover:-translate-y-0.5 hover:shadow-md sm:p-6"
                                    >
                                        <div className="flex flex-wrap items-start justify-between gap-3">
                                            <span className="rounded-lg bg-[#E8F5E9] px-3 py-1.5 text-xs font-bold text-[#238B45]">
                                                {formatCategory(job.category)}
                                            </span>

                                            <span className="rounded-full bg-[#E8F5E9] px-3 py-1 text-xs font-bold text-[#237A3D]">
                                                {job.status}
                                            </span>
                                        </div>

                                        <h3 className="mt-4 text-xl font-extrabold text-[#183D2B]">
                                            {job.title}
                                        </h3>

                                        <p className="mt-2 line-clamp-3 text-sm leading-6 text-[#647267]">
                                            {job.description}
                                        </p>

                                        <div className="mt-5 grid grid-cols-2 gap-3">
                                            <div className="rounded-xl bg-[#F5FAF4] p-3">
                                                <div className="flex items-center gap-1.5 text-xs font-medium text-[#718075]">
                                                    <IndianRupee size={14} />
                                                    Daily Wage
                                                </div>
                                                <p className="mt-1 text-lg font-extrabold text-[#123D2B]">
                                                    ₹{Number(job.wagePerDay).toLocaleString('en-IN')}
                                                    <span className="ml-1 text-xs font-medium text-[#718075]">
                                                        /day
                                                    </span>
                                                </p>
                                            </div>

                                            <div className="rounded-xl bg-[#F5FAF4] p-3">
                                                <div className="flex items-center gap-1.5 text-xs font-medium text-[#718075]">
                                                    <Users size={14} />
                                                    Vacancies
                                                </div>
                                                <p className="mt-1 text-lg font-extrabold text-[#123D2B]">
                                                    {vacancies} available
                                                </p>
                                            </div>
                                        </div>

                                        <div className="mt-5 space-y-3 border-t border-[#EDF1EB] pt-4">
                                            <div className="flex items-start gap-2 text-sm text-[#526157]">
                                                <MapPin size={17} className="mt-0.5 shrink-0 text-[#238B45]" />
                                                <span>
                                                    {[job.village, job.district, job.state]
                                                        .filter(Boolean)
                                                        .join(', ')}
                                                    {job.pinCode ? ` - ${job.pinCode}` : ''}
                                                </span>
                                            </div>

                                            <div className="flex items-start gap-2 text-sm text-[#526157]">
                                                <CalendarDays size={17} className="mt-0.5 shrink-0 text-[#238B45]" />
                                                <span>
                                                    {formatDate(job.startDate)} – {formatDate(job.endDate)}
                                                </span>
                                            </div>
                                        </div>

                                        <div className="mt-5 border-t border-[#EDF1EB] pt-4">
                                            {applicationsLoading ? (
                                                <p className="text-xs text-[#718075]">
                                                    Checking application status...
                                                </p>
                                            ) : isApplied ? (
                                                <div className="flex items-center justify-between gap-3 rounded-xl bg-[#E8F5E9] px-4 py-3">
                                                    <span className="flex items-center gap-2 text-sm font-bold text-[#237A3D]">
                                                        <CheckCircle2 size={18} />
                                                        Application submitted
                                                    </span>
                                                    <span className="rounded-full bg-white px-3 py-1 text-xs font-bold text-[#237A3D]">
                                                        {application.status}
                                                    </span>
                                                </div>
                                            ) : (
                                                <button
                                                    type="button"
                                                    onClick={() => openApplicationForm(job)}
                                                    disabled={vacancies === 0 || job.status !== 'OPEN'}
                                                    className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[#238B45] px-5 py-3 text-sm font-bold text-white transition hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:bg-gray-300"
                                                >
                                                    <Send size={16} />
                                                    Apply Now
                                                </button>
                                            )}
                                        </div>
                                    </article>
                                )
                            })}
                        </div>
                    )}

                    {!loading && totalPages > 1 && (
                        <div className="mt-7 flex items-center justify-between rounded-xl border border-[#E1EAE0] bg-white px-4 py-3">
                            <button
                                type="button"
                                onClick={handlePreviousPage}
                                disabled={page === 0}
                                className="inline-flex items-center gap-1 rounded-lg px-3 py-2 text-sm font-semibold text-[#238B45] hover:bg-[#F1F7F0] disabled:cursor-not-allowed disabled:opacity-40"
                            >
                                <ChevronLeft size={17} />
                                Previous
                            </button>

                            <span className="text-sm font-semibold text-[#526157]">
                                Page {page + 1} of {totalPages}
                            </span>

                            <button
                                type="button"
                                onClick={handleNextPage}
                                disabled={page >= totalPages - 1}
                                className="inline-flex items-center gap-1 rounded-lg px-3 py-2 text-sm font-semibold text-[#238B45] hover:bg-[#F1F7F0] disabled:cursor-not-allowed disabled:opacity-40"
                            >
                                Next
                                <ChevronRight size={17} />
                            </button>
                        </div>
                    )}
                </section>

                <footer className="mt-12 border-t border-[#E1EAE0] pt-6 text-center text-xs text-[#829084]">
                    Krushi Saheli · Growing Together. Empowering Agriculture.
                </footer>
            </main>

            {selectedJob && (
                <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-black/50 p-4">
                    <div
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="application-title"
                        className="my-auto w-full max-w-lg rounded-2xl bg-white p-6 shadow-2xl sm:p-7"
                    >
                        <div className="flex items-start justify-between gap-4">
                            <div>
                                <p className="text-xs font-bold uppercase tracking-wider text-[#238B45]">
                                    Job Application
                                </p>
                                <h2
                                    id="application-title"
                                    className="mt-2 text-xl font-extrabold text-[#123D2B]"
                                >
                                    Apply for {selectedJob.title}
                                </h2>
                            </div>

                            <button
                                type="button"
                                onClick={closeApplicationForm}
                                disabled={applying}
                                aria-label="Close application form"
                                className="rounded-lg p-2 text-[#647267] hover:bg-[#F1F7F0] disabled:opacity-50"
                            >
                                <X size={20} />
                            </button>
                        </div>

                        <div className="mt-5 rounded-xl bg-[#F5FAF4] p-4">
                            <p className="text-sm font-bold text-[#183D2B]">
                                {formatCategory(selectedJob.category)}
                            </p>
                            <p className="mt-1 text-sm text-[#647267]">
                                ₹{Number(selectedJob.wagePerDay).toLocaleString('en-IN')}/day
                                {' · '}
                                {selectedJob.village}, {selectedJob.district}
                            </p>
                        </div>

                        <form onSubmit={handleApply} className="mt-5">
                            <label
                                htmlFor="coverMessage"
                                className="mb-2 block text-sm font-bold text-[#34483A]"
                            >
                                Message to Farmer
                                <span className="ml-2 font-normal text-[#829084]">
                                    (Optional)
                                </span>
                            </label>

                            <textarea
                                id="coverMessage"
                                value={coverMessage}
                                onChange={(event) =>
                                    setCoverMessage(event.target.value)
                                }
                                maxLength={1000}
                                rows={5}
                                placeholder="Introduce yourself and briefly describe your farming experience or interest in this job..."
                                disabled={applying}
                                className="w-full resize-y rounded-xl border border-[#DCE6DA] px-4 py-3 text-sm leading-6 text-[#26332B] outline-none focus:border-[#238B45] disabled:bg-gray-50"
                            />

                            <p className="mt-1 text-right text-xs text-[#829084]">
                                {coverMessage.length}/1000 characters
                            </p>

                            {applicationError && (
                                <div className="mt-4 flex items-start gap-2 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">
                                    <AlertCircle size={18} className="mt-0.5 shrink-0" />
                                    <p>{applicationError}</p>
                                </div>
                            )}

                            <div className="mt-5 flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
                                <button
                                    type="button"
                                    onClick={closeApplicationForm}
                                    disabled={applying}
                                    className="rounded-xl border border-[#DCE6DA] px-5 py-3 text-sm font-semibold text-[#405448] hover:bg-[#F5FAF4] disabled:opacity-50"
                                >
                                    Cancel
                                </button>

                                <button
                                    type="submit"
                                    disabled={applying}
                                    className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#238B45] px-6 py-3 text-sm font-bold text-white transition hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:opacity-60"
                                >
                                    <Send size={16} />
                                    {applying ? 'Submitting...' : 'Submit Application'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    )
}
