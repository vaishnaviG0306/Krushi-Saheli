
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
    ArrowLeft,
    MapPin,
    BriefcaseBusiness,
    CalendarDays,
    CheckCircle2,
    AlertCircle,
    LoaderCircle,
    Save,
    UserRound,
    ShieldCheck,
    Sprout,
} from 'lucide-react'

import apiClient from '../../services/api/apiClient'
import { useAuth } from '../../context/AuthContext'

const initialForm = {
    address: '',
    village: '',
    district: '',
    state: '',
    pinCode: '',
    experience: '',
}

function FormField({
                       label,
                       name,
                       value,
                       onChange,
                       placeholder,
                       required = false,
                       maxLength,
                       error,
                   }) {
    return (
        <div>
            <label
                htmlFor={name}
                className="mb-2 block text-sm font-bold text-[#344338]"
            >
                {label}
                {required && <span className="ml-1 text-red-500">*</span>}
            </label>

            <input
                id={name}
                name={name}
                value={value}
                onChange={onChange}
                placeholder={placeholder}
                maxLength={maxLength}
                required={required}
                className={`w-full rounded-xl border bg-[#FCFDFC] px-4 py-3.5 text-sm text-[#26332B] outline-none transition-all placeholder:text-[#A6B0A5] focus:border-[#238B45] focus:ring-4 focus:ring-[#238B45]/10 ${
                    error ? 'border-red-400' : 'border-[#E2EAE1]'
                }`}
            />

            {error && (
                <p className="mt-1.5 text-xs font-medium text-red-600">
                    {error}
                </p>
            )}
        </div>
    )
}

