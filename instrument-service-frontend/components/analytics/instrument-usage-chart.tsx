"use client"

import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from "recharts"

const data = [
  { name: "Sysmex XN-Series #1", usage: 95, target: 100 },
  { name: "Beckman Coulter #1", usage: 78, target: 100 },
  { name: "Abbott CELL-DYN #1", usage: 62, target: 100 },
  { name: "Siemens ADVIA #1", usage: 88, target: 100 },
  { name: "Roche cobas #1", usage: 72, target: 100 },
]

export function InstrumentUsageChart() {
  return (
    <ResponsiveContainer width="100%" height={300}>
      <BarChart data={data}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="name" angle={-45} textAnchor="end" height={80} tick={{ fontSize: 12 }} />
        <YAxis />
        <Tooltip />
        <Legend />
        <Bar dataKey="usage" fill="#3b82f6" name="Usage %" />
        <Bar dataKey="target" fill="#e5e7eb" name="Target %" />
      </BarChart>
    </ResponsiveContainer>
  )
}
