
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'

import HomePage from './pages/public/HomePage'
import AboutPage from './pages/public/AboutPage'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'

import WorkerDashboard from './pages/worker/WorkerDashboard'
import WorkerProfile from './pages/worker/WorkerProfile'
import FindJobs from './pages/worker/FindJobs'
import MyApplications from './pages/worker/MyApplications'
import Attendance from './pages/worker/Attendance'
import PaymentHistory from './pages/worker/PaymentHistory'

import ManageApplicants from './pages/farmer/ManageApplicants'
import FarmerDashboard from './pages/farmer/FarmerDashboard'
import AttendanceManagement from './pages/farmer/AttendanceManagement'
import FarmerPayments from './pages/farmer/FarmerPayments'

import AdminDashboard from './pages/admin/AdminDashboard'
import UserManagement from './pages/admin/UserManagement'
import JobManagement from './pages/admin/JobManagement'
import ApplicationMonitoring from './pages/admin/ApplicationMonitoring'
import ReportsAnalytics from './pages/admin/ReportsAnalytics'
import ActivityLogs from './pages/admin/ActivityLogs'

import { AuthProvider, useAuth } from './context/AuthContext'

function ComingSoon({ title }) {
    return (
        <main className="flex min-h-screen flex-col items-center justify-center bg-[#F5FAF4] px-6 text-center">
            <h1 className="font-display text-4xl font-extrabold text-[#123D2B]">
                {title}
            </h1>

            <p className="mt-4 text-[#647267]">
                This section is currently under development.
            </p>

            <a
                href="/"
                className="mt-7 rounded-xl bg-[#238B45] px-6 py-3 font-bold text-white hover:bg-[#123D2B]"
            >
                Back to Home
            </a>
        </main>
    )
}

function ProtectedRoute({ children, allowedRoles }) {
    const { user, isAuthenticated, loading } = useAuth()

    if (loading) {
        return (
            <main className="flex min-h-screen items-center justify-center bg-[#F5FAF4]">
                <div className="text-center">
                    <div className="mx-auto h-10 w-10 animate-spin rounded-full border-4 border-[#DCEBDD] border-t-[#238B45]" />
                    <p className="mt-4 text-sm font-semibold text-[#526157]">
                        Loading your workspace...
                    </p>
                </div>
            </main>
        )
    }

    if (!isAuthenticated) {
        return <Navigate to="/login" replace />
    }

    const userRoles = user?.roles || []

    const hasPermission = allowedRoles.some((role) =>
        userRoles.includes(role) ||
        userRoles.includes(`ROLE_${role}`),
    )

    if (!hasPermission) {
        return <Navigate to="/" replace />
    }

    return children
}

