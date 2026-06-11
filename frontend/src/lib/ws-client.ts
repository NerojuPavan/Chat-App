import { Client } from '@stomp/stompjs'
import { useAuthStore } from '@/stores/auth-store'

let client: Client | null = null
let heartbeatInterval: ReturnType<typeof setInterval> | null = null

type EventHandler = (event: ChatWsEvent) => void

export interface ChatWsEvent {
  type: string
  payload: unknown
}

const handlers = new Set<EventHandler>()

export function onChatEvent(handler: EventHandler) {
  handlers.add(handler)
  return () => handlers.delete(handler)
}

function emit(event: ChatWsEvent) {
  handlers.forEach((h) => h(event))
}

export function connectWebSocket() {
  const { accessToken, isAuthenticated } = useAuthStore.getState()
  if (!isAuthenticated || !accessToken || client?.active) return

  client = new Client({
    brokerURL: `ws://${window.location.host}/ws`,
    connectHeaders: {
      Authorization: `Bearer ${accessToken}`,
    },
    onConnect: () => {
      client?.publish({ destination: '/app/chat.connect', body: '{}' })
      client?.subscribe('/topic/presence', (msg) => {
        const event = JSON.parse(msg.body) as ChatWsEvent
        emit(event)
      })
      heartbeatInterval = setInterval(() => {
        client?.publish({ destination: '/app/chat.heartbeat', body: '{}' })
      }, 30000)
    },
    onStompError: () => disconnectWebSocket(),
    onWebSocketClose: () => disconnectWebSocket(),
  })

  client.activate()
}

export function disconnectWebSocket() {
  if (heartbeatInterval) {
    clearInterval(heartbeatInterval)
    heartbeatInterval = null
  }
  if (client?.active) {
    client.publish({ destination: '/app/chat.disconnect', body: '{}' })
    client.deactivate()
  }
  client = null
}

export function subscribeToConversation(conversationId: number) {
  if (!client?.connected) return () => {}
  const subscription = client.subscribe(`/topic/conversation.${conversationId}`, (msg) => {
    const event = JSON.parse(msg.body) as ChatWsEvent
    emit(event)
  })
  return () => subscription.unsubscribe()
}

export function sendWsMessage(conversationId: number, content: string) {
  client?.publish({
    destination: '/app/chat.send',
    body: JSON.stringify({ conversationId, content }),
  })
}

export function sendWsTyping(conversationId: number, isTyping: boolean) {
  client?.publish({
    destination: '/app/chat.typing',
    body: JSON.stringify({ conversationId, isTyping }),
  })
}

export function sendWsRead(conversationId: number, messageId: number) {
  client?.publish({
    destination: '/app/chat.read',
    body: JSON.stringify({ conversationId, messageId }),
  })
}
