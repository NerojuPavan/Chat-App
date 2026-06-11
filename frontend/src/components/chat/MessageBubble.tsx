import type { Message } from '@/lib/chat-api'
import { useAuthStore } from '@/stores/auth-store'

interface MessageBubbleProps {
  message: Message
}

export function MessageBubble({ message }: MessageBubbleProps) {
  const currentUser = useAuthStore((s) => s.user)
  const isOwn = currentUser?.id === message.sender.id

  return (
    <div className={`flex ${isOwn ? 'justify-end' : 'justify-start'}`}>
      <div
        className={`max-w-[75%] rounded-lg px-4 py-2 ${
          isOwn ? 'bg-primary text-primary-foreground' : 'bg-muted'
        }`}
      >
        {!isOwn && (
          <p className="mb-1 text-xs font-medium opacity-70">
            {message.sender.firstName} {message.sender.lastName}
          </p>
        )}
        <p className="text-sm">{message.content}</p>
        <p className={`mt-1 text-xs ${isOwn ? 'text-primary-foreground/70' : 'text-muted-foreground'}`}>
          {new Date(message.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
        </p>
      </div>
    </div>
  )
}
