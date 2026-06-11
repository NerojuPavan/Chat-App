import { create } from 'zustand'
import * as chatApi from '@/lib/chat-api'
import type { Conversation, Message } from '@/lib/chat-api'
import {
  connectWebSocket,
  disconnectWebSocket,
  onChatEvent,
  subscribeToConversation,
} from '@/lib/ws-client'

interface ChatState {
  conversations: Conversation[]
  messages: Record<number, Message[]>
  presence: Record<number, boolean>
  activeConversationId: number | null
  isLoading: boolean
  loadConversations: () => Promise<void>
  loadMessages: (conversationId: number) => Promise<void>
  sendMessage: (conversationId: number, content: string) => Promise<void>
  setActiveConversation: (conversationId: number | null) => void
  markRead: (conversationId: number, messageId: number) => Promise<void>
  initWebSocket: () => void
  destroyWebSocket: () => void
}

let unsubscribeWs: (() => void) | null = null
let unsubscribeConversation: (() => void) | null = null

export const useChatStore = create<ChatState>((set, get) => ({
  conversations: [],
  messages: {},
  presence: {},
  activeConversationId: null,
  isLoading: false,

  loadConversations: async () => {
    set({ isLoading: true })
    try {
      const conversations = await chatApi.getConversations()
      const userIds = conversations.flatMap((c) => c.participants.map((p) => p.id))
      const uniqueIds = [...new Set(userIds)]
      const presence = uniqueIds.length > 0
        ? (await chatApi.getPresence(uniqueIds)).online
        : {}
      set({ conversations, presence })
    } finally {
      set({ isLoading: false })
    }
  },

  loadMessages: async (conversationId) => {
    const messages = await chatApi.getMessages(conversationId)
    set((state) => ({
      messages: { ...state.messages, [conversationId]: messages },
    }))
    const last = messages[messages.length - 1]
    if (last) {
      await get().markRead(conversationId, last.id)
    }
  },

  sendMessage: async (conversationId, content) => {
    const message = await chatApi.sendMessage(conversationId, content)
    set((state) => {
      const existing = state.messages[conversationId] ?? []
      if (existing.some((m) => m.id === message.id)) return state
      return {
        messages: {
          ...state.messages,
          [conversationId]: [...existing, message],
        },
      }
    })
    await get().loadConversations()
  },

  setActiveConversation: (conversationId) => {
    if (unsubscribeConversation) {
      unsubscribeConversation()
      unsubscribeConversation = null
    }
    set({ activeConversationId: conversationId })
    if (conversationId) {
      unsubscribeConversation = subscribeToConversation(conversationId)
      void get().loadMessages(conversationId)
    }
  },

  markRead: async (conversationId, messageId) => {
    await chatApi.markRead(conversationId, messageId)
    await get().loadConversations()
  },

  initWebSocket: () => {
    connectWebSocket()
    if (unsubscribeWs) return
    unsubscribeWs = onChatEvent((event) => {
      if (event.type === 'CHAT_MESSAGE') {
        const message = event.payload as Message
        set((state) => {
          const existing = state.messages[message.conversationId] ?? []
          if (existing.some((m) => m.id === message.id)) return state
          return {
            messages: {
              ...state.messages,
              [message.conversationId]: [...existing, message],
            },
          }
        })
        void get().loadConversations()
      }
      if (event.type === 'PRESENCE_UPDATE') {
        const payload = event.payload as { userId: number; status: string }
        set((state) => ({
          presence: {
            ...state.presence,
            [payload.userId]: payload.status === 'ONLINE',
          },
        }))
      }
    })
  },

  destroyWebSocket: () => {
    if (unsubscribeWs) {
      unsubscribeWs()
      unsubscribeWs = null
    }
    if (unsubscribeConversation) {
      unsubscribeConversation()
      unsubscribeConversation = null
    }
    disconnectWebSocket()
  },
}))
