"use client"

import { AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from "recharts"

const data = [
  { time: "00:00", uptime: 99.9, performance: 95, avgResponseTime: 120 },
  { time: "04:00", uptime: 99.85, performance: 93, avgResponseTime: 135 },
  { time: "08:00", uptime: 99.92, performance: 97, avgResponseTime: 110 },
  { time: "12:00", uptime: 99.88, performance: 94, avgResponseTime: 128 },
  { time: "16:00", uptime: 99.95, performance: 98, avgResponseTime: 105 },
  { time: "20:00", uptime: 99.9, performance: 96, avgResponseTime: 118 },
  { time: "23:59", uptime: 99.87, performance: 95, avgResponseTime: 125 },
]

export function SystemHealthChart() {
  return (
    <ResponsiveContainer width="100%" height={300}>
      <AreaChart data={data}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="time" />
        <YAxis />
        <Tooltip />
        <Legend />
        <Area type="monotone" dataKey="uptime" stackId="1" stroke="#10b981" fill="#d1fae5" name="Uptime %" />
        <Area type="monotone" dataKey="performance" stackId="1" stroke="#3b82f6" fill="#dbeafe" name="Performance %" />
      </AreaChart>
    </ResponsiveContainer>
  )
}
