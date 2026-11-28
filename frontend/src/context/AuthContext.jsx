import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api'
import { TOKEN_KEY, setUnauthorizedHandler } from '../api/client'
import { load, remove, save } from '../utils/storage'

const AuthCtx = createContext(null)
export const useAuth = () => useContext(AuthCtx)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [ready, setReady] = useState(!load(TOKEN_KEY))

  const clear = useCallback(() => {
    remove(TOKEN_KEY)
    setUser(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(clear)
    if (!load(TOKEN_KEY)) return
    authApi
      .me()
      .then(setUser)
      .catch(clear)
      .finally(() => setReady(true))
  }, [clear])

  const accept = (res) => {
    save(TOKEN_KEY, res.token)
    setUser(res.user)
    return res.user
  }
  const value = useMemo(
    () => ({
      user,
      ready,
      isAdmin: user?.role === 'ADMIN',
      login: async (body) => accept(await authApi.login(body)),
      register: async (body) => accept(await authApi.register(body)),
      logout: clear,
    }),
    [user, ready, clear],
  )
  return <AuthCtx.Provider value={value}>{children}</AuthCtx.Provider>
}
