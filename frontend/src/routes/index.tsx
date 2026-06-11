import { createFileRoute, Link } from '@tanstack/react-router'
import { Button } from '@/components/ui/button'
import { useAuthStore } from '@/stores/auth-store'

export const Route = createFileRoute('/')({
  component: HomePage,
})

function HomePage() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)
  const user = useAuthStore((s) => s.user)

  return (
    <div className="flex flex-col items-center justify-center gap-8 py-12">
      {isAuthenticated && user ? (
        <>
          <h1 className="text-4xl font-bold">Welcome, {user.firstName}!</h1>
          <p className="text-muted-foreground text-lg">
            You are signed in as {user.email}
          </p>
          <div className="flex gap-4">
            <Button asChild>
              <Link to="/chat">Go to Chat</Link>
            </Button>
            <Button variant="outline" asChild>
              <Link to="/profile">View Profile</Link>
            </Button>
          </div>
        </>
      ) : (
        <>
          <h1 className="text-4xl font-bold">Welcome</h1>
          <p className="text-muted-foreground text-lg">
            Sign in or create an account to get started
          </p>
          <div className="flex gap-4">
            <Button asChild>
              <Link to="/login">Login</Link>
            </Button>
            <Button variant="outline" asChild>
              <Link to="/register">Register</Link>
            </Button>
          </div>
        </>
      )}
    </div>
  )
}
