"use client"

import { useState, useEffect } from "react"
import { Card } from "@/components/ui/card"
import { InstrumentUsageChart } from "@/components/analytics/instrument-usage-chart"
import { TestOrderTrendsChart } from "@/components/analytics/test-order-trends-chart"
import { ReagentInventoryChart } from "@/components/analytics/reagent-inventory-chart"
import { SystemHealthChart } from "@/components/analytics/system-health-chart"

export default function AnalyticsPage() {
  const [realTimeData, setRealTimeData] = useState({
    totalInstruments: 12,
    activeInstruments: 10,
    totalTestOrders: 248,
    completedToday: 42,
    reagentsLow: 3,
    systemUptime: 99.8,
  })

  useEffect(() => {
    const interval = setInterval(() => {
      setRealTimeData((prev) => ({
        ...prev,
        totalTestOrders: prev.totalTestOrders + Math.floor(Math.random() * 3),
        completedToday: prev.completedToday + Math.floor(Math.random() * 2),
        activeInstruments: Math.max(8, Math.min(12, prev.activeInstruments + (Math.random() > 0.5 ? 1 : -1))),
        systemUptime: Math.min(99.99, Math.max(99, prev.systemUptime + (Math.random() - 0.5) * 0.2)),
      }))
    }, 3000)

    return () => clearInterval(interval)
  }, [])

  return (
    <div className="p-8 space-y-8">
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Analytics Dashboard</h1>
        <p className="text-gray-600 mt-2">Real-time system performance and operational metrics</p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <Card className="p-6">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-gray-600 font-medium">Total Instruments</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{realTimeData.totalInstruments}</p>
            </div>
            <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center text-2xl">🔬</div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-gray-600 font-medium">Active Now</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{realTimeData.activeInstruments}</p>
              <p className="text-xs text-green-600 mt-2">
                {Math.round((realTimeData.activeInstruments / realTimeData.totalInstruments) * 100)}% operational
              </p>
            </div>
            <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center text-2xl">✓</div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-gray-600 font-medium">Test Orders Today</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{realTimeData.completedToday}</p>
              <p className="text-xs text-blue-600 mt-2">of {realTimeData.totalTestOrders} total</p>
            </div>
            <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center text-2xl">📋</div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-gray-600 font-medium">System Uptime</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{realTimeData.systemUptime.toFixed(2)}%</p>
              <p className="text-xs text-green-600 mt-2">Running smoothly</p>
            </div>
            <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center text-2xl">⚡</div>
          </div>
        </Card>
      </div>

      {/* Charts Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card className="p-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Instrument Usage</h2>
          <InstrumentUsageChart />
        </Card>

        <Card className="p-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Test Order Trends</h2>
          <TestOrderTrendsChart />
        </Card>

        <Card className="p-6 lg:col-span-2">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Reagent Inventory Levels</h2>
          <ReagentInventoryChart />
        </Card>

        <Card className="p-6 lg:col-span-2">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">System Health Over Time</h2>
          <SystemHealthChart />
        </Card>
      </div>
    </div>
  )
}
