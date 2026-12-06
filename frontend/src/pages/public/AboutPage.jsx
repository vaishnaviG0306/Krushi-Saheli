
import { motion } from 'framer-motion'
import {
    Sprout,
    HeartHandshake,
    Users,
    ShieldCheck,
    Target,
    Eye,
    ArrowUpRight,
    CheckCircle2,
} from 'lucide-react'
import { Link } from 'react-router-dom'
import Navbar from '../../components/layout/Navbar'

const values = [
    {
        icon: HeartHandshake,
        title: 'Empowerment',
        description:
            'Creating meaningful opportunities for women to participate in agricultural work and strengthen their livelihoods.',
    },
    {
        icon: ShieldCheck,
        title: 'Trust and Transparency',
        description:
            'Encouraging clear communication, reliable profiles, and transparent employment connections.',
    },
    {
        icon: Users,
        title: 'Community',
        description:
            'Building stronger relationships between farmers and workers through accessible digital connections.',
    },
]

export default function AboutPage() {
    return (
        <main className="min-h-screen bg-[#F5FAF4]">
            <Navbar />

            {/* Hero */}
            <section className="relative overflow-hidden bg-[#123D2B] px-5 py-24 text-white sm:px-8 lg:px-12 lg:py-32">
                <div className="pointer-events-none absolute -right-32 -top-40 h-[450px] w-[450px] rounded-full bg-[#238B45]/30 blur-3xl" />

                <div className="relative mx-auto grid max-w-[1280px] items-center gap-14 lg:grid-cols-2">
                    <motion.div
                        initial={{ opacity: 0, y: 25 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ duration: 0.7 }}
                    >
                        <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-white/20 bg-white/10 px-4 py-2">
                            <Sprout size={16} className="text-[#A5D6A7]" />
                            <span className="text-xs font-bold uppercase tracking-[0.16em] text-[#C8E6C9]">
                About Krushi Saheli
              </span>
                        </div>

                        <h1 className="font-display text-4xl font-extrabold leading-tight sm:text-5xl lg:text-6xl">
                            Connecting People.
                            <span className="block text-[#A5D6A7]">
                Growing Possibilities.
              </span>
                        </h1>

                        <p className="mt-7 max-w-xl text-base leading-8 text-white/75 sm:text-lg">
                            We are building a digital platform that connects farmers
                            seeking agricultural workers with women looking for flexible
                            employment opportunities.
                        </p>

                        <Link
                            to="/register"
                            className="mt-9 inline-flex items-center gap-3 rounded-xl bg-white px-7 py-4 text-sm font-extrabold text-[#123D2B] transition-all hover:-translate-y-1 hover:bg-[#E8F5E9]"
                        >
                            Become Part of Our Community
                            <ArrowUpRight size={19} />
                        </Link>
                    </motion.div>

                    <motion.div
                        initial={{ opacity: 0, scale: 0.95 }}
                        animate={{ opacity: 1, scale: 1 }}
                        transition={{ duration: 0.8, delay: 0.15 }}
                        className="relative"
                    >
                        <img
                            src="https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=1200&q=85"
                            alt="Expansive green agricultural fields"
                            className="h-[350px] w-full rounded-[30px] object-cover shadow-2xl sm:h-[460px]"
                        />

                        <div className="absolute -bottom-6 left-5 right-5 rounded-2xl border border-white/80 bg-white p-5 shadow-xl sm:left-10 sm:right-10">
                            <div className="flex items-center gap-4">
                                <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-[#E8F5E9] text-[#238B45]">
                                    <Sprout size={25} />
                                </div>
                                <div>
                                    <p className="font-display font-extrabold text-[#123D2B]">
                                        Growing Together
                                    </p>
                                    <p className="mt-1 text-sm text-[#718073]">
                                        Empowering Agriculture
                                    </p>
                                </div>
                            </div>
                        </div>
                    </motion.div>
                </div>
            </section>

            {/* Our Story */}
            <section className="section-padding bg-white px-5 sm:px-8 lg:px-12">
                <div className="mx-auto grid max-w-[1240px] items-center gap-14 lg:grid-cols-2">
                    <div>
                        <p className="mb-3 text-xs font-extrabold uppercase tracking-[0.2em] text-[#238B45]">
                            Our Story
                        </p>

                        <h2 className="font-display text-3xl font-extrabold leading-tight text-[#123D2B] sm:text-4xl">
                            Making Agricultural Employment More Accessible
                        </h2>

                        <p className="mt-6 text-base leading-8 text-[#718073]">
                            Agriculture depends on people, skills, and strong working
                            relationships. However, connecting farmers who need workers
                            with women seeking agricultural employment can be difficult.
                        </p>

                        <p className="mt-5 text-base leading-8 text-[#718073]">
                            Krushi Saheli aims to bridge this gap through a dedicated
                            digital platform where farmers can publish work opportunities
                            and women can discover jobs, create profiles, and connect
                            with potential employers.
                        </p>

                        <p className="mt-5 text-base leading-8 text-[#718073]">
                            Our goal is to make these connections simpler, more organized,
                            and accessible to agricultural communities.
                        </p>
                    </div>

                    <div className="relative">
                        <img
                            src="https://images.unsplash.com/photo-1499529112087-3cb3b73cec95?auto=format&fit=crop&w=1100&q=85"
                            alt="Agricultural landscape surrounded by greenery"
                            className="h-[380px] w-full rounded-[30px] object-cover shadow-xl sm:h-[460px]"
                        />
                    </div>
                </div>
            </section>

            {/* Mission and Vision */}
            <section className="section-padding px-5 sm:px-8 lg:px-12">
                <div className="mx-auto max-w-[1240px]">
                    <div className="mx-auto mb-14 max-w-2xl text-center">
                        <p className="mb-3 text-xs font-extrabold uppercase tracking-[0.2em] text-[#238B45]">
                            Our Direction
                        </p>
                        <h2 className="font-display text-3xl font-extrabold text-[#123D2B] sm:text-4xl">
                            Mission and Vision
                        </h2>
                    </div>

                    <div className="grid gap-7 md:grid-cols-2">
                        <motion.article
                            whileInView={{ opacity: 1, y: 0 }}
                            initial={{ opacity: 0, y: 25 }}
                            viewport={{ once: true }}
                            className="rounded-3xl bg-[#123D2B] p-9 text-white sm:p-11"
                        >
                            <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-white/10 text-[#A5D6A7]">
                                <Target size={29} />
                            </div>

                            <h3 className="mt-7 font-display text-2xl font-extrabold">
                                Our Mission
                            </h3>

                            <p className="mt-5 text-sm leading-8 text-white/75 sm:text-base">
                                To connect farmers and women workers through an accessible
                                platform that simplifies agricultural job discovery,
                                recruitment, and employment management.
                            </p>
                        </motion.article>

                        <motion.article
                            whileInView={{ opacity: 1, y: 0 }}
                            initial={{ opacity: 0, y: 25 }}
                            viewport={{ once: true }}
                            transition={{ delay: 0.12 }}
                            className="rounded-3xl border border-[#DCEBDD] bg-white p-9 sm:p-11"
                        >
                            <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                <Eye size={29} />
                            </div>

                            <h3 className="mt-7 font-display text-2xl font-extrabold text-[#123D2B]">
                                Our Vision
                            </h3>

                            <p className="mt-5 text-sm leading-8 text-[#718073] sm:text-base">
                                To contribute to an inclusive agricultural ecosystem where
                                women have greater access to employment and farmers can
                                build dependable working relationships.
                            </p>
                        </motion.article>
                    </div>
                </div>
            </section>

            {/* Core Values */}
            <section className="section-padding bg-white px-5 sm:px-8 lg:px-12">
                <div className="mx-auto max-w-[1240px]">
                    <div className="mx-auto mb-14 max-w-2xl text-center">
                        <p className="mb-3 text-xs font-extrabold uppercase tracking-[0.2em] text-[#238B45]">
                            What Guides Us
                        </p>

                        <h2 className="font-display text-3xl font-extrabold text-[#123D2B] sm:text-4xl">
                            Values Behind Our Purpose
                        </h2>

                        <p className="mt-5 text-base leading-8 text-[#718073]">
                            We believe meaningful agricultural connections begin with
                            people, opportunity, and trust.
                        </p>
                    </div>

                    <div className="grid gap-7 md:grid-cols-3">
                        {values.map((value, index) => {
                            const Icon = value.icon

                            return (
                                <motion.article
                                    key={value.title}
                                    initial={{ opacity: 0, y: 25 }}
                                    whileInView={{ opacity: 1, y: 0 }}
                                    viewport={{ once: true }}
                                    transition={{ duration: 0.5, delay: index * 0.12 }}
                                    className="rounded-3xl border border-[#E8EFE7] bg-[#FDFEFC] p-8 transition-all duration-300 hover:-translate-y-2 hover:shadow-xl hover:shadow-[#123D2B]/5"
                                >
                                    <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E8F5E9] text-[#238B45]">
                                        <Icon size={27} />
                                    </div>

                                    <h3 className="mt-7 font-display text-xl font-extrabold text-[#123D2B]">
                                        {value.title}
                                    </h3>

                                    <p className="mt-4 text-sm leading-7 text-[#718073]">
                                        {value.description}
                                    </p>
                                </motion.article>
                            )
                        })}
                    </div>
                </div>
            </section>

            {/* Closing CTA */}
            <section className="px-5 py-20 sm:px-8 lg:px-12">
                <div className="mx-auto max-w-[1240px] rounded-[32px] bg-[#E8F5E9] px-7 py-16 text-center sm:px-14">
                    <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-white text-[#238B45] shadow-sm">
                        <CheckCircle2 size={31} />
                    </div>

                    <h2 className="mx-auto mt-7 max-w-2xl font-display text-3xl font-extrabold leading-tight text-[#123D2B] sm:text-4xl">
                        Let's Build Stronger Agricultural Communities
                    </h2>

                    <p className="mx-auto mt-5 max-w-xl text-base leading-8 text-[#647267]">
                        Be part of a platform that brings farmers and women workers
                        closer to meaningful opportunities.
                    </p>

                    <Link
                        to="/register"
                        className="mt-8 inline-flex items-center gap-3 rounded-xl bg-[#238B45] px-7 py-4 text-sm font-bold text-white transition-all hover:-translate-y-1 hover:bg-[#123D2B]"
                    >
                        Get Started
                        <ArrowUpRight size={18} />
                    </Link>
                </div>
            </section>

            {/* Footer */}
            <footer className="bg-[#0D2F21] px-5 py-10 text-center text-white sm:px-8">
                <p className="font-display text-xl font-extrabold">
                    Krushi Saheli
                </p>
                <p className="mt-2 text-sm text-white/60">
                    Growing Together. Empowering Agriculture.
                </p>
                <p className="mt-6 text-xs text-white/40">
                    © {new Date().getFullYear()} Krushi Saheli. All rights reserved.
                </p>
            </footer>
        </main>
    )
}
