"use client"

import { Card } from "@/components/ui/card"

export function InstrumentStatus() {
  const instruments = [
    { id: 1, name: "Analyzer A1", status: "Ready", samples: 12 },
    { id: 2, name: "Analyzer B2", status: "Processing", samples: 8 },
    { id: 3, name: "Analyzer C3", status: "Maintenance", samples: 0 },
  ]

  const statusColor = {
    Ready: "bg-green-100 text-green-800",
    Processing: "bg-blue-100 text-blue-800",
    Maintenance: "bg-yellow-100 text-yellow-800",
    Error: "bg-red-100 text-red-800",
  }

  return (
    <Card className="lg:col-span-2">
      <div className="p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">Instrument Status</h2>
        <div className="space-y-3">
          {instruments.map((inst) => (
            <div key={inst.id} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
              <div className="flex-1">
                <p className="font-medium text-gray-900">{inst.name}</p>
                <p className="text-sm text-gray-600">{inst.samples} samples in queue</p>
              </div>
              <span
                className={`px-3 py-1 rounded-full text-sm font-medium ${statusColor[inst.status as keyof typeof statusColor]}`}
              >
                {inst.status}
              </span>
            </div>
          ))}
        </div>
      </div>
    </Card>
  )
}
