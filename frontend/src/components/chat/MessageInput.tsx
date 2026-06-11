import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { sendWsTyping } from '@/lib/ws-client'

interface MessageInputProps {
  conversationId: number
  onSend: (content: string) => Promise<void>
}

export function MessageInput({ conversationId, onSend }: MessageInputProps) {
  const [content, setContent] = useState('')
  const [sending, setSending] = useState(false)

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    if (!content.trim() || sending) return
    setSending(true)
    try {
      await onSend(content.trim())
      setContent('')
      sendWsTyping(conversationId, false)
    } finally {
      setSending(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="flex gap-2 border-t border-border p-4">
      <Input
        value={content}
        onChange={(e) => {
          setContent(e.target.value)
          sendWsTyping(conversationId, e.target.value.length > 0)
        }}
        placeholder="Type a message..."
        disabled={sending}
      />
      <Button type="submit" disabled={sending || !content.trim()}>
        Send
      </Button>
    </form>
  )
}
