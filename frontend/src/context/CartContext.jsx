import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'
import { cartApi } from '../api'
import { load, remove, save } from '../utils/storage'
import { FREE_SHIPPING_AT, SHIPPING_FEE } from '../utils/format'
import { useAuth } from './AuthContext'
import { useToast } from './ToastContext'

const GUEST_KEY = 'ck_guest_cart'
const CartCtx = createContext(null)
export const useCart = () => useContext(CartCtx)

const EMPTY = { items: [], totalItems: 0, subtotal: 0, shippingFee: 0, total: 0 }

function summarize(items) {
  const lines = items.map((i) => ({ ...i, lineTotal: i.product.price * i.quantity }))
  const subtotal = lines.reduce((s, i) => s + i.lineTotal, 0)
  const shippingFee = lines.length === 0 || subtotal >= FREE_SHIPPING_AT ? 0 : SHIPPING_FEE
  return {
    items: lines,
    totalItems: lines.reduce((s, i) => s + i.quantity, 0),
    subtotal,
    shippingFee,
    total: subtotal + shippingFee,
  }
}

export function CartProvider({ children }) {
  const { user, ready } = useAuth()
  const toast = useToast()
  const [guestItems, setGuestItems] = useState(() => load(GUEST_KEY, []))
  const [serverCart, setServerCart] = useState(EMPTY)
  const mergedFor = useRef(null)

  useEffect(() => { save(GUEST_KEY, guestItems) }, [guestItems])

  // load server cart on login (merging any guest items), reset on logout
  useEffect(() => {
    if (!ready) return
    if (!user) {
      mergedFor.current = null
      setServerCart(EMPTY)
      return
    }
    if (mergedFor.current === user.id) return
    mergedFor.current = user.id
    ;(async () => {
      try {
        const guest = load(GUEST_KEY, [])
        for (const g of guest) {
          try {
            await cartApi.add(g.product.id, g.quantity)
          } catch {
            /* skip items that are out of stock / removed */
          }
        }
        if (guest.length) {
          setGuestItems([])
          remove(GUEST_KEY)
        }
        setServerCart(await cartApi.get())
      } catch (e) {
        toast.error(e.message)
      }
    })()
  }, [user, ready, toast])

  const cart = user ? serverCart : summarize(guestItems)

  const guestSet = (product, quantity) =>
    setGuestItems((items) => {
      const rest = items.filter((i) => i.product.id !== product.id)
      return quantity > 0 ? [...rest, { product, quantity }].sort((a, b) => a.product.id - b.product.id) : rest
    })

  const qtyOf = useCallback((id) => cart.items.find((i) => i.product.id === id)?.quantity || 0, [cart])

  const add = useCallback(
    async (product, quantity = 1) => {
      const current = qtyOf(product.id)
      if (current + quantity > product.stock) {
        toast.error(product.stock <= 0 ? 'Out of stock' : `Only ${product.stock} available`)
        return false
      }
      try {
        if (user) setServerCart(await cartApi.add(product.id, quantity))
        else guestSet(product, current + quantity)
        toast.success('Added to cart')
        return true
      } catch (e) {
        toast.error(e.message)
        return false
      }
    },
    [user, qtyOf, toast],
  )

  const setQty = useCallback(
    async (product, quantity) => {
      if (quantity > product.stock) return toast.error(`Only ${product.stock} available`)
      try {
        if (user) setServerCart(await cartApi.set(product.id, quantity))
        else guestSet(product, quantity)
      } catch (e) {
        toast.error(e.message)
      }
    },
    [user, toast],
  )

  const removeItem = useCallback((product) => setQty(product, 0), [setQty])

  const refresh = useCallback(async () => {
    if (user) setServerCart(await cartApi.get())
  }, [user])

  const value = useMemo(
    () => ({ cart, add, setQty, removeItem, refresh, qtyOf }),
    [cart, add, setQty, removeItem, refresh, qtyOf],
  )
  return <CartCtx.Provider value={value}>{children}</CartCtx.Provider>
}
