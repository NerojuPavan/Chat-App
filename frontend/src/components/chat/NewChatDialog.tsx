import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import * as chatApi from '@/lib/chat-api'
import type { User } from '@/lib/auth-api'

interface NewChatDialogProps {
  onCreated: (conversationId: number) => void
  onClose: () => void
}

export function NewChatDialog({ onCreated, onClose }: NewChatDialogProps) {
  const [mode, setMode] = useState<'dm' | 'group'>('dm')
  const [query, setQuery] = useState('')
  const [results, setResults] = useState<User[]>([])
  const [groupName, setGroupName] = useState('')
  const [selectedIds, setSelectedIds] = useState<number[]>([])
  const [loading, setLoading] = useState(false)

  async function handleSearch(value: string) {
    setQuery(value)
    if (value.length < 2) {
      setResults([])
      return
    }
    const users = await chatApi.searchUsers(value)
    setResults(users)
  }

  async function startDm(userId: number) {
    setLoading(true)
    try {
      const conversation = await chatApi.createDirectChat(userId)
      onCreated(conversation.id)
      onClose()
    } finally {
      setLoading(false)
    }
  }

  async function createGroup() {
    if (!groupName.trim() || selectedIds.length === 0) return
    setLoading(true)
    try {
      const conversation = await chatApi.createGroupChat(groupName.trim(), selectedIds)
      onCreated(conversation.id)
      onClose()
    } finally {
      setLoading(false)
    }
  }

  function toggleMember(userId: number) {
    setSelectedIds((prev) =>
      prev.includes(userId) ? prev.filter((id) => id !== userId) : [...prev, userId]
    )
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
      <div className="w-full max-w-md rounded-lg border border-border bg-background p-6 shadow-lg">
        <h2 className="mb-4 text-lg font-semibold">New conversation</h2>

        <div className="mb-4 flex gap-2">
          <Button variant={mode === 'dm' ? 'default' : 'outline'} size="sm" onClick={() => setMode('dm')}>
            Direct message
          </Button>
          <Button variant={mode === 'group' ? 'default' : 'outline'} size="sm" onClick={() => setMode('group')}>
            Group
          </Button>
        </div>

        {mode === 'group' && (
          <div className="mb-4 flex flex-col gap-2">
            <Label htmlFor="groupName">Group name</Label>
            <Input id="groupName" value={groupName} onChange={(e) => setGroupName(e.target.value)} />
          </div>
        )}

        <div className="mb-4 flex flex-col gap-2">
          <Label htmlFor="search">Search users</Label>
          <Input id="search" value={query} onChange={(e) => void handleSearch(e.target.value)} placeholder="Name or email" />
        </div>

        <div className="mb-4 max-h-48 overflow-y-auto">
          {results.map((user) => (
            <div key={user.id} className="flex items-center justify-between rounded px-2 py-2 hover:bg-muted">
              <span className="text-sm">
                {user.firstName} {user.lastName} ({user.email})
              </span>
              {mode === 'dm' ? (
                <Button size="sm" disabled={loading} onClick={() => void startDm(user.id)}>
                  Chat
                </Button>
              ) : (
                <Button
                  size="sm"
                  variant={selectedIds.includes(user.id) ? 'default' : 'outline'}
                  onClick={() => toggleMember(user.id)}
                >
                  {selectedIds.includes(user.id) ? 'Selected' : 'Add'}
                </Button>
              )}
            </div>
          ))}
        </div>

        <div className="flex justify-end gap-2">
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          {mode === 'group' && (
            <Button disabled={loading || !groupName.trim() || selectedIds.length === 0} onClick={() => void createGroup()}>
              Create group
            </Button>
          )}
        </div>
      </div>
    </div>
  )
}
