
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
    ArrowLeft,
    ArrowRight,
    Eye,
    EyeOff,
    LockKeyhole,
    Mail,
    ShieldCheck,
    Sprout,
} from 'lucide-react'

import Logo from '../../components/common/Logo'
import { useAuth } from '../../context/AuthContext'

export default function Login() {
    const navigate = useNavigate()
    const { login } = useAuth()

    const [formData, setFormData] = useState({
        email: '',
        password: '',
    })

    const [showPassword, setShowPassword] = useState(false)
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

        const email = formData.email.trim()

        if (!email) {
            newErrors.email = 'Email address is required.'
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            newErrors.email = 'Enter a valid email address.'
        }

        if (!formData.password) {
            newErrors.password = 'Password is required.'
        } else if (
            formData.password.length < 8 ||
            formData.password.length > 72
        ) {
            newErrors.password = 'Password must contain 8–72 characters.'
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
            await login({
                email: formData.email.trim(),
                password: formData.password,
            })

            navigate('/', { replace: true })
        } catch (error) {
            setServerError(
                error.response?.data?.message ||
                error.response?.data?.error ||
                'Unable to sign in. Please check your credentials and try again.',
            )
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <main className="min-h-screen bg-white lg:grid lg:grid-cols-2">
            {/* Left: Login Form */}
            <section className="flex min-h-screen flex-col px-5 py-7 sm:px-10 lg:px-16 xl:px-24">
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

                <div className="mx-auto flex w-full max-w-[440px] flex-1 flex-col justify-center py-14">
                    <div className="mb-8">
                        <div className="mb-6 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                            <LockKeyhole size={27} />
                        </div>

                        <p className="text-xs font-extrabold uppercase tracking-[0.18em] text-[#238B45]">
                            Welcome Back
                        </p>

                        <h1 className="mt-3 font-display text-3xl font-extrabold tracking-tight text-[#123D2B] sm:text-4xl">
                            Sign in to your account
                        </h1>

                        <p className="mt-4 text-sm leading-7 text-[#718073]">
                            Access your Krushi Saheli account and continue connecting
                            with agricultural opportunities.
                        </p>
                    </div>

                    {serverError && (
                        <div
                            role="alert"
                            className="mb-6 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm font-medium text-red-700"
                        >
                            {serverError}
                        </div>
                    )}

                    <form onSubmit={handleSubmit} noValidate>
                        {/* Email */}
                        <div className="mb-5">
                            <label
                                htmlFor="email"
                                className="mb-2 block text-sm font-bold text-[#26332B]"
                            >
                                Email Address
                            </label>

                            <div className={`flex items-center rounded-xl border bg-white transition-all ${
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
                                    className="w-full rounded-xl bg-transparent px-4 py-4 text-sm text-[#26332B] outline-none placeholder:text-[#A0AAA1]"
                                />
                            </div>

                            {errors.email && (
                                <p className="mt-2 text-xs font-medium text-red-600">
                                    {errors.email}
                                </p>
                            )}
                        </div>

                        {/* Password */}
                        <div className="mb-6">
                            <label
                                htmlFor="password"
                                className="mb-2 block text-sm font-bold text-[#26332B]"
                            >
                                Password
                            </label>

                            <div className={`flex items-center rounded-xl border bg-white transition-all ${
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
                                    placeholder="Enter your password"
                                    autoComplete="current-password"
                                    className="w-full bg-transparent px-4 py-4 text-sm text-[#26332B] outline-none placeholder:text-[#A0AAA1]"
                                />

                                <button
                                    type="button"
                                    onClick={() => setShowPassword(!showPassword)}
                                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                                    className="mr-4 text-[#91A093] transition-colors hover:text-[#238B45]"
                                >
                                    {showPassword ? <EyeOff size={19} /> : <Eye size={19} />}
                                </button>
                            </div>

                            {errors.password && (
                                <p className="mt-2 text-xs font-medium text-red-600">
                                    {errors.password}
                                </p>
                            )}
                        </div>

                        {/* Submit */}
                        <button
                            type="submit"
                            disabled={submitting}
                            className="group flex w-full items-center justify-center gap-3 rounded-xl bg-[#238B45] px-6 py-4 text-sm font-extrabold text-white shadow-lg shadow-[#238B45]/15 transition-all duration-300 hover:-translate-y-0.5 hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:opacity-60"
                        >
                            {submitting ? 'Signing in...' : 'Sign In'}

                            {!submitting && (
                                <ArrowRight
                                    size={18}
                                    className="transition-transform group-hover:translate-x-1"
                                />
                            )}
                        </button>
                    </form>

                    <div className="mt-8 text-center">
                        <p className="text-sm text-[#718073]">
                            Don't have an account?{' '}
                            <Link
                                to="/register"
                                className="font-extrabold text-[#238B45] hover:text-[#123D2B]"
                            >
                                Create an account
                            </Link>
                        </p>
                    </div>

                    <div className="mt-9 flex items-center justify-center gap-2 text-xs text-[#849186]">
                        <ShieldCheck size={16} className="text-[#238B45]" />
                        Your account information is securely protected.
                    </div>
                </div>

                <p className="py-4 text-center text-xs text-[#A0AAA1]">
                    © {new Date().getFullYear()} Krushi Saheli. All rights reserved.
                </p>
            </section>

            {/* Right: Agricultural Brand Panel */}
            <section className="relative hidden min-h-screen overflow-hidden bg-[#123D2B] lg:block">
                <img
                    src="https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=1400&q=90"
                    alt="Green agricultural fields"
                    className="absolute inset-0 h-full w-full object-cover"
                />

                <div className="absolute inset-0 bg-gradient-to-br from-[#123D2B]/90 via-[#123D2B]/65 to-[#123D2B]/80" />

                <div className="relative z-10 flex min-h-screen flex-col justify-between p-12 xl:p-16">
                    <div className="max-w-md">
                        <div className="inline-flex items-center gap-2 rounded-full border border-white/20 bg-white/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.15em] text-[#D9EEDB] backdrop-blur-md">
                            <Sprout size={15} />
                            Growing Together
                        </div>

                        <h2 className="mt-10 font-display text-4xl font-extrabold leading-tight text-white xl:text-5xl">
                            Every connection
                            <span className="block text-[#A5D6A7]">
                creates an opportunity.
              </span>
                        </h2>

                        <p className="mt-6 text-base leading-8 text-white/75">
                            Bringing farmers and women workers together through
                            accessible agricultural employment opportunities.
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
                            A platform designed to make agricultural work connections
                            simpler, more accessible, and more organized.
                        </p>
                    </div>
                </div>
            </section>
        </main>
    )
}
