
import {
    createContext,
    useCallback,
    useContext,
    useEffect,
    useMemo,
    useState,
} from 'react'

import apiClient from '../services/api/apiClient'

const AuthContext = createContext(null)

const TOKEN_KEY = 'krushi_saheli_token'
const USER_KEY = 'krushi_saheli_user'

function getStoredUser() {
    try {
        const storedUser = localStorage.getItem(USER_KEY)
        return storedUser ? JSON.parse(storedUser) : null
    } catch {
        return null
    }
}

export function AuthProvider({ children }) {
    const [token, setToken] = useState(
        () => localStorage.getItem(TOKEN_KEY),
    )

    const [user, setUser] = useState(getStoredUser)
    const [loading, setLoading] = useState(true)

    // Verify and restore the existing login session.
    useEffect(() => {
        let active = true

        const restoreSession = async () => {
            const savedToken = localStorage.getItem(TOKEN_KEY)

            if (!savedToken) {
                if (active) {
                    setLoading(false)
                }
                return
            }

            try {
                const response = await apiClient.get('/auth/me')

                if (!active) return

                const currentUser = {
                    ...getStoredUser(),
                    email: response.data.email,
                    roles: response.data.roles,
                }

                setToken(savedToken)
                setUser(currentUser)
                localStorage.setItem(USER_KEY, JSON.stringify(currentUser))
            } catch {
                if (!active) return

                localStorage.removeItem(TOKEN_KEY)
                localStorage.removeItem(USER_KEY)

                setToken(null)
                setUser(null)
            } finally {
                if (active) {
                    setLoading(false)
                }
            }
        }

        restoreSession()

        return () => {
            active = false
        }
    }, [])

    // Authenticate an existing user.
    const login = useCallback(async (credentials) => {
        const response = await apiClient.post('/auth/login', credentials)

        const {
            accessToken,
            fullName,
            userId,
            email,
            roles,
        } = response.data

        const currentUser = {
            userId,
            fullName,
            email,
            roles,
        }

        localStorage.setItem(TOKEN_KEY, accessToken)
        localStorage.setItem(USER_KEY, JSON.stringify(currentUser))

        setToken(accessToken)
        setUser(currentUser)

        return currentUser
    }, [])

    // Register a new Farmer or Worker.
    const register = useCallback(async (registrationData) => {
        const response = await apiClient.post(
            '/auth/register',
            registrationData,
        )

        return response.data
    }, [])

    // Clear the current session.
    const logout = useCallback(() => {
        localStorage.removeItem(TOKEN_KEY)
        localStorage.removeItem(USER_KEY)

        setToken(null)
        setUser(null)
    }, [])

    const value = useMemo(
        () => ({
            user,
            token,
            loading,
            isAuthenticated: Boolean(token && user),
            login,
            register,
            logout,
        }),
        [user, token, loading, login, register, logout],
    )

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    )
}

export function useAuth() {
    const context = useContext(AuthContext)

    if (!context) {
        throw new Error(
            'useAuth must be used inside an AuthProvider',
        )
    }

    return context
}
