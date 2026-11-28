import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import useTitle from '../utils/useTitle'

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function AuthForm({ mode }) {
  const isLogin = mode === 'login'
  useTitle(isLogin ? 'Login' : 'Create account')
  const { user, login, register } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [busy, setBusy] = useState(false)
  const back = location.state?.from || '/'

  if (user) return <Navigate to={back} replace />

  const validate = () => {
    const e = {}
    if (!isLogin && form.name.trim().length < 2) e.name = 'Enter your name'
    if (!EMAIL_RE.test(form.email)) e.email = 'Enter a valid email'
    if (form.password.length < (isLogin ? 1 : 8)) e.password = isLogin ? 'Enter your password' : 'Use at least 8 characters'
    return e
  }
  const submit = async (ev) => {
    ev.preventDefault()
    const e = validate()
    setErrors(e)
    if (Object.keys(e).length) return
    setBusy(true)
    try {
      const u = isLogin
        ? await login({ email: form.email.trim(), password: form.password })
        : await register({ name: form.name.trim(), email: form.email.trim(), password: form.password })
      toast.success(`Welcome, ${u.name.split(' ')[0]}!`)
      navigate(back, { replace: true })
    } catch (err) {
      setErrors({ form: err.message, ...(err.errors || {}) })
    } finally {
      setBusy(false)
    }
  }
  const field = (name, label, type, autoComplete) => (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      <input id={name} type={type} autoComplete={autoComplete} value={form[name]} aria-invalid={!!errors[name]} onChange={(e) => setForm({ ...form, [name]: e.target.value })} />
      {errors[name] && <span className="err">{errors[name]}</span>}
    </div>
  )
  return (
    <div className="auth card pad">
      <h1>{isLogin ? 'Welcome back' : 'Create your account'}</h1>
      <form onSubmit={submit} noValidate>
        {!isLogin && field('name', 'Full name', 'text', 'name')}
        {field('email', 'Email', 'email', 'email')}
        {field('password', 'Password', 'password', isLogin ? 'current-password' : 'new-password')}
        {errors.form && <div className="alert" role="alert">{errors.form}</div>}
        <button className="btn btn-primary btn-block btn-lg" disabled={busy}>{busy ? 'Please wait…' : isLogin ? 'Log in' : 'Sign up'}</button>
      </form>
      <p className="switch">
        {isLogin ? <>New to ClickKart? <Link to="/register" state={location.state}>Create an account</Link></> : <>Already have an account? <Link to="/login" state={location.state}>Log in</Link></>}
      </p>
      {isLogin && <p className="muted small demo">Demo admin: admin@clickkart.dev / Admin@123 (local demo data only)</p>}
    </div>
  )
}

export const Login = () => <AuthForm mode="login" />
export const Register = () => <AuthForm mode="register" />
