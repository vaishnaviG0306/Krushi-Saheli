
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
    ArrowLeft,
    ArrowRight,
    Eye,
    EyeOff,
    LockKeyhole,
    Mail,
    Phone,
    Sprout,
    UserRound,
    Users,
} from 'lucide-react'

import Logo from '../../components/common/Logo'
import { useAuth } from '../../context/AuthContext'

const initialForm = {
    fullName: '',
    email: '',
    phoneNumber: '',
    password: '',
    confirmPassword: '',
}

export default function Register() {
    const navigate = useNavigate()
    const { register } = useAuth()

    const [role, setRole] = useState('WORKER')
    const [formData, setFormData] = useState(initialForm)
    const [showPassword, setShowPassword] = useState(false)
    const [showConfirmPassword, setShowConfirmPassword] = useState(false)
    const [errors, setErrors] = useState({})
    const [serverError, setServerError] = useState('')
    const [submitting, setSubmitting] = useState(false)

    const handleChange = (event) => {
        const { name, value } = event.target

        setFormData((previous) => ({
            ...previous,
            [name]: value,
        }))

        setErrors((previous) => ({
            ...previous,
            [name]: '',
        }))

        setServerError('')
    }

    const validateForm = () => {
        const newErrors = {}

        const fullName = formData.fullName.trim()
        const email = formData.email.trim()
        const phone = formData.phoneNumber.trim()

        if (!fullName) {
            newErrors.fullName = 'Full name is required.'
        } else if (fullName.length > 100) {
            newErrors.fullName = 'Full name cannot exceed 100 characters.'
        }

        if (!email) {
            newErrors.email = 'Email address is required.'
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            newErrors.email = 'Enter a valid email address.'
        } else if (email.length > 150) {
            newErrors.email = 'Email cannot exceed 150 characters.'
        }

        if (phone && !/^\+?[0-9]{10,15}$/.test(phone)) {
            newErrors.phoneNumber = 'Enter a valid phone number (10–15 digits).'
        }

        if (!formData.password) {
            newErrors.password = 'Password is required.'
        } else if (
            formData.password.length < 8 ||
            formData.password.length > 72
        ) {
            newErrors.password = 'Password must contain 8–72 characters.'
        }

        if (!formData.confirmPassword) {
            newErrors.confirmPassword = 'Please confirm your password.'
        } else if (formData.password !== formData.confirmPassword) {
            newErrors.confirmPassword = 'Passwords do not match.'
        }

        setErrors(newErrors)

        return Object.keys(newErrors).length === 0
    }

    const handleSubmit = async (event) => {
        event.preventDefault()
        setServerError('')

        if (!validateForm()) return

        setSubmitting(true)

        try {
            await register({
                fullName: formData.fullName.trim(),
                email: formData.email.trim(),
                password: formData.password,
                phoneNumber: formData.phoneNumber.trim(),
                role,
            })

            navigate('/login', {
                replace: true,
                state: {
                    message: 'Registration successful! Please sign in.',
                    email: formData.email.trim(),
                },
            })
        } catch (error) {
            setServerError(
                error.response?.data?.message ||
                error.response?.data?.error ||
                'Registration failed. Please check your details and try again.',
            )
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <main className="min-h-screen bg-white lg:grid lg:grid-cols-2">
            {/* Left: Registration Form */}
            <section className="flex min-h-screen flex-col px-5 py-7 sm:px-10 lg:px-14 xl:px-20">
                <div className="flex items-center justify-between">
                    <Logo compact />

                    <Link
                        to="/"
                        className="inline-flex items-center gap-2 text-sm font-semibold text-[#718073] transition-colors hover:text-[#238B45]"
                    >
                        <ArrowLeft size={16} />
                        Back to Home
                    </Link>
                </div>

                <div className="mx-auto w-full max-w-[480px] flex-1 py-12">
                    <div className="mb-8">
                        <div className="mb-5 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                            <Sprout size={28} />
                        </div>

                        <p className="text-xs font-extrabold uppercase tracking-[0.18em] text-[#238B45]">
                            Join Our Community
                        </p>

                        <h1 className="mt-3 font-display text-3xl font-extrabold tracking-tight text-[#123D2B] sm:text-4xl">
                            Create Your Account
                        </h1>

                        <p className="mt-3 text-sm leading-7 text-[#718073]">
                            Get started with Krushi Saheli and connect with agricultural
                            opportunities.
                        </p>
                    </div>

                    {/* Account Type */}
                    <div className="mb-7">
                        <p className="mb-3 text-sm font-bold text-[#26332B]">
                            I want to join as a
                        </p>

                        <div className="grid grid-cols-2 gap-3">
                            <button
                                type="button"
                                onClick={() => setRole('FARMER')}
                                className={`rounded-2xl border p-4 text-left transition-all ${
                                    role === 'FARMER'
                                        ? 'border-[#238B45] bg-[#F0F8F0] ring-2 ring-[#238B45]/10'
                                        : 'border-[#DCE8DC] bg-white hover:border-[#A5C9AA]'
                                }`}
                            >
                                <div className={`mb-3 flex h-10 w-10 items-center justify-center rounded-xl ${
                                    role === 'FARMER'
                                        ? 'bg-[#238B45] text-white'
                                        : 'bg-[#E8F5E9] text-[#238B45]'
                                }`}>
                                    <Sprout size={21} />
                                </div>

                                <p className="text-sm font-extrabold text-[#123D2B]">
                                    Farmer
                                </p>

                                <p className="mt-1 text-xs leading-5 text-[#718073]">
                                    Hire agricultural workers
                                </p>
                            </button>

                            <button
                                type="button"
                                onClick={() => setRole('WORKER')}
                                className={`rounded-2xl border p-4 text-left transition-all ${
                                    role === 'WORKER'
                                        ? 'border-[#238B45] bg-[#F0F8F0] ring-2 ring-[#238B45]/10'
                                        : 'border-[#DCE8DC] bg-white hover:border-[#A5C9AA]'
                                }`}
                            >
                                <div className={`mb-3 flex h-10 w-10 items-center justify-center rounded-xl ${
                                    role === 'WORKER'
                                        ? 'bg-[#238B45] text-white'
                                        : 'bg-[#E8F5E9] text-[#238B45]'
                                }`}>
                                    <Users size={21} />
                                </div>

                                <p className="text-sm font-extrabold text-[#123D2B]">
                                    Worker
                                </p>

                                <p className="mt-1 text-xs leading-5 text-[#718073]">
                                    Find agricultural jobs
                                </p>
                            </button>
                        </div>
                    </div>

                    {serverError && (
                        <div
                            role="alert"
                            className="mb-5 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm font-medium text-red-700"
                        >
                            {serverError}
                        </div>
                    )}

                    <form onSubmit={handleSubmit} noValidate>
                        {/* Full Name */}
                        <div className="mb-5">
                            <label
                                htmlFor="fullName"
                                className="mb-2 block text-sm font-bold text-[#26332B]"
                            >
                                Full Name
                            </label>

                            <div className={`flex items-center rounded-xl border ${
                                errors.fullName
                                    ? 'border-red-400'
                                    : 'border-[#DCE8DC] focus-within:border-[#238B45] focus-within:ring-4 focus-within:ring-[#238B45]/10'
                            }`}>
                                <UserRound className="ml-4 shrink-0 text-[#91A093]" size={19} />

                                <input
                                    id="fullName"
                                    name="fullName"
                                    type="text"
                                    value={formData.fullName}
                                    onChange={handleChange}
                                    placeholder="Enter your full name"
                                    autoComplete="name"
                                    maxLength={100}
                                    className="w-full bg-transparent px-4 py-4 text-sm text-[#26332B] outline-none placeholder:text-[#A0AAA1]"
                                />
                            </div>

                            {errors.fullName && (
                                <p className="mt-2 text-xs text-red-600">{errors.fullName}</p>
                            )}
                        </div>

                        {/* Email */}
                        <div className="mb-5">
                            <label
                                htmlFor="email"
                                className="mb-2 block text-sm font-bold text-[#26332B]"
                            >
                                Email Address
                            </label>

                            <div className={`flex items-center rounded-xl border ${
                                errors.email
                                    ? 'border-red-400'
                                    : 'border-[#DCE8DC] focus-within:border-[#238B45] focus-within:ring-4 focus-within:ring-[#238B45]/10'
                            }`}>
                                <Mail className="ml-4 shrink-0 text-[#91A093]" size={19} />

                                <input
                                    id="email"
                                    name="email"
                                    type="email"
                                    value={formData.email}
                                    onChange={handleChange}
                                    placeholder="you@example.com"
                                    autoComplete="email"
                                    maxLength={150}
                                    className="w-full bg-transparent px-4 py-4 text-sm text-[#26332B] outline-none placeholder:text-[#A0AAA1]"
                                />
                            </div>

                            {errors.email && (
                                <p className="mt-2 text-xs text-red-600">{errors.email}</p>
                            )}
                        </div>

                        {/* Phone */}
                        <div className="mb-5">
                            <label
                                htmlFor="phoneNumber"
                                className="mb-2 block text-sm font-bold text-[#26332B]"
                            >
                                Phone Number <span className="font-normal text-[#91A093]">(Optional)</span>
                            </label>

                            <div className={`flex items-center rounded-xl border ${
                                errors.phoneNumber
                                    ? 'border-red-400'
                                    : 'border-[#DCE8DC] focus-within:border-[#238B45] focus-within:ring-4 focus-within:ring-[#238B45]/10'
                            }`}>
                                <Phone className="ml-4 shrink-0 text-[#91A093]" size={19} />

                                <input
                                    id="phoneNumber"
                                    name="phoneNumber"
                                    type="tel"
                                    value={formData.phoneNumber}
                                    onChange={handleChange}
                                    placeholder="Enter your phone number"
                                    autoComplete="tel"
                                    className="w-full bg-transparent px-4 py-4 text-sm text-[#26332B] outline-none placeholder:text-[#A0AAA1]"
                                />
                            </div>

                            {errors.phoneNumber && (
                                <p className="mt-2 text-xs text-red-600">{errors.phoneNumber}</p>
                            )}
                        </div>

                        {/* Password */}
                        <div className="mb-5">
                            <label
                                htmlFor="password"
                                className="mb-2 block text-sm font-bold text-[#26332B]"
                            >
                                Password
                            </label>

                            <div className={`flex items-center rounded-xl border ${
                                errors.password
                                    ? 'border-red-400'
                                    : 'border-[#DCE8DC] focus-within:border-[#238B45] focus-within:ring-4 focus-within:ring-[#238B45]/10'
                            }`}>
                                <LockKeyhole className="ml-4 shrink-0 text-[#91A093]" size={19} />

                                <input
                                    id="password"
                                    name="password"
                                    type={showPassword ? 'text' : 'password'}
                                    value={formData.password}
                                    onChange={handleChange}
                                    placeholder="Create a password"
                                    autoComplete="new-password"
                                    className="w-full bg-transparent px-4 py-4 text-sm text-[#26332B] outline-none placeholder:text-[#A0AAA1]"
                                />

                                <button
                                    type="button"
                                    onClick={() => setShowPassword(!showPassword)}
                                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                                    className="mr-4 text-[#91A093] hover:text-[#238B45]"
                                >
                                    {showPassword ? <EyeOff size={19} /> : <Eye size={19} />}
                                </button>
                            </div>

                            {errors.password && (
                                <p className="mt-2 text-xs text-red-600">{errors.password}</p>
                            )}
                        </div>

                        {/* Confirm Password */}
                        <div className="mb-7">
                            <label
                                htmlFor="confirmPassword"
                                className="mb-2 block text-sm font-bold text-[#26332B]"
                            >
                                Confirm Password
                            </label>

                            <div className={`flex items-center rounded-xl border ${
                                errors.confirmPassword
                                    ? 'border-red-400'
                                    : 'border-[#DCE8DC] focus-within:border-[#238B45] focus-within:ring-4 focus-within:ring-[#238B45]/10'
                            }`}>
                                <LockKeyhole className="ml-4 shrink-0 text-[#91A093]" size={19} />

                                <input
                                    id="confirmPassword"
                                    name="confirmPassword"
                                    type={showConfirmPassword ? 'text' : 'password'}
                                    value={formData.confirmPassword}
                                    onChange={handleChange}
                                    placeholder="Re-enter your password"
                                    autoComplete="new-password"
                                    className="w-full bg-transparent px-4 py-4 text-sm text-[#26332B] outline-none placeholder:text-[#A0AAA1]"
                                />

                                <button
                                    type="button"
                                    onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                                    aria-label={showConfirmPassword ? 'Hide password' : 'Show password'}
                                    className="mr-4 text-[#91A093] hover:text-[#238B45]"
                                >
                                    {showConfirmPassword ? <EyeOff size={19} /> : <Eye size={19} />}
                                </button>
                            </div>

                            {errors.confirmPassword && (
                                <p className="mt-2 text-xs text-red-600">
                                    {errors.confirmPassword}
                                </p>
                            )}
                        </div>

                        <button
                            type="submit"
                            disabled={submitting}
                            className="group flex w-full items-center justify-center gap-3 rounded-xl bg-[#238B45] px-6 py-4 text-sm font-extrabold text-white shadow-lg shadow-[#238B45]/15 transition-all hover:-translate-y-0.5 hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:opacity-60"
                        >
                            {submitting ? 'Creating Account...' : 'Create Account'}

                            {!submitting && (
                                <ArrowRight
                                    size={18}
                                    className="transition-transform group-hover:translate-x-1"
                                />
                            )}
                        </button>
                    </form>

                    <p className="mt-8 text-center text-sm text-[#718073]">
                        Already have an account?{' '}
                        <Link
                            to="/login"
                            className="font-extrabold text-[#238B45] hover:text-[#123D2B]"
                        >
                            Sign In
                        </Link>
                    </p>
                </div>

                <p className="py-4 text-center text-xs text-[#A0AAA1]">
                    © {new Date().getFullYear()} Krushi Saheli. All rights reserved.
                </p>
            </section>

            {/* Right: Brand Panel */}
            <section className="relative hidden min-h-screen overflow-hidden bg-[#123D2B] lg:block">
                <img
                    src="https://images.unsplash.com/photo-1499529112087-3cb3b73cec95?auto=format&fit=crop&w=1400&q=90"
                    alt="Green agricultural landscape"
                    className="absolute inset-0 h-full w-full object-cover"
                />

                <div className="absolute inset-0 bg-gradient-to-br from-[#123D2B]/90 via-[#123D2B]/65 to-[#123D2B]/80" />

                <div className="relative z-10 flex min-h-screen flex-col justify-between p-12 xl:p-16">
                    <div className="max-w-md">
                        <div className="inline-flex items-center gap-2 rounded-full border border-white/20 bg-white/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.15em] text-[#D9EEDB]">
                            <Sprout size={15} />
                            Growing Together
                        </div>

                        <h2 className="mt-10 font-display text-4xl font-extrabold leading-tight text-white xl:text-5xl">
                            Your journey
                            <span className="block text-[#A5D6A7]">
                begins with one connection.
              </span>
                        </h2>

                        <p className="mt-6 text-base leading-8 text-white/75">
                            Whether you are looking for agricultural workers or seeking
                            meaningful employment, there is a place for you here.
                        </p>
                    </div>

                    <div className="rounded-3xl border border-white/20 bg-white/10 p-7 backdrop-blur-xl">
                        <div className="flex items-center gap-3">
                            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-white/15 text-[#C8E6C9]">
                                <Sprout size={25} />
                            </div>

                            <div>
                                <p className="font-display text-lg font-extrabold text-white">
                                    Krushi Saheli
                                </p>

                                <p className="mt-1 text-xs text-white/65">
                                    Growing Together. Empowering Agriculture.
                                </p>
                            </div>
                        </div>

                        <p className="mt-6 text-sm leading-7 text-white/80">
                            Connecting farmers and women workers through accessible
                            agricultural opportunities.
                        </p>
                    </div>
                </div>
            </section>
        </main>
    )
}