function AppRoutes() {
    const { user, isAuthenticated, loading } = useAuth()

    const getDashboardPath = () => {
        const roles = user?.roles || []

        if (roles.includes('FARMER') || roles.includes('ROLE_FARMER')) {
            return '/farmer/dashboard'
        }

        if (roles.includes('WORKER') || roles.includes('ROLE_WORKER')) {
            return '/worker/dashboard'
        }

        if (roles.includes('ADMIN') || roles.includes('ROLE_ADMIN')) {
            return '/admin/dashboard'
        }

        return '/'
    }

    return (
        <Routes>
            <Route path="/" element={<HomePage />} />

            {/* Worker Job Marketplace */}
            <Route
                path="/jobs"
                element={
                    <ProtectedRoute allowedRoles={['WORKER']}>
                        <FindJobs />
                    </ProtectedRoute>
                }
            />

            {/* Worker Applications */}
            <Route
                path="/worker/applications"
                element={
                    <ProtectedRoute allowedRoles={['WORKER']}>
                        <MyApplications />
                    </ProtectedRoute>
                }
            />

            {/* Worker Attendance */}
            <Route
                path="/worker/attendance"
                element={
                    <ProtectedRoute allowedRoles={['WORKER']}>
                        <Attendance />
                    </ProtectedRoute>
                }
            />

            {/* Worker Payment History */}
            <Route
                path="/worker/payments"
                element={
                    <ProtectedRoute allowedRoles={['WORKER']}>
                        <PaymentHistory />
                    </ProtectedRoute>
                }
            />

            <Route
                path="/workers"
                element={<ComingSoon title="Find Workers" />}
            />

            <Route
                path="/how-it-works"
                element={<Navigate to="/#how-it-works" replace />}
            />

            <Route path="/about" element={<AboutPage />} />

            <Route
                path="/login"
                element={
                    loading
                        ? <ComingSoon title="Restoring your session..." />
                        : isAuthenticated
                            ? <Navigate to={getDashboardPath()} replace />
                            : <Login />
                }
            />

            <Route
                path="/register"
                element={
                    isAuthenticated
                        ? <Navigate to={getDashboardPath()} replace />
                        : <Register />
                }
            />

            {/* Worker Dashboard */}
            <Route
                path="/worker/dashboard"
                element={
                    <ProtectedRoute allowedRoles={['WORKER']}>
                        <WorkerDashboard />
                    </ProtectedRoute>
                }
            />

            {/* Farmer Applicant Management */}
            <Route
                path="/farmer/jobs/:jobId/applicants"
                element={
                    <ProtectedRoute allowedRoles={['FARMER']}>
                        <ManageApplicants />
                    </ProtectedRoute>
                }
            />

            {/* Farmer Attendance Management */}
            <Route
                path="/farmer/jobs/:jobId/attendance"
                element={
                    <ProtectedRoute allowedRoles={['FARMER']}>
                        <AttendanceManagement />
                    </ProtectedRoute>
                }
            />

            {/* Farmer Payment Management */}
            <Route
                path="/farmer/payments"
                element={
                    <ProtectedRoute allowedRoles={['FARMER']}>
                        <FarmerPayments />
                    </ProtectedRoute>
                }
            />

            {/* Worker Profile */}
            <Route
                path="/worker/profile"
                element={
                    <ProtectedRoute allowedRoles={['WORKER']}>
                        <WorkerProfile />
                    </ProtectedRoute>
                }
            />

            {/* Farmer Dashboard */}
            <Route
                path="/farmer/dashboard"
                element={
                    <ProtectedRoute allowedRoles={['FARMER']}>
                        <FarmerDashboard />
                    </ProtectedRoute>
                }
            />

            {/* Admin Dashboard */}
            <Route
                path="/admin/dashboard"
                element={
                    <ProtectedRoute allowedRoles={['ADMIN']}>
                        <AdminDashboard />
                    </ProtectedRoute>
                }
            />

            {/* Admin User Management */}
            <Route
                path="/admin/users"
                element={
                    <ProtectedRoute allowedRoles={['ADMIN']}>
                        <UserManagement />
                    </ProtectedRoute>
                }
            />

            {/* Admin Job Management */}
            <Route
                path="/admin/jobs"
                element={
                    <ProtectedRoute allowedRoles={['ADMIN']}>
                        <JobManagement />
                    </ProtectedRoute>
                }
            />

            {/* Admin Application Monitoring */}
            <Route
                path="/admin/applications"
                element={
                    <ProtectedRoute allowedRoles={['ADMIN']}>
                        <ApplicationMonitoring />
                    </ProtectedRoute>
                }
            />

            {/* Admin Reports & Analytics */}
            <Route
                path="/admin/reports"
                element={
                    <ProtectedRoute allowedRoles={['ADMIN']}>
                        <ReportsAnalytics />
                    </ProtectedRoute>
                }
            />

            {/* Admin Activity Logs */}
            <Route
                path="/admin/activity-logs"
                element={
                    <ProtectedRoute allowedRoles={['ADMIN']}>
                        <ActivityLogs />
                    </ProtectedRoute>
                }
            />

            <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
    )
}

export default function App() {
    return (
        <BrowserRouter>
            <AuthProvider>
                <AppRoutes />
            </AuthProvider>
        </BrowserRouter>
    )
}
