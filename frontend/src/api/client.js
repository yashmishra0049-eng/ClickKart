import { load, remove } from '../utils/storage'

export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
export const TOKEN_KEY = 'ck_token'

let onUnauthorized = () => {}
export const setUnauthorizedHandler = (fn) => {
  onUnauthorized = fn
}

export class ApiError extends Error {
  constructor(message, status, errors) {
    super(message)
    this.status = status
    this.errors = errors
  }
}

export async function api(path, { method = 'GET', body, params } = {}) {
  const url = new URL(API_URL + path, window.location.origin)
  if (params) {
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '' && v !== false) url.searchParams.set(k, v)
    })
  }
  const headers = {}
  const token = load(TOKEN_KEY)
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  let res
  try {
    res = await fetch(url, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined })
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running?', 0)
  }
  if (res.status === 204) return null
  let data = null
  try {
    data = await res.json()
  } catch {
    /* empty body */
  }
  if (!res.ok) {
    if (res.status === 401 && token) {
      remove(TOKEN_KEY)
      onUnauthorized()
    }
    throw new ApiError(data?.message || `Request failed (${res.status})`, res.status, data?.errors)
  }
  return data
}
