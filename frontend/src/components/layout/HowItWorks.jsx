
import { motion } from 'framer-motion'
import {
    ClipboardList,
    Search,
    Handshake,
    ArrowRight,
    Sprout,
} from 'lucide-react'

const steps = [
    {
        number: '01',
        icon: ClipboardList,
        title: 'Post or Create a Profile',
        description:
            'Farmers share their agricultural work requirements, while women create profiles highlighting their skills and availability.',
        color: 'bg-[#E8F5E9]',
    },
    {
        number: '02',
        icon: Search,
        title: 'Discover the Right Match',
        description:
            'Farmers discover suitable workers, and women explore agricultural job opportunities that match their preferences.',
        color: 'bg-[#FFF3D9]',
    },
    {
        number: '03',
        icon: Handshake,
        title: 'Connect and Grow Together',
        description:
            'Farmers connect with workers, manage employment, and build stronger agricultural communities through trusted connections.',
        color: 'bg-[#EAF0FF]',
    },
]

export default function HowItWorks() {
    return (
        <section
            id="how-it-works"
            className="relative overflow-hidden bg-white px-5 py-24 sm:px-8 lg:px-12"
        >
            <div className="pointer-events-none absolute -right-32 top-10 h-80 w-80 rounded-full bg-[#E8F5E9]/70 blur-3xl" />

            <div className="relative mx-auto max-w-[1280px]">
                <motion.div
                    initial={{ opacity: 0, y: 25 }}
                    whileInView={{ opacity: 1, y: 0 }}
                    viewport={{ once: true, amount: 0.3 }}
                    transition={{ duration: 0.6 }}
                    className="mx-auto max-w-2xl text-center"
                >
                    <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-[#DCEBDD] bg-[#F5FAF4] px-4 py-2">
                        <Sprout size={16} className="text-[#238B45]" />
                        <span className="text-xs font-bold uppercase tracking-[0.16em] text-[#238B45]">
              Simple Process
            </span>
                    </div>

                    <h2 className="font-display text-3xl font-extrabold leading-tight tracking-tight text-[#123D2B] sm:text-4xl lg:text-5xl">
                        Opportunities Begin
                        <span className="block text-[#238B45]">
              With One Connection
            </span>
                    </h2>

                    <p className="mt-5 text-base leading-8 text-[#718073] sm:text-lg">
                        We make agricultural employment simpler by bringing farmers and
                        women workers together through one accessible platform.
                    </p>
                </motion.div>

                <div className="mt-16 grid gap-7 md:grid-cols-3">
                    {steps.map((step, index) => {
                        const Icon = step.icon

                        return (
                            <motion.article
                                key={step.number}
                                initial={{ opacity: 0, y: 30 }}
                                whileInView={{ opacity: 1, y: 0 }}
                                viewport={{ once: true, amount: 0.2 }}
                                transition={{
                                    duration: 0.55,
                                    delay: index * 0.12,
                                }}
                                className="group relative rounded-3xl border border-[#E8EFE7] bg-[#FDFEFC] p-8 transition-all duration-300 hover:-translate-y-2 hover:border-[#B9D9BD] hover:shadow-xl hover:shadow-[#123D2B]/5"
                            >
                                <div className="flex items-center justify-between">
                                    <div
                                        className={`flex h-16 w-16 items-center justify-center rounded-2xl ${step.color} text-[#238B45] transition-transform duration-300 group-hover:scale-110`}
                                    >
                                        <Icon size={29} strokeWidth={1.8} />
                                    </div>

                                    <span className="font-display text-4xl font-extrabold text-[#E5EEE5]">
                    {step.number}
                  </span>
                                </div>

                                <h3 className="mt-8 font-display text-xl font-extrabold text-[#123D2B]">
                                    {step.title}
                                </h3>

                                <p className="mt-4 text-sm leading-7 text-[#718073]">
                                    {step.description}
                                </p>

                                <div className="mt-7 flex items-center gap-2 text-sm font-bold text-[#238B45]">
                                    Step {index + 1}
                                    <ArrowRight
                                        size={16}
                                        className="transition-transform duration-300 group-hover:translate-x-1"
                                    />
                                </div>
                            </motion.article>
                        )
                    })}
                </div>

                <div className="mt-12 flex justify-center">
                    <div className="inline-flex items-center gap-3 rounded-2xl border border-[#DCEBDD] bg-[#F5FAF4] px-6 py-4">
                        <Sprout size={22} className="text-[#238B45]" />
                        <p className="text-sm font-semibold text-[#526157]">
                            Connecting people. Strengthening agriculture. Creating opportunities.
                        </p>
                    </div>
                </div>
            </div>
        </section>
    )
}