export default function WorkerProfile() {
    const { user } = useAuth()

    const [form, setForm] = useState(initialForm)
    const [available, setAvailable] = useState(null)
    const [createdAt, setCreatedAt] = useState(null)

    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)

    const [errors, setErrors] = useState({})
    const [message, setMessage] = useState('')
    const [errorMessage, setErrorMessage] = useState('')

    useEffect(() => {
        let active = true

        const fetchProfile = async () => {
            try {
                setLoading(true)
                setErrorMessage('')

                const response = await apiClient.get('/workers/profile')

                if (!active) return

                const profile = response.data

                setForm({
                    address: profile.address || '',
                    village: profile.village || '',
                    district: profile.district || '',
                    state: profile.state || '',
                    pinCode: profile.pinCode || '',
                    experience: profile.experience || '',
                })

                setAvailable(profile.available)
                setCreatedAt(profile.createdAt)
            } catch (error) {
                if (!active) return

                setErrorMessage(
                    error.response?.data?.message ||
                    'Unable to load your worker profile. Please try again.',
                )
            } finally {
                if (active) {
                    setLoading(false)
                }
            }
        }

        fetchProfile()

        return () => {
            active = false
        }
    }, [])

    const handleChange = (event) => {
        const { name, value } = event.target

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }))

        setErrors((previous) => ({
            ...previous,
            [name]: '',
        }))

        setMessage('')
        setErrorMessage('')
    }

    const validateForm = () => {
        const nextErrors = {}

        if (!form.address.trim()) {
            nextErrors.address = 'Address is required.'
        }

        if (!form.village.trim()) {
            nextErrors.village = 'Village is required.'
        }

        if (!form.district.trim()) {
            nextErrors.district = 'District is required.'
        }

        if (!form.state.trim()) {
            nextErrors.state = 'State is required.'
        }

        if (!/^[0-9]{6}$/.test(form.pinCode)) {
            nextErrors.pinCode = 'Enter a valid 6-digit PIN code.'
        }

        if (form.experience.length > 500) {
            nextErrors.experience = 'Maximum 500 characters allowed.'
        }

        setErrors(nextErrors)

        return Object.keys(nextErrors).length === 0
    }

    const handleSubmit = async (event) => {
        event.preventDefault()

        setMessage('')
        setErrorMessage('')

        if (!validateForm()) {
            return
        }

        try {
            setSaving(true)

            const payload = {
                address: form.address.trim(),
                village: form.village.trim(),
                district: form.district.trim(),
                state: form.state.trim(),
                pinCode: form.pinCode,
                experience: form.experience.trim(),
            }

            const response = await apiClient.put(
                '/workers/profile',
                payload,
            )

            setMessage(
                response.data?.message ||
                'Your profile has been updated successfully.',
            )
        } catch (error) {
            setErrorMessage(
                error.response?.data?.message ||
                'Unable to update your profile. Please try again.',
            )
        } finally {
            setSaving(false)
        }
    }

    const formattedDate = createdAt
        ? new Date(createdAt).toLocaleDateString('en-IN', {
            day: 'numeric',
            month: 'long',
            year: 'numeric',
        })
        : 'Not available'

    const firstName = user?.fullName?.split(' ')[0] || 'Worker'

    if (loading) {
        return (
            <main className="flex min-h-screen items-center justify-center bg-[#F7FAF6]">
                <div className="text-center">
                    <LoaderCircle
                        size={38}
                        className="mx-auto animate-spin text-[#238B45]"
                    />
                    <p className="mt-4 text-sm font-semibold text-[#647267]">
                        Loading your profile...
                    </p>
                </div>
            </main>
        )
    }

    return (
        <main className="min-h-screen bg-[#F7FAF6] px-5 py-8 sm:px-8 lg:px-12">
            <div className="mx-auto max-w-5xl">

                {/* Page Header */}
                <div className="mb-8">
                    <Link
                        to="/worker/dashboard"
                        className="inline-flex items-center gap-2 text-sm font-bold text-[#718071] transition-colors hover:text-[#238B45]"
                    >
                        <ArrowLeft size={17} />
                        Back to Dashboard
                    </Link>

                    <div className="mt-6 flex flex-wrap items-center justify-between gap-4">
                        <div>
                            <div className="mb-2 flex items-center gap-2 text-xs font-bold uppercase tracking-[0.16em] text-[#238B45]">
                                <Sprout size={15} />
                                Worker workspace
                            </div>

                            <h1 className="font-display text-3xl font-extrabold tracking-tight text-[#123D2B] sm:text-4xl">
                                My Profile
                            </h1>

                            <p className="mt-2 text-sm text-[#7D897D]">
                                Manage your personal location and work experience.
                            </p>
                        </div>

                        <div
                            className={`inline-flex items-center gap-2 rounded-full px-4 py-2 text-xs font-bold ${
                                available
                                    ? 'bg-[#E8F5E9] text-[#238B45]'
                                    : 'bg-[#FFF1E9] text-[#B46A36]'
                            }`}
                        >
                            <span
                                className={`h-2 w-2 rounded-full ${
                                    available ? 'bg-[#238B45]' : 'bg-[#D18A4D]'
                                }`}
                            />
                            {available === null
                                ? 'Status unavailable'
                                : available
                                    ? 'Available for work'
                                    : 'Currently unavailable'}
                        </div>
                    </div>
                </div>

                {/* Error Banner */}
                {errorMessage && (
                    <div className="mb-6 flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                        <AlertCircle size={19} className="mt-0.5 shrink-0" />
                        <p>{errorMessage}</p>
                    </div>
                )}

                {/* Success Banner */}
                {message && (
                    <div className="mb-6 flex items-start gap-3 rounded-xl border border-green-200 bg-green-50 p-4 text-sm font-semibold text-green-800">
                        <CheckCircle2 size={19} className="mt-0.5 shrink-0" />
                        <p>{message}</p>
                    </div>
                )}

                <div className="grid items-start gap-6 lg:grid-cols-[1fr_290px]">

                    {/* Profile Form */}
                    <section className="overflow-hidden rounded-2xl border border-[#E6EEE5] bg-white shadow-sm">
                        <div className="border-b border-[#EDF1EA] px-6 py-6 sm:px-8">
                            <div className="flex items-center gap-3">
                                <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-[#E8F5E9] text-[#238B45]">
                                    <UserRound size={23} />
                                </div>

                                <div>
                                    <h2 className="font-extrabold text-[#123D2B]">
                                        Profile information
                                    </h2>
                                    <p className="mt-1 text-xs text-[#8A9689]">
                                        Fields marked with * are required.
                                    </p>
                                </div>
                            </div>
                        </div>

                        <form
                            onSubmit={handleSubmit}
                            className="space-y-7 p-6 sm:p-8"
                        >
                            {/* Account Information */}
                            <div>
                                <h3 className="mb-4 text-sm font-extrabold text-[#344338]">
                                    Account information
                                </h3>

                                <div className="grid gap-4 sm:grid-cols-2">
                                    <div>
                                        <label className="mb-2 block text-sm font-bold text-[#344338]">
                                            Full name
                                        </label>
                                        <div className="rounded-xl border border-[#E2EAE1] bg-[#F5F8F4] px-4 py-3.5 text-sm font-semibold text-[#667366]">
                                            {user?.fullName || 'Not available'}
                                        </div>
                                    </div>

                                    <div>
                                        <label className="mb-2 block text-sm font-bold text-[#344338]">
                                            Email address
                                        </label>
                                        <div className="break-all rounded-xl border border-[#E2EAE1] bg-[#F5F8F4] px-4 py-3.5 text-sm font-semibold text-[#667366]">
                                            {user?.email || 'Not available'}
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div className="border-t border-[#EDF1EA]" />

                            {/* Location */}
                            <div>
                                <div className="mb-4 flex items-center gap-2">
                                    <MapPin size={18} className="text-[#238B45]" />
                                    <h3 className="text-sm font-extrabold text-[#344338]">
                                        Location details
                                    </h3>
                                </div>

                                <div className="space-y-4">
                                    <FormField
                                        label="Full address"
                                        name="address"
                                        value={form.address}
                                        onChange={handleChange}
                                        placeholder="House number, street and area"
                                        required
                                        maxLength={500}
                                        error={errors.address}
                                    />

                                    <div className="grid gap-4 sm:grid-cols-2">
                                        <FormField
                                            label="Village"
                                            name="village"
                                            value={form.village}
                                            onChange={handleChange}
                                            placeholder="Enter village"
                                            required
                                            maxLength={100}
                                            error={errors.village}
                                        />

                                        <FormField
                                            label="District"
                                            name="district"
                                            value={form.district}
                                            onChange={handleChange}
                                            placeholder="Enter district"
                                            required
                                            maxLength={100}
                                            error={errors.district}
                                        />

                                        <FormField
                                            label="State"
                                            name="state"
                                            value={form.state}
                                            onChange={handleChange}
                                            placeholder="Enter state"
                                            required
                                            maxLength={100}
                                            error={errors.state}
                                        />

                                        <FormField
                                            label="PIN code"
                                            name="pinCode"
                                            value={form.pinCode}
                                            onChange={handleChange}
                                            placeholder="6-digit PIN code"
                                            required
                                            maxLength={6}
                                            error={errors.pinCode}
                                        />
                                    </div>
                                </div>
                            </div>

                            <div className="border-t border-[#EDF1EA]" />

                            {/* Experience */}
                            <div>
                                <div className="mb-4 flex items-center gap-2">
                                    <BriefcaseBusiness size={18} className="text-[#238B45]" />
                                    <h3 className="text-sm font-extrabold text-[#344338]">
                                        Work experience
                                    </h3>
                                </div>

                                <label
                                    htmlFor="experience"
                                    className="mb-2 block text-sm font-bold text-[#344338]"
                                >
                                    Describe your agricultural work experience
                                </label>

                                <textarea
                                    id="experience"
                                    name="experience"
                                    value={form.experience}
                                    onChange={handleChange}
                                    maxLength={500}
                                    rows={5}
                                    placeholder="For example: Experience in harvesting, sowing, planting, irrigation or other agricultural activities..."
                                    className="w-full resize-y rounded-xl border border-[#E2EAE1] bg-[#FCFDFC] px-4 py-3.5 text-sm leading-6 text-[#26332B] outline-none transition-all placeholder:text-[#A6B0A5] focus:border-[#238B45] focus:ring-4 focus:ring-[#238B45]/10"
                                />

                                <div className="mt-2 flex items-center justify-between">
                                    {errors.experience ? (
                                        <p className="text-xs font-medium text-red-600">
                                            {errors.experience}
                                        </p>
                                    ) : (
                                        <p className="text-xs text-[#929D91]">
                                            Optional field
                                        </p>
                                    )}

                                    <span className="text-xs text-[#929D91]">
                                        {form.experience.length}/500
                                    </span>
                                </div>
                            </div>

                            {/* Save Button */}
                            <div className="border-t border-[#EDF1EA] pt-6">
                                <button
                                    type="submit"
                                    disabled={saving}
                                    className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[#238B45] px-6 py-4 text-sm font-extrabold text-white shadow-lg shadow-[#238B45]/15 transition-all hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:opacity-60 sm:w-auto"
                                >
                                    {saving ? (
                                        <>
                                            <LoaderCircle size={18} className="animate-spin" />
                                            Saving changes...
                                        </>
                                    ) : (
                                        <>
                                            <Save size={18} />
                                            Save profile
                                        </>
                                    )}
                                </button>
                            </div>
                        </form>
                    </section>

                    {/* Profile Side Panel */}
                    <aside className="space-y-5">
                        <div className="rounded-2xl border border-[#E6EEE5] bg-white p-6 shadow-sm">
                            <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-xl font-extrabold text-[#238B45]">
                                {(firstName.charAt(0) || 'W').toUpperCase()}
                            </div>

                            <h3 className="mt-4 text-lg font-extrabold text-[#123D2B]">
                                {user?.fullName || 'Worker'}
                            </h3>

                            <p className="mt-1 break-all text-xs text-[#879386]">
                                {user?.email}
                            </p>

                            <div className="mt-5 space-y-4 border-t border-[#EDF1EA] pt-5">
                                <div className="flex items-start gap-3">
                                    <div className="rounded-lg bg-[#F0F7F0] p-2 text-[#238B45]">
                                        <ShieldCheck size={17} />
                                    </div>
                                    <div>
                                        <p className="text-xs font-bold text-[#344338]">
                                            Account role
                                        </p>
                                        <p className="mt-1 text-xs text-[#879386]">
                                            Registered Worker
                                        </p>
                                    </div>
                                </div>

                                <div className="flex items-start gap-3">
                                    <div className="rounded-lg bg-[#F0F7F0] p-2 text-[#238B45]">
                                        <CalendarDays size={17} />
                                    </div>
                                    <div>
                                        <p className="text-xs font-bold text-[#344338]">
                                            Profile created
                                        </p>
                                        <p className="mt-1 text-xs text-[#879386]">
                                            {formattedDate}
                                        </p>
                                    </div>
                                </div>

                                <div className="flex items-start gap-3">
                                    <div className="rounded-lg bg-[#F0F7F0] p-2 text-[#238B45]">
                                        <CheckCircle2 size={17} />
                                    </div>
                                    <div>
                                        <p className="text-xs font-bold text-[#344338]">
                                            Work availability
                                        </p>
                                        <p className="mt-1 text-xs text-[#238B45]">
                                            {available === null
                                                ? 'Not available'
                                                : available
                                                    ? 'Available for opportunities'
                                                    : 'Currently unavailable'}
                                        </p>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div className="rounded-2xl bg-[#123D2B] p-6 text-white">
                            <Sprout size={25} className="text-[#8BD39B]" />

                            <h3 className="mt-4 font-extrabold">
                                Build a stronger profile
                            </h3>

                            <p className="mt-2 text-xs leading-6 text-white/65">
                                Keep your location and experience updated so
                                farmers can understand your work background.
                            </p>
                        </div>
                    </aside>
                </div>

                <footer className="mt-10 border-t border-[#E5EDE4] py-6 text-center text-xs text-[#98A397]">
                    © {new Date().getFullYear()} Krushi Saheli. Growing Together. Empowering Agriculture.
                </footer>
            </div>
        </main>
    )
}
