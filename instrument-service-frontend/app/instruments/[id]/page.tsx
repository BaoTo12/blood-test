"use client"

import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { useParams, useRouter } from "next/navigation"
import Link from "next/link"

export default function InstrumentDetailPage() {
  const params = useParams()
  const router = useRouter()
  const id = params.id

  // Mock data - in real app, fetch from API
  const instrument = {
    id,
    name: "Sysmex XN-Series #1",
    model: "XN-1000",
    status: "Ready",
    serialNumber: "SYS-2024-001",
    reagentsLevel: 85,
    lastCalibration: "2024-10-05",
    nextMaintenance: "2024-11-05",
    installDate: "2023-01-15",
    reagents: [
      { name: "Diluent", level: 90, unit: "ml" },
      { name: "Lysing", level: 70, unit: "ml" },
      { name: "Staining", level: 60, unit: "ml" },
    ],
    recentTests: [
      { id: 1, patient: "John Doe", time: "2 mins ago", status: "Completed" },
      { id: 2, patient: "Jane Smith", time: "15 mins ago", status: "Completed" },
    ],
  }

  return (
    <div className="p-8">
      <Link href="/instruments" className="text-blue-600 hover:text-blue-700 mb-6 inline-block">
        ← Back to Instruments
      </Link>

      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">{instrument.name}</h1>
        <p className="text-gray-600 mt-2">Model: {instrument.model}</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        {/* Status Card */}
        <Card>
          <div className="p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Instrument Status</h3>
            <div className="space-y-3">
              <div>
                <p className="text-sm text-gray-600">Current Status</p>
                <p className="text-2xl font-bold text-green-600">Ready</p>
              </div>
              <div>
                <p className="text-sm text-gray-600">Serial Number</p>
                <p className="font-mono text-gray-900">{instrument.serialNumber}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600">Installed</p>
                <p className="text-gray-900">{instrument.installDate}</p>
              </div>
            </div>
          </div>
        </Card>

        {/* Maintenance Card */}
        <Card>
          <div className="p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Maintenance</h3>
            <div className="space-y-3">
              <div>
                <p className="text-sm text-gray-600">Last Calibration</p>
                <p className="font-semibold text-gray-900">{instrument.lastCalibration}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600">Next Maintenance</p>
                <p className="font-semibold text-gray-900">{instrument.nextMaintenance}</p>
              </div>
              <Button className="w-full bg-blue-600 hover:bg-blue-700 mt-4">Schedule Maintenance</Button>
            </div>
          </div>
        </Card>

        {/* Reagents Overview */}
        <Card>
          <div className="p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Overall Reagent Level</h3>
            <div className="mb-6">
              <p className="text-4xl font-bold text-green-600">{instrument.reagentsLevel}%</p>
              <div className="w-full bg-gray-200 rounded-full h-3 mt-3">
                <div className="h-3 rounded-full bg-green-500" style={{ width: `${instrument.reagentsLevel}%` }} />
              </div>
            </div>
            <Button variant="outline" className="w-full bg-transparent">
              Refill Reagents
            </Button>
          </div>
        </Card>
      </div>

      {/* Reagent Details */}
      <Card className="mb-8">
        <div className="p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Reagent Levels</h3>
          <div className="space-y-4">
            {instrument.reagents.map((reagent, idx) => (
              <div key={idx} className="border-b border-gray-200 pb-4 last:border-0">
                <div className="flex items-center justify-between mb-2">
                  <span className="font-medium text-gray-900">{reagent.name}</span>
                  <span className="text-sm font-semibold text-gray-900">
                    {reagent.level}
                    {reagent.unit}
                  </span>
                </div>
                <div className="w-full bg-gray-200 rounded-full h-2">
                  <div
                    className={`h-2 rounded-full ${
                      reagent.level > 60 ? "bg-green-500" : reagent.level > 30 ? "bg-yellow-500" : "bg-red-500"
                    }`}
                    style={{ width: `${reagent.level}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        </div>
      </Card>

      {/* Recent Tests */}
      <Card>
        <div className="p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Recent Tests</h3>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-gray-200">
                  <th className="text-left py-3 px-4 font-medium text-gray-600 text-sm">Patient</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-600 text-sm">Time</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-600 text-sm">Status</th>
                </tr>
              </thead>
              <tbody>
                {instrument.recentTests.map((test) => (
                  <tr key={test.id} className="border-b border-gray-100 hover:bg-gray-50">
                    <td className="py-3 px-4 text-sm text-gray-900">{test.patient}</td>
                    <td className="py-3 px-4 text-sm text-gray-600">{test.time}</td>
                    <td className="py-3 px-4">
                      <span className="text-xs font-medium px-2 py-1 rounded-full bg-green-100 text-green-800">
                        {test.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </Card>
    </div>
  )
}
