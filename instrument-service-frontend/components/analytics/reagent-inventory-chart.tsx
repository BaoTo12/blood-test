"use client"

import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Cell, ResponsiveContainer } from "recharts"

const data = [
  { name: "WBC Reagent", quantity: 85, capacity: 100 },
  { name: "RBC Reagent", quantity: 92, capacity: 100 },
  { name: "Platelet Reagent", quantity: 45, capacity: 100 },
  { name: "Hemoglobin Reagent", quantity: 78, capacity: 100 },
  { name: "Diluent", quantity: 120, capacity: 150 },
  { name: "Cleaning Solution", quantity: 95, capacity: 100 },
]

const getColor = (quantity: number, capacity: number) => {
  const percentage = (quantity / capacity) * 100
  if (percentage > 60) return "#10b981"
  if (percentage > 30) return "#f59e0b"
  return "#ef4444"
}

export function ReagentInventoryChart() {
  return (
    <ResponsiveContainer width="100%" height={300}>
      <BarChart data={data} layout="vertical">
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis type="number" />
        <YAxis dataKey="name" type="category" width={150} tick={{ fontSize: 12 }} />
        <Tooltip />
        <Bar dataKey="quantity" fill="#3b82f6">
          {data.map((entry, index) => (
            <Cell key={`cell-${index}`} fill={getColor(entry.quantity, entry.capacity)} />
          ))}
        </Bar>
      </BarChart>
    </ResponsiveContainer>
  )
}
