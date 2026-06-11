import { useEffect, useRef } from 'react'
import type { Conversation, Message } from '@/lib/chat-api'
import { MessageBubble } from '@/components/chat/MessageBubble'
import { MessageInput } from '@/components/chat/MessageInput'
import { OnlineIndicator } from '@/components/chat/OnlineIndicator'
import { useAuthStore } from '@/stores/auth-store'

interface ChatWindowProps {
  conversation: Conversation
  messages: Message[]
  presence: Record<number, boolean>
  onSend: (content: string) => Promise<void>
}

export function ChatWindow({ conversation, messages, presence, onSend }: ChatWindowProps) {
  const currentUser = useAuthStore((s) => s.user)
  const bottomRef = useRef<HTMLDivElement>(null)

  const other = conversation.participants.find((p) => p.id !== currentUser?.id)
  const title = conversation.type === 'GROUP'
    ? conversation.name
    : `${other?.firstName ?? ''} ${other?.lastName ?? ''}`.trim()

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  return (
    <div className="flex h-[calc(100vh-12rem)] flex-col rounded-lg border border-border">
      <div className="flex items-center gap-3 border-b border-border px-4 py-3">
        {other && <OnlineIndicator online={presence[other.id] ?? false} />}
        <h2 className="font-semibold">{title}</h2>
      </div>

      <div className="flex-1 space-y-3 overflow-y-auto p-4">
        {messages.map((message) => (
          <MessageBubble key={message.id} message={message} />
        ))}
        <div ref={bottomRef} />
      </div>

      <MessageInput conversationId={conversation.id} onSend={onSend} />
    </div>
  )
}
