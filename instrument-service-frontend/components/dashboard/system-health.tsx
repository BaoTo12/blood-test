"use client"

import { Card } from "@/components/ui/card"

export function SystemHealth() {
  const health = {
    uptime: "99.9%",
    activeUsers: 24,
    testCompleted: 1234,
    errorRate: "0.1%",
  }

  return (
    <Card>
      <div className="p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">System Health</h2>
        <div className="space-y-4">
          <div>
            <p className="text-sm text-gray-600">Uptime</p>
            <p className="text-2xl font-bold text-green-600">{health.uptime}</p>
          </div>
          <div className="flex gap-4">
            <div>
              <p className="text-xs text-gray-600">Active Users</p>
              <p className="text-lg font-semibold text-gray-900">{health.activeUsers}</p>
            </div>
            <div>
              <p className="text-xs text-gray-600">Tests Today</p>
              <p className="text-lg font-semibold text-gray-900">{health.testCompleted}</p>
            </div>
          </div>
        </div>
      </div>
    </Card>
  )
}
