import { createFileRoute, redirect } from '@tanstack/react-router'
import { useEffect } from 'react'
import { ChatWindow } from '@/components/chat/ChatWindow'
import { useAuthStore } from '@/stores/auth-store'
import { useChatStore } from '@/stores/chat-store'

export const Route = createFileRoute('/chat/$conversationId')({
  beforeLoad: () => {
    const { isAuthenticated } = useAuthStore.getState()
    if (!isAuthenticated) {
      throw redirect({ to: '/login' })
    }
  },
  component: ConversationPage,
})

function ConversationPage() {
  const { conversationId } = Route.useParams()
  const id = Number(conversationId)

  const conversations = useChatStore((s) => s.conversations)
  const messages = useChatStore((s) => s.messages)
  const presence = useChatStore((s) => s.presence)
  const setActiveConversation = useChatStore((s) => s.setActiveConversation)
  const sendMessage = useChatStore((s) => s.sendMessage)

  const conversation = conversations.find((c) => c.id === id)

  useEffect(() => {
    setActiveConversation(id)
    return () => setActiveConversation(null)
  }, [id, setActiveConversation])

  if (!conversation) {
    return (
      <div className="flex h-[calc(100vh-12rem)] items-center justify-center rounded-lg border border-border">
        <p className="text-muted-foreground">Loading conversation...</p>
      </div>
    )
  }

  return (
    <ChatWindow
      conversation={conversation}
      messages={messages[id] ?? []}
      presence={presence}
      onSend={(content) => sendMessage(id, content)}
    />
  )
}
