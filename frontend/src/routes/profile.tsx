import { createFileRoute, redirect, useNavigate } from '@tanstack/react-router'
import { useEffect } from 'react'
import { Button } from '@/components/ui/button'
import { useAuthStore } from '@/stores/auth-store'

export const Route = createFileRoute('/profile')({
  beforeLoad: () => {
    const { isAuthenticated } = useAuthStore.getState()
    if (!isAuthenticated) {
      throw redirect({ to: '/login' })
    }
  },
  component: ProfilePage,
})

function ProfilePage() {
  const navigate = useNavigate()
  const user = useAuthStore((s) => s.user)
  const fetchUser = useAuthStore((s) => s.fetchUser)
  const logout = useAuthStore((s) => s.logout)
  const isLoading = useAuthStore((s) => s.isLoading)

  useEffect(() => {
    fetchUser()
  }, [fetchUser])

  async function handleLogout() {
    await logout()
    navigate({ to: '/login' })
  }

  if (isLoading && !user) {
    return <p className="py-12 text-center text-muted-foreground">Loading profile...</p>
  }

  if (!user) {
    return null
  }

  const memberSince = new Date(user.createdAt).toLocaleDateString()

  return (
    <div className="mx-auto flex max-w-lg flex-col gap-8 py-12">
      <div>
        <h1 className="text-3xl font-bold">Profile</h1>
        <p className="text-muted-foreground mt-2">Your account details</p>
      </div>

      <dl className="flex flex-col gap-4 rounded-lg border border-border p-6">
        <div>
          <dt className="text-muted-foreground text-sm">Name</dt>
          <dd className="text-lg font-medium">
            {user.firstName} {user.lastName}
          </dd>
        </div>
        <div>
          <dt className="text-muted-foreground text-sm">Email</dt>
          <dd className="text-lg font-medium">{user.email}</dd>
        </div>
        <div>
          <dt className="text-muted-foreground text-sm">Member since</dt>
          <dd className="text-lg font-medium">{memberSince}</dd>
        </div>
      </dl>

      <Button variant="destructive" onClick={handleLogout} className="w-fit">
        Logout
      </Button>
    </div>
  )
}
