
import { motion } from 'framer-motion'
import {
    ArrowRight,
    ArrowUpRight,
    ShieldCheck,
    Users,
    Sprout,
    CheckCircle2,
} from 'lucide-react'
import { Link } from 'react-router-dom'

const floatingStats = [
    {
        icon: Users,
        title: 'For Farmers',
        subtitle: 'Find skilled agricultural workers',
    },
    {
        icon: Sprout,
        title: 'For Women',
        subtitle: 'Discover flexible work opportunities',
    },
]

export default function HeroSection() {
    return (
        <section className="relative isolate overflow-hidden bg-[#F5FAF4]">
            {/* Decorative Background */}
            <div className="pointer-events-none absolute -right-32 -top-32 h-[500px] w-[500px] rounded-full bg-[#E8F5E9] opacity-70 blur-3xl" />
            <div className="pointer-events-none absolute -bottom-40 -left-32 h-[450px] w-[450px] rounded-full bg-[#E4F0DF] opacity-60 blur-3xl" />

            <div className="relative mx-auto grid min-h-[680px] max-w-[1440px] items-center gap-14 px-5 py-20 sm:px-8 lg:grid-cols-2 lg:px-12 lg:py-24">

                {/* Left Content */}
                <motion.div
                    initial={{ opacity: 0, y: 30 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ duration: 0.8, ease: 'easeOut' }}
                    className="relative z-10 max-w-2xl"
                >
                    <div className="mb-7 inline-flex items-center gap-2 rounded-full border border-[#D7E9D7] bg-white/80 px-4 py-2 shadow-sm">
                        <span className="flex h-2 w-2 rounded-full bg-[#4CAF50]" />
                        <span className="text-xs font-bold uppercase tracking-[0.15em] text-[#238B45]">
              Empowering Rural Agriculture
            </span>
                    </div>

                    <h1 className="font-display text-5xl font-extrabold leading-[1.12] tracking-tight text-[#123D2B] sm:text-6xl lg:text-[68px]">
                        Growing
                        <span className="block">
              Together,
            </span>
                        <span className="relative inline-block text-[#238B45]">
              Thriving Together.
              <svg
                  className="absolute -bottom-3 left-0 w-full"
                  viewBox="0 0 400 14"
                  fill="none"
                  aria-hidden="true"
              >
                <path
                    d="M3 10C100 1 260 1 397 8"
                    stroke="#A5D6A7"
                    strokeWidth="6"
                    strokeLinecap="round"
                />
              </svg>
            </span>
                    </h1>

                    <p className="mt-9 max-w-xl text-base leading-8 text-[#647267] sm:text-lg">
                        Connecting farmers with hardworking women to create meaningful
                        agricultural opportunities. Find trusted workers, discover
                        flexible jobs, and grow stronger communities together.
                    </p>

                    {/* CTA Buttons */}
                    <div className="mt-9 flex flex-col gap-4 sm:flex-row">
                        <Link
                            to="/workers"
                            className="group inline-flex items-center justify-center gap-3 rounded-xl bg-[#238B45] px-7 py-4 text-sm font-bold text-white shadow-xl shadow-[#238B45]/20 transition-all duration-300 hover:-translate-y-1 hover:bg-[#123D2B]"
                        >
                            Find Agricultural Workers
                            <ArrowUpRight
                                size={19}
                                className="transition-transform group-hover:translate-x-1 group-hover:-translate-y-1"
                            />
                        </Link>

                        <Link
                            to="/jobs"
                            className="group inline-flex items-center justify-center gap-3 rounded-xl border border-[#D5E4D5] bg-white px-7 py-4 text-sm font-bold text-[#123D2B] transition-all duration-300 hover:-translate-y-1 hover:border-[#238B45] hover:bg-[#F0F7F0]"
                        >
                            Find Jobs
                            <ArrowRight
                                size={18}
                                className="transition-transform group-hover:translate-x-1"
                            />
                        </Link>
                    </div>

                    {/* Trust Information */}
                    <div className="mt-10 flex flex-wrap items-center gap-x-7 gap-y-4">
                        <div className="flex items-center gap-2 text-sm font-semibold text-[#526157]">
                            <ShieldCheck size={19} className="text-[#238B45]" />
                            Trusted Connections
                        </div>

                        <div className="flex items-center gap-2 text-sm font-semibold text-[#526157]">
                            <CheckCircle2 size={19} className="text-[#238B45]" />
                            Transparent Opportunities
                        </div>
                    </div>
                </motion.div>

                {/* Right Image Composition */}
                <motion.div
                    initial={{ opacity: 0, scale: 0.94, x: 25 }}
                    animate={{ opacity: 1, scale: 1, x: 0 }}
                    transition={{ duration: 0.9, delay: 0.15 }}
                    className="relative mx-auto w-full max-w-[590px]"
                >
                    {/* Main Agricultural Image */}
                    <div className="relative overflow-hidden rounded-[32px] shadow-2xl shadow-[#123D2B]/15">
                        <img
                            src="https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=1200&q=85"
                            alt="Beautiful green agricultural fields"
                            className="h-[430px] w-full object-cover sm:h-[530px]"
                        />

                        <div className="absolute inset-0 bg-gradient-to-t from-[#123D2B]/55 via-transparent to-transparent" />

                        <div className="absolute bottom-7 left-7 right-7 text-white">
                            <p className="text-xs font-bold uppercase tracking-[0.2em] text-white/80">
                                Stronger Agricultural Communities
                            </p>
                            <h2 className="mt-2 max-w-sm font-display text-2xl font-bold leading-snug sm:text-3xl">
                                Better Opportunities. Brighter Futures.
                            </h2>
                        </div>
                    </div>

                    {/* Floating Information Cards */}
                    <div className="absolute -left-4 top-10 flex max-w-[235px] items-center gap-3 rounded-2xl border border-white/80 bg-white/95 p-4 shadow-xl shadow-[#123D2B]/10 backdrop-blur-md sm:-left-12 sm:p-5">
                        <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[#E8F5E9] text-[#238B45]">
                            <Users size={23} />
                        </div>
                        <div>
                            <p className="text-sm font-extrabold text-[#123D2B]">
                                Farmer Friendly
                            </p>
                            <p className="mt-1 text-xs leading-5 text-[#718073]">
                                Connect with workers
                            </p>
                        </div>
                    </div>

                    <div className="absolute -bottom-7 -right-2 flex max-w-[245px] items-center gap-3 rounded-2xl border border-white/80 bg-white/95 p-4 shadow-xl shadow-[#123D2B]/10 backdrop-blur-md sm:-right-10 sm:p-5">
                        <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[#FFF3D9] text-[#B78328]">
                            <Sprout size={23} />
                        </div>
                        <div>
                            <p className="text-sm font-extrabold text-[#123D2B]">
                                Women Empowerment
                            </p>
                            <p className="mt-1 text-xs leading-5 text-[#718073]">
                                Opportunities to grow
                            </p>
                        </div>
                    </div>
                </motion.div>
            </div>
        </section>
    )
}
