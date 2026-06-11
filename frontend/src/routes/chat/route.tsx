import { createFileRoute, Outlet, redirect, useNavigate } from '@tanstack/react-router'
import { useEffect, useState } from 'react'
import { Button } from '@/components/ui/button'
import { ConversationList } from '@/components/chat/ConversationList'
import { NewChatDialog } from '@/components/chat/NewChatDialog'
import { useAuthStore } from '@/stores/auth-store'
import { useChatStore } from '@/stores/chat-store'

export const Route = createFileRoute('/chat')({
  beforeLoad: () => {
    const { isAuthenticated } = useAuthStore.getState()
    if (!isAuthenticated) {
      throw redirect({ to: '/login' })
    }
  },
  component: ChatLayout,
})

function ChatLayout() {
  const navigate = useNavigate()
  const [showNewChat, setShowNewChat] = useState(false)
  const conversations = useChatStore((s) => s.conversations)
  const presence = useChatStore((s) => s.presence)
  const activeConversationId = useChatStore((s) => s.activeConversationId)
  const loadConversations = useChatStore((s) => s.loadConversations)
  const initWebSocket = useChatStore((s) => s.initWebSocket)
  const destroyWebSocket = useChatStore((s) => s.destroyWebSocket)

  useEffect(() => {
    initWebSocket()
    void loadConversations()
    return () => destroyWebSocket()
  }, [initWebSocket, loadConversations, destroyWebSocket])

  return (
    <div className="grid gap-4 lg:grid-cols-[320px_1fr]">
      <div className="rounded-lg border border-border p-4">
        <div className="mb-4 flex items-center justify-between">
          <h1 className="text-xl font-bold">Messages</h1>
          <Button size="sm" onClick={() => setShowNewChat(true)}>
            New
          </Button>
        </div>
        <ConversationList
          conversations={conversations}
          presence={presence}
          activeId={activeConversationId ?? undefined}
        />
      </div>
      <Outlet />
      {showNewChat && (
        <NewChatDialog
          onCreated={(id) => {
            void loadConversations()
            navigate({ to: '/chat/$conversationId', params: { conversationId: String(id) } })
          }}
          onClose={() => setShowNewChat(false)}
        />
      )}
    </div>
  )
}
