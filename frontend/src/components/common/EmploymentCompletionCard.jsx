
import {
    CheckCircle2,
    Clock3,
    ShieldCheck,
    LoaderCircle,
} from 'lucide-react'

function formatDateTime(date) {
    if (!date) return 'Awaiting confirmation'

    return new Date(date).toLocaleString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
        hour: 'numeric',
        minute: '2-digit',
    })
}

export default function EmploymentCompletionCard({
                                                     completion,
                                                     role,
                                                     onConfirm,
                                                     confirming = false,
                                                 }) {
    const farmerConfirmed = Boolean(completion?.farmerConfirmedAt)
    const workerConfirmed = Boolean(completion?.workerConfirmedAt)
    const completed = completion?.status === 'COMPLETED'

    const currentUserConfirmed =
        role === 'FARMER' ? farmerConfirmed : workerConfirmed

    const statusLabel = completed
        ? 'COMPLETED'
        : completion?.status || 'IN_PROGRESS'

    const statusStyle = completed
        ? 'bg-green-100 text-green-800'
        : 'bg-amber-100 text-amber-800'

    return (
        <section className="mt-5 rounded-2xl border border-[#DCE9DC] bg-[#F8FBF6] p-4 sm:p-5">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-2">
                    <ShieldCheck size={19} className="text-[#238B45]" />

                    <h4 className="font-bold text-[#183D2B]">
                        Employment Completion
                    </h4>
                </div>

                <span
                    className={`rounded-full px-3 py-1.5 text-xs font-bold ${statusStyle}`}
                >
                    {statusLabel.replaceAll('_', ' ')}
                </span>
            </div>

            <p className="mt-2 text-sm leading-6 text-[#647267]">
                Both the farmer and worker must confirm that the agricultural
                work has been completed.
            </p>

            <div className="mt-4 grid gap-3 sm:grid-cols-2">
                <div className="rounded-xl border border-[#E1EAE0] bg-white p-3">
                    <div className="flex items-center gap-2">
                        {farmerConfirmed ? (
                            <CheckCircle2 size={17} className="text-green-600" />
                        ) : (
                            <Clock3 size={17} className="text-amber-600" />
                        )}

                        <span className="text-sm font-bold text-[#26332B]">
                            Farmer
                        </span>
                    </div>

                    <p className="mt-2 text-xs text-[#718075]">
                        {farmerConfirmed
                            ? `Confirmed: ${formatDateTime(completion.farmerConfirmedAt)}`
                            : 'Confirmation pending'}
                    </p>
                </div>

                <div className="rounded-xl border border-[#E1EAE0] bg-white p-3">
                    <div className="flex items-center gap-2">
                        {workerConfirmed ? (
                            <CheckCircle2 size={17} className="text-green-600" />
                        ) : (
                            <Clock3 size={17} className="text-amber-600" />
                        )}

                        <span className="text-sm font-bold text-[#26332B]">
                            Worker
                        </span>
                    </div>

                    <p className="mt-2 text-xs text-[#718075]">
                        {workerConfirmed
                            ? `Confirmed: ${formatDateTime(completion.workerConfirmedAt)}`
                            : 'Confirmation pending'}
                    </p>
                </div>
            </div>

            {completed ? (
                <div className="mt-4 flex items-start gap-2 rounded-xl border border-green-200 bg-green-50 p-3 text-sm text-green-800">
                    <CheckCircle2 size={18} className="mt-0.5 shrink-0" />

                    <div>
                        <p className="font-bold">
                            Employment successfully completed
                        </p>

                        <p className="mt-1 text-xs">
                            Completed on: {formatDateTime(completion.completedAt)}
                        </p>
                    </div>
                </div>
            ) : currentUserConfirmed ? (
                <div className="mt-4 rounded-xl border border-[#DCE9DC] bg-white p-3 text-sm text-[#526157]">
                    Your confirmation has been recorded. Waiting for the
                    {role === 'FARMER' ? ' worker' : ' farmer'} to confirm.
                </div>
            ) : (
                <button
                    type="button"
                    onClick={() => onConfirm(completion?.applicationId)}
                    disabled={confirming}
                    className="mt-4 inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[#238B45] px-5 py-3 text-sm font-bold text-white transition hover:bg-[#123D2B] disabled:cursor-not-allowed disabled:opacity-60 sm:w-auto"
                >
                    {confirming ? (
                        <>
                            <LoaderCircle size={17} className="animate-spin" />
                            Confirming...
                        </>
                    ) : (
                        <>
                            <CheckCircle2 size={17} />
                            Confirm Work Completed
                        </>
                    )}
                </button>
            )}
        </section>
    )
}
