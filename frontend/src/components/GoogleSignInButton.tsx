import { GoogleLogin, type CredentialResponse } from '@react-oauth/google'
import { useNavigate } from '@tanstack/react-router'
import { ApiError } from '@/lib/api'
import { useAuthStore } from '@/stores/auth-store'
import { useState } from 'react'

export function GoogleSignInButton() {
  const navigate = useNavigate()
  const loginWithGoogle = useAuthStore((s) => s.loginWithGoogle)
  const [error, setError] = useState('')

  const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID

  if (!clientId) {
    return (
      <p className="text-muted-foreground text-center text-sm">
        Set VITE_GOOGLE_CLIENT_ID to enable Google Sign-In
      </p>
    )
  }

  async function handleSuccess(response: CredentialResponse) {
    if (!response.credential) return
    setError('')
    try {
      await loginWithGoogle(response.credential)
      navigate({ to: '/' })
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Google sign-in failed')
    }
  }

  return (
    <div className="flex flex-col items-center gap-2">
      <GoogleLogin onSuccess={handleSuccess} onError={() => setError('Google sign-in failed')} />
      {error && <p className="text-destructive text-sm">{error}</p>}
    </div>
  )
}
