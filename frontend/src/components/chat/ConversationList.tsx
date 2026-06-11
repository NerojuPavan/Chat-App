import { Link } from '@tanstack/react-router'
import type { Conversation } from '@/lib/chat-api'
import { OnlineIndicator } from '@/components/chat/OnlineIndicator'
import { useAuthStore } from '@/stores/auth-store'

interface ConversationListProps {
  conversations: Conversation[]
  presence: Record<number, boolean>
  activeId?: number
}

export function ConversationList({ conversations, presence, activeId }: ConversationListProps) {
  const currentUser = useAuthStore((s) => s.user)

  return (
    <div className="flex flex-col gap-1 overflow-y-auto">
      {conversations.map((conversation) => {
        const other = conversation.participants.find((p) => p.id !== currentUser?.id)
        const displayName = conversation.type === 'GROUP'
          ? conversation.name
          : `${other?.firstName ?? ''} ${other?.lastName ?? ''}`.trim()
        const isActive = activeId === conversation.id

        return (
          <Link
            key={conversation.id}
            to="/chat/$conversationId"
            params={{ conversationId: String(conversation.id) }}
            className={`flex items-center gap-3 rounded-lg px-3 py-3 transition-colors hover:bg-muted ${
              isActive ? 'bg-muted' : ''
            }`}
          >
            <div className="relative">
              <div className="flex h-10 w-10 items-center justify-center rounded-full bg-primary/10 text-sm font-semibold">
                {displayName.charAt(0).toUpperCase()}
              </div>
              {other && (
                <OnlineIndicator
                  online={presence[other.id] ?? false}
                  className="absolute -bottom-0.5 -right-0.5"
                />
              )}
            </div>
            <div className="min-w-0 flex-1">
              <div className="flex items-center justify-between gap-2">
                <p className="truncate font-medium">{displayName}</p>
                {conversation.unreadCount > 0 && (
                  <span className="rounded-full bg-primary px-2 py-0.5 text-xs text-primary-foreground">
                    {conversation.unreadCount}
                  </span>
                )}
              </div>
              <p className="truncate text-sm text-muted-foreground">
                {conversation.lastMessage?.content ?? 'No messages yet'}
              </p>
            </div>
          </Link>
        )
      })}
    </div>
  )
}
