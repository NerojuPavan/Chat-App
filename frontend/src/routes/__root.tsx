import { createRootRoute, Link, Outlet, useNavigate } from '@tanstack/react-router'
import { TanStackRouterDevtools } from '@tanstack/react-router-devtools'
import { Button } from '@/components/ui/button'
import { useAuthStore } from '@/stores/auth-store'

export const Route = createRootRoute({
  component: RootLayout,
})

function RootLayout() {
  const navigate = useNavigate()
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)
  const logout = useAuthStore((s) => s.logout)

  async function handleLogout() {
    await logout()
    navigate({ to: '/login' })
  }

  return (
    <div className="min-h-screen bg-background text-foreground">
      <header className="border-b border-border">
        <nav className="container mx-auto flex items-center gap-6 p-4">
          <Link
            to="/"
            className="text-lg font-semibold hover:text-primary transition-colors [&.active]:text-primary"
          >
            Home
          </Link>

          {isAuthenticated ? (
            <>
              <Link
                to="/chat"
                className="text-lg font-semibold hover:text-primary transition-colors [&.active]:text-primary"
              >
                Chat
              </Link>
              <Link
                to="/profile"
                className="text-lg font-semibold hover:text-primary transition-colors [&.active]:text-primary"
              >
                Profile
              </Link>
              <Button variant="outline" size="sm" onClick={handleLogout} className="ml-auto">
                Logout
              </Button>
            </>
          ) : (
            <>
              <Link
                to="/login"
                className="text-lg font-semibold hover:text-primary transition-colors [&.active]:text-primary"
              >
                Login
              </Link>
              <Link
                to="/register"
                className="text-lg font-semibold hover:text-primary transition-colors [&.active]:text-primary"
              >
                Register
              </Link>
            </>
          )}
        </nav>
      </header>
      <main className="container mx-auto p-4">
        <Outlet />
      </main>
      <TanStackRouterDevtools />
    </div>
  )
}
