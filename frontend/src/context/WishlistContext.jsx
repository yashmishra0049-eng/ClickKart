import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { wishlistApi } from '../api'
import { useAuth } from './AuthContext'
import { useToast } from './ToastContext'

const Ctx = createContext(null)
export const useWishlist = () => useContext(Ctx)

export function WishlistProvider({ children }) {
  const { user } = useAuth()
  const toast = useToast()
  const [items, setItems] = useState([])

  useEffect(() => {
    if (!user) {
      setItems([])
      return
    }
    wishlistApi.get().then(setItems).catch(() => {})
  }, [user])

  const has = useCallback((id) => items.some((p) => p.id === id), [items])

  const toggle = useCallback(
    async (product) => {
      if (!user) return toast.info('Please log in to use your wishlist')
      try {
        const next = has(product.id) ? await wishlistApi.remove(product.id) : await wishlistApi.add(product.id)
        setItems(next)
      } catch (e) {
        toast.error(e.message)
      }
    },
    [user, has, toast],
  )

  const value = useMemo(() => ({ items, has, toggle }), [items, has, toggle])
  return <Ctx.Provider value={value}>{children}</Ctx.Provider>
}
