import { apiFetch } from '@/lib/api'
import type { User } from '@/lib/auth-api'

export interface Message {
  id: number
  conversationId: number
  sender: User
  content: string
  createdAt: string
}

export interface Conversation {
  id: number
  type: 'DIRECT' | 'GROUP'
  name: string
  participants: User[]
  lastMessage: Message | null
  unreadCount: number
  createdAt: string
}

export function getConversations() {
  return apiFetch<Conversation[]>('/api/chat/conversations')
}

export function createDirectChat(userId: number) {
  return apiFetch<Conversation>('/api/chat/conversations/direct', {
    method: 'POST',
    body: JSON.stringify({ userId }),
  })
}

export function createGroupChat(name: string, memberIds: number[]) {
  return apiFetch<Conversation>('/api/chat/conversations/group', {
    method: 'POST',
    body: JSON.stringify({ name, memberIds }),
  })
}

export function getMessages(conversationId: number, before?: number, limit = 50) {
  const params = new URLSearchParams({ limit: String(limit) })
  if (before) params.set('before', String(before))
  return apiFetch<Message[]>(`/api/chat/conversations/${conversationId}/messages?${params}`)
}

export function sendMessage(conversationId: number, content: string) {
  return apiFetch<Message>(`/api/chat/conversations/${conversationId}/messages`, {
    method: 'POST',
    body: JSON.stringify({ content }),
  })
}

export function markRead(conversationId: number, messageId: number) {
  return apiFetch<void>(`/api/chat/conversations/${conversationId}/read`, {
    method: 'POST',
    body: JSON.stringify({ messageId }),
  })
}

export function searchUsers(q: string) {
  return apiFetch<User[]>(`/api/chat/users/search?q=${encodeURIComponent(q)}`)
}

export function getPresence(userIds: number[]) {
  if (userIds.length === 0) return Promise.resolve({ online: {} as Record<number, boolean> })
  return apiFetch<{ online: Record<number, boolean> }>(
    `/api/chat/presence?userIds=${userIds.join(',')}`
  )
}
