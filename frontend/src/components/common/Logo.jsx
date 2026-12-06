
import { Sprout } from 'lucide-react'

export default function Logo({
                                 light = false,
                                 compact = false,
                                 className = '',
                             }) {
    return (
        <a
            href="/"
            aria-label="Krushi Saheli home"
            className={`inline-flex items-center gap-3 group ${className}`}
        >
            <div
                className={`flex items-center justify-center rounded-2xl transition-transform duration-300 group-hover:scale-105 ${
                    light
                        ? 'bg-white/15 text-white'
                        : 'bg-[#E8F5E9] text-[#238B45]'
                } ${compact ? 'w-10 h-10' : 'w-12 h-12'}`}
            >
                <Sprout size={compact ? 23 : 28} strokeWidth={2.2} />
            </div>

            <div className="flex flex-col">
        <span
            className={`font-display font-extrabold tracking-tight ${
                light ? 'text-white' : 'text-[#123D2B]'
            } ${compact ? 'text-lg' : 'text-xl'}`}
        >
          Krushi Saheli
        </span>

                {!compact && (
                    <span
                        className={`text-xs font-semibold tracking-wide ${
                            light ? 'text-white/70' : 'text-[#718073]'
                        }`}
                    >
            Growing Together. Empowering Agriculture.
          </span>
                )}
            </div>
        </a>
    )
}
