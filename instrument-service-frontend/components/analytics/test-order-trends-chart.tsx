"use client"

import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from "recharts"

const data = [
  { day: "Mon", orders: 42, completed: 38 },
  { day: "Tue", orders: 51, completed: 48 },
  { day: "Wed", orders: 48, completed: 45 },
  { day: "Thu", orders: 63, completed: 58 },
  { day: "Fri", orders: 55, completed: 52 },
  { day: "Sat", orders: 32, completed: 30 },
  { day: "Sun", orders: 28, completed: 26 },
]

export function TestOrderTrendsChart() {
  return (
    <ResponsiveContainer width="100%" height={300}>
      <LineChart data={data}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="day" />
        <YAxis />
        <Tooltip />
        <Legend />
        <Line type="monotone" dataKey="orders" stroke="#3b82f6" name="Total Orders" strokeWidth={2} />
        <Line type="monotone" dataKey="completed" stroke="#10b981" name="Completed" strokeWidth={2} />
      </LineChart>
    </ResponsiveContainer>
  )
}
