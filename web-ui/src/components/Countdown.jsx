import { useEffect, useState } from 'react'

function remaining(expiresAt) {
  const ms = new Date(expiresAt).getTime() - Date.now()
  return Math.max(0, Math.floor(ms / 1000))
}

function format(seconds) {
  const m = String(Math.floor(seconds / 60)).padStart(2, '0')
  const s = String(seconds % 60).padStart(2, '0')
  return `${m}:${s}`
}

export default function Countdown({ expiresAt, onExpire }) {
  const [seconds, setSeconds] = useState(() => remaining(expiresAt))

  useEffect(() => {
    setSeconds(remaining(expiresAt))
    const timer = setInterval(() => {
      const next = remaining(expiresAt)
      setSeconds(next)
      if (next === 0) {
        clearInterval(timer)
        if (onExpire) {
          onExpire()
        }
      }
    }, 1000)
    return () => clearInterval(timer)
  }, [expiresAt, onExpire])

  return <div className="timer">{format(seconds)}</div>
}
