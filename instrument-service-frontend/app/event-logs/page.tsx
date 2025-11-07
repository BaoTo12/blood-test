"use client"

import { useState } from "react"
import { Card } from "@/components/ui/card"

export default function EventLogsPage() {
  const [filter, setFilter] = useState("all")
  const [searchTerm, setSearchTerm] = useState("")

  const [logs] = useState([
    {
      id: 1,
      timestamp: "2024-10-11 15:45:32",
      user: "Dr. Sarah Johnson",
      action: "Instrument Calibration",
      eventType: "Success",
      description: "Sysmex XN-1000 calibration completed successfully",
      details: "Calibration ID: CAL-2024-001",
    },
    {
      id: 2,
      timestamp: "2024-10-11 15:30:15",
      user: "Tech Lisa Davis",
      action: "Test Order Created",
      eventType: "Success",
      description: "New test order created for patient P045",
      details: "Order ID: TO-2024-543, Test Type: CBC",
    },
    {
      id: 3,
      timestamp: "2024-10-11 15:15:48",
      user: "Dr. Michael Chen",
      action: "Result Review",
      eventType: "Success",
      description: "Test results reviewed and approved",
      details: "Order ID: TO-2024-542",
    },
    {
      id: 4,
      timestamp: "2024-10-11 14:50:22",
      user: "System",
      action: "Reagent Low Level Alert",
      eventType: "Warning",
      description: "Reagent level below 20% for Sysmex Diluent",
      details: "Instrument: XN-1000, Current Level: 18%",
    },
    {
      id: 5,
      timestamp: "2024-10-11 14:30:05",
      user: "Dr. Sarah Johnson",
      action: "User Login",
      eventType: "Info",
      description: "User logged in successfully",
      details: "IP: 192.168.1.100",
    },
    {
      id: 6,
      timestamp: "2024-10-11 13:45:33",
      user: "Service John Wilson",
      action: "Configuration Change",
      eventType: "Info",
      description: "System configuration updated",
      details: "Session Timeout: 15 minutes",
    },
    {
      id: 7,
      timestamp: "2024-10-11 13:20:15",
      user: "Tech Lisa Davis",
      action: "Maintenance Started",
      eventType: "Info",
      description: "Routine maintenance initiated",
      details: "Instrument: DxH 900",
    },
    {
      id: 8,
      timestamp: "2024-10-11 12:55:42",
      user: "System",
      action: "Database Backup",
      eventType: "Success",
      description: "Automated backup completed",
      details: "Size: 2.5 GB, Duration: 15 minutes",
    },
  ])

  const eventTypeColors = {
    Success: "bg-green-100 text-green-800",
    Warning: "bg-yellow-100 text-yellow-800",
    Error: "bg-red-100 text-red-800",
    Info: "bg-blue-100 text-blue-800",
  }

  const filteredLogs = logs.filter((log) => {
    const matchesFilter = filter === "all" || log.eventType.toLowerCase() === filter.toLowerCase()
    const matchesSearch =
      log.user.toLowerCase().includes(searchTerm.toLowerCase()) ||
      log.action.toLowerCase().includes(searchTerm.toLowerCase()) ||
      log.description.toLowerCase().includes(searchTerm.toLowerCase())
    return matchesFilter && matchesSearch
  })

  return (
    <div className="p-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Event Logs</h1>
        <p className="text-gray-600 mt-2">View system events and audit trail</p>
      </div>

      {/* Search and Filters */}
      <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
        <input
          type="text"
          placeholder="Search by user, action, or description..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          className="px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <div className="flex gap-2 flex-wrap">
          {["all", "Success", "Warning", "Error", "Info"].map((type) => (
            <button
              key={type}
              onClick={() => setFilter(type)}
              className={`px-4 py-2 rounded-lg font-medium transition ${
                filter === type ? "bg-blue-600 text-white" : "bg-gray-200 text-gray-700 hover:bg-gray-300"
              }`}
            >
              {type.charAt(0).toUpperCase() + type.slice(1)}
            </button>
          ))}
        </div>
      </div>

      {/* Logs Table */}
      <Card>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-gray-200 bg-gray-50">
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Timestamp</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">User</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Action</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Type</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Description</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Details</th>
              </tr>
            </thead>
            <tbody>
              {filteredLogs.map((log) => (
                <tr key={log.id} className="border-b border-gray-100 hover:bg-gray-50">
                  <td className="py-4 px-6 text-sm text-gray-900 font-mono">{log.timestamp}</td>
                  <td className="py-4 px-6 text-sm text-gray-900">{log.user}</td>
                  <td className="py-4 px-6 text-sm font-medium text-gray-900">{log.action}</td>
                  <td className="py-4 px-6">
                    <span
                      className={`text-xs font-semibold px-3 py-1 rounded-full ${eventTypeColors[log.eventType as keyof typeof eventTypeColors]}`}
                    >
                      {log.eventType}
                    </span>
                  </td>
                  <td className="py-4 px-6 text-sm text-gray-600">{log.description}</td>
                  <td className="py-4 px-6 text-sm text-gray-600 max-w-xs truncate">{log.details}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>

      {filteredLogs.length === 0 && (
        <Card className="p-12">
          <div className="text-center">
            <p className="text-gray-600 text-lg">No event logs found</p>
          </div>
        </Card>
      )}

      <div className="mt-6 text-sm text-gray-600">
        Showing {filteredLogs.length} of {logs.length} event logs
      </div>
    </div>
  )
}
