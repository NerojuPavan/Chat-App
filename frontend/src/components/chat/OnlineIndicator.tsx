import { cn } from '@/lib/utils'

interface OnlineIndicatorProps {
  online: boolean
  className?: string
}

export function OnlineIndicator({ online, className }: OnlineIndicatorProps) {
  return (
    <span
      className={cn(
        'inline-block h-2.5 w-2.5 rounded-full border border-background',
        online ? 'bg-green-500' : 'bg-muted-foreground',
        className
      )}
    />
  )
}
