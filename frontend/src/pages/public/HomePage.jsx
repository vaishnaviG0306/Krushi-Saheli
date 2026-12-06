
import { motion } from 'framer-motion'
import {
    ArrowUpRight,
    Users,
    ShieldCheck,
    Clock3,
    Sprout,
    HeartHandshake,
    CheckCircle2,
} from 'lucide-react'
import { Link } from 'react-router-dom'

import Navbar from '../../components/layout/Navbar'
import HeroSection from '../../components/layout/HeroSection'
import HowItWorks from '../../components/layout/HowItWorks'

const farmerBenefits = [
    'Find agricultural workers more easily',
    'Publish job opportunities',
    'Review applications and worker profiles',
    'Manage hiring and work progress',
]

const workerBenefits = [
    'Discover agricultural work opportunities',
    'Create a professional worker profile',
    'Apply for suitable jobs',
    'Build experience and employment history',
]

const features = [
    {
        icon: ShieldCheck,
        title: 'Trust and Transparency',
        description:
            'Clear job information and structured profiles help both sides make informed decisions.',
    },
    {
        icon: Clock3,
        title: 'Flexible Opportunities',
        description:
            'Discover work opportunities that can fit different schedules and agricultural needs.',
    },
    {
        icon: HeartHandshake,
        title: 'Community Empowerment',
        description:
            'Support rural livelihoods by creating meaningful connections between farmers and women.',
    },
]

function SectionHeading({ eyebrow, title, description }) {
    return (
        <div className="mx-auto mb-14 max-w-2xl text-center">
            <p className="mb-3 text-xs font-extrabold uppercase tracking-[0.2em] text-[#238B45]">
                {eyebrow}
            </p>

            <h2 className="font-display text-3xl font-extrabold leading-tight text-[#123D2B] sm:text-4xl lg:text-5xl">
                {title}
            </h2>

            <p className="mt-5 text-base leading-8 text-[#718073]">
                {description}
            </p>
        </div>
    )
}

