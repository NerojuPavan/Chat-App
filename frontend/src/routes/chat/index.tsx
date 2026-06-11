import { createFileRoute } from '@tanstack/react-router'

export const Route = createFileRoute('/chat/')({
  component: ChatIndexPage,
})

function ChatIndexPage() {
  return (
    <div className="flex h-[calc(100vh-12rem)] items-center justify-center rounded-lg border border-border border-dashed">
      <p className="text-muted-foreground">Select a conversation or start a new chat</p>
    </div>
  )
}