export default function HomePage() {
    return (
        <div className="min-h-screen overflow-hidden bg-[#F5FAF4]">
            <Navbar />

            <HeroSection />

            {/* How It Works */}
            <HowItWorks />

            {/* Benefits for Farmers */}
            <section className="section-padding px-5 sm:px-8 lg:px-12">
                <div className="mx-auto grid max-w-[1240px] items-center gap-14 lg:grid-cols-2">
                    <div className="relative">
                        <img
                            src="https://images.unsplash.com/photo-1499529112087-3cb3b73cec95?auto=format&fit=crop&w=1100&q=85"
                            alt="Agricultural field and farming landscape"
                            className="h-[400px] w-full rounded-[30px] object-cover shadow-xl sm:h-[470px]"
                        />

                        <div className="absolute -bottom-6 -right-3 rounded-2xl border border-[#E8EFE7] bg-white p-5 shadow-xl sm:right-6">
                            <div className="flex items-center gap-3">
                                <Users size={23} className="text-[#238B45]" />
                                <div>
                                    <p className="font-bold text-[#123D2B]">
                                        Better Connections
                                    </p>
                                    <p className="mt-1 text-xs text-[#718073]">
                                        For agricultural communities
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div className="pt-5 lg:pl-5">
                        <p className="mb-3 text-xs font-extrabold uppercase tracking-[0.2em] text-[#238B45]">
                            For Farmers
                        </p>

                        <h2 className="font-display text-3xl font-extrabold leading-tight text-[#123D2B] sm:text-4xl">
                            Find the Right People for Your Farm
                        </h2>

                        <p className="mt-5 text-base leading-8 text-[#718073]">
                            Finding dependable agricultural workers should not be
                            complicated. Krushi Saheli helps farmers discover workers,
                            publish job opportunities, and manage applications through
                            one convenient platform.
                        </p>

                        <div className="mt-8 space-y-4">
                            {farmerBenefits.map((benefit) => (
                                <div key={benefit} className="flex items-start gap-3">
                                    <CheckCircle2
                                        size={21}
                                        className="mt-0.5 shrink-0 text-[#238B45]"
                                    />
                                    <span className="text-sm font-semibold text-[#526157]">
                    {benefit}
                  </span>
                                </div>
                            ))}
                        </div>

                        <Link
                            to="/register"
                            className="mt-9 inline-flex items-center gap-3 rounded-xl bg-[#123D2B] px-6 py-4 text-sm font-bold text-white transition-all hover:bg-[#238B45]"
                        >
                            Join as a Farmer
                            <ArrowUpRight size={18} />
                        </Link>
                    </div>
                </div>
            </section>

            {/* Opportunities for Women */}
            <section className="section-padding bg-[#E8F5E9] px-5 sm:px-8 lg:px-12">
                <div className="mx-auto grid max-w-[1240px] items-center gap-14 lg:grid-cols-2">
                    <div className="order-2 lg:order-1">
                        <p className="mb-3 text-xs font-extrabold uppercase tracking-[0.2em] text-[#238B45]">
                            For Women Workers
                        </p>

                        <h2 className="font-display text-3xl font-extrabold leading-tight text-[#123D2B] sm:text-4xl">
                            Your Skills Deserve More Opportunities
                        </h2>

                        <p className="mt-5 text-base leading-8 text-[#647267]">
                            Discover agricultural work opportunities, connect with
                            farmers, and build your professional journey. Krushi Saheli
                            aims to make rural employment more accessible and organized.
                        </p>

                        <div className="mt-8 space-y-4">
                            {workerBenefits.map((benefit) => (
                                <div key={benefit} className="flex items-start gap-3">
                                    <CheckCircle2
                                        size={21}
                                        className="mt-0.5 shrink-0 text-[#238B45]"
                                    />
                                    <span className="text-sm font-semibold text-[#526157]">
                    {benefit}
                  </span>
                                </div>
                            ))}
                        </div>

                        <Link
                            to="/register"
                            className="mt-9 inline-flex items-center gap-3 rounded-xl bg-[#238B45] px-6 py-4 text-sm font-bold text-white transition-all hover:-translate-y-1 hover:bg-[#123D2B]"
                        >
                            Join as a Worker
                            <ArrowUpRight size={18} />
                        </Link>
                    </div>

                    <div className="relative order-1 lg:order-2">
                        <img
                            src="https://images.unsplash.com/photo-1530836369250-ef72a3f5cda8?auto=format&fit=crop&w=1100&q=85"
                            alt="Green plants growing in an agricultural field"
                            className="h-[400px] w-full rounded-[30px] object-cover shadow-xl sm:h-[470px]"
                        />

                        <div className="absolute -bottom-6 -left-3 rounded-2xl border border-white bg-white p-5 shadow-xl sm:left-6">
                            <div className="flex items-center gap-3">
                                <Sprout size={23} className="text-[#B78328]" />
                                <div>
                                    <p className="font-bold text-[#123D2B]">
                                        Skills and Growth
                                    </p>
                                    <p className="mt-1 text-xs text-[#718073]">
                                        Build your work journey
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </section>

            {/* Why Choose Us */}
            <section className="section-padding bg-white px-5 sm:px-8 lg:px-12">
                <div className="mx-auto max-w-[1240px]">
                    <SectionHeading
                        eyebrow="Why Krushi Saheli"
                        title="Built Around People and Possibilities"
                        description="Our goal is to create a more connected agricultural ecosystem where farmers and women workers can find meaningful opportunities."
                    />

                    <div className="grid gap-7 md:grid-cols-3">
                        {features.map((feature, index) => {
                            const Icon = feature.icon

                            return (
                                <motion.div
                                    key={feature.title}
                                    initial={{ opacity: 0, y: 20 }}
                                    whileInView={{ opacity: 1, y: 0 }}
                                    viewport={{ once: true }}
                                    transition={{ duration: 0.5, delay: index * 0.1 }}
                                    className="rounded-3xl border border-[#E8EFE7] bg-white p-8 transition-all duration-300 hover:-translate-y-2 hover:shadow-xl hover:shadow-[#123D2B]/5"
                                >
                                    <div className="mb-6 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                        <Icon size={27} />
                                    </div>

                                    <h3 className="font-display text-xl font-bold text-[#123D2B]">
                                        {feature.title}
                                    </h3>

                                    <p className="mt-4 text-sm leading-7 text-[#718073]">
                                        {feature.description}
                                    </p>
                                </motion.div>
                            )
                        })}
                    </div>
                </div>
            </section>

            {/* Final Call to Action */}
            <section className="px-5 pb-20 sm:px-8 lg:px-12">
                <div className="relative mx-auto max-w-[1240px] overflow-hidden rounded-[32px] bg-[#123D2B] px-7 py-16 text-center sm:px-14 lg:py-20">
                    <div className="relative mx-auto max-w-2xl">
                        <p className="text-xs font-extrabold uppercase tracking-[0.2em] text-[#A5D6A7]">
                            Be Part of the Change
                        </p>

                        <h2 className="mt-5 font-display text-3xl font-extrabold leading-tight text-white sm:text-5xl">
                            Let's Grow a Stronger Agricultural Community
                        </h2>

                        <p className="mt-6 text-base leading-8 text-white/70">
                            Whether you are a farmer looking for workers or a woman
                            searching for opportunities, your journey can start here.
                        </p>

                        <Link
                            to="/register"
                            className="mt-9 inline-flex items-center gap-3 rounded-xl bg-white px-7 py-4 text-sm font-extrabold text-[#123D2B] transition-all hover:-translate-y-1 hover:bg-[#E8F5E9]"
                        >
                            Get Started Today
                            <ArrowUpRight size={19} />
                        </Link>
                    </div>
                </div>
            </section>

            {/* Footer */}
            <footer className="bg-[#0D2F21] px-5 py-14 text-white sm:px-8 lg:px-12">
                <div className="mx-auto max-w-[1240px]">
                    <div className="grid gap-12 md:grid-cols-2 lg:grid-cols-4">
                        <div className="lg:col-span-2">
                            <div className="flex items-center gap-3">
                                <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-white/10 text-[#A5D6A7]">
                                    <Sprout size={27} />
                                </div>

                                <div>
                                    <p className="font-display text-xl font-extrabold">
                                        Krushi Saheli
                                    </p>
                                    <p className="mt-1 text-xs text-white/60">
                                        Growing Together. Empowering Agriculture.
                                    </p>
                                </div>
                            </div>

                            <p className="mt-6 max-w-md text-sm leading-7 text-white/60">
                                Connecting farmers with women seeking agricultural
                                employment to build stronger rural communities and
                                meaningful opportunities.
                            </p>
                        </div>

                        <div>
                            <h3 className="font-bold text-white">Explore</h3>
                            <div className="mt-5 flex flex-col gap-4 text-sm text-white/60">
                                <Link to="/">Home</Link>
                                <Link to="/jobs">Find Jobs</Link>
                                <Link to="/workers">Find Workers</Link>
                                <Link to="/about">About Us</Link>
                            </div>
                        </div>

                        <div>
                            <h3 className="font-bold text-white">Get Started</h3>
                            <div className="mt-5 flex flex-col gap-4 text-sm text-white/60">
                                <Link to="/login">Login</Link>
                                <Link to="/register">Create Account</Link>
                                <Link to="/register">Join as a Farmer</Link>
                                <Link to="/register">Join as a Worker</Link>
                            </div>
                        </div>
                    </div>

                    <div className="mt-12 flex flex-col justify-between gap-4 border-t border-white/10 pt-7 text-xs text-white/50 sm:flex-row">
                        <p>
                            © {new Date().getFullYear()} Krushi Saheli. All rights reserved.
                        </p>
                        <p>Growing Together. Empowering Agriculture.</p>
                    </div>
                </div>
            </footer>
        </div>
    )
}
