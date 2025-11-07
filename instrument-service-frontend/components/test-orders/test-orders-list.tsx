"use client"

import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { useState } from "react"
import Link from "next/link"

interface TestOrder {
  id: number
  patientName: string
  patientId: string
  age: number
  gender: string
  testType: string
  status: string
  createdDate: string
  createdBy: string
  runDate?: string | null
  runBy?: string | null
}

interface TestOrdersListProps {
  testOrders: TestOrder[]
}

export function TestOrdersList({ testOrders }: TestOrdersListProps) {
  const [filter, setFilter] = useState("all")
  const [searchTerm, setSearchTerm] = useState("")

  const statusColors = {
    Pending: "bg-gray-100 text-gray-800",
    Processing: "bg-blue-100 text-blue-800",
    Completed: "bg-green-100 text-green-800",
    Cancelled: "bg-red-100 text-red-800",
    Reviewed: "bg-purple-100 text-purple-800",
  }

  const filteredOrders = testOrders.filter((order) => {
    const matchesFilter = filter === "all" || order.status.toLowerCase() === filter.toLowerCase()
    const matchesSearch =
      order.patientName.toLowerCase().includes(searchTerm.toLowerCase()) ||
      order.patientId.toLowerCase().includes(searchTerm.toLowerCase())
    return matchesFilter && matchesSearch
  })

  return (
    <div className="space-y-6">
      {/* Search and Filters */}
      <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
        <input
          type="text"
          placeholder="Search by patient name or ID..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          className="px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <div className="flex gap-2 flex-wrap">
          {["all", "Pending", "Processing", "Completed", "Reviewed"].map((status) => (
            <button
              key={status}
              onClick={() => setFilter(status)}
              className={`px-4 py-2 rounded-lg font-medium transition ${
                filter === status ? "bg-blue-600 text-white" : "bg-gray-200 text-gray-700 hover:bg-gray-300"
              }`}
            >
              {status.charAt(0).toUpperCase() + status.slice(1)}
            </button>
          ))}
        </div>
      </div>

      {/* Table */}
      <Card>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-gray-200 bg-gray-50">
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Patient</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">ID</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Age</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Test Type</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Status</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Created</th>
                <th className="text-left py-4 px-6 font-semibold text-gray-700 text-sm">Actions</th>
              </tr>
            </thead>
            <tbody>
              {filteredOrders.map((order) => (
                <tr key={order.id} className="border-b border-gray-100 hover:bg-gray-50">
                  <td className="py-4 px-6">
                    <div>
                      <p className="font-medium text-gray-900">{order.patientName}</p>
                      <p className="text-sm text-gray-600">{order.gender}</p>
                    </div>
                  </td>
                  <td className="py-4 px-6 font-mono text-sm text-gray-900">{order.patientId}</td>
                  <td className="py-4 px-6 text-sm text-gray-900">{order.age}</td>
                  <td className="py-4 px-6 text-sm text-gray-900">{order.testType}</td>
                  <td className="py-4 px-6">
                    <span
                      className={`text-xs font-semibold px-3 py-1 rounded-full ${statusColors[order.status as keyof typeof statusColors]}`}
                    >
                      {order.status}
                    </span>
                  </td>
                  <td className="py-4 px-6 text-sm text-gray-600">{order.createdDate}</td>
                  <td className="py-4 px-6">
                    <Link href={`/test-orders/${order.id}`}>
                      <Button variant="outline" size="sm">
                        View
                      </Button>
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>

      {filteredOrders.length === 0 && (
        <Card className="p-12">
          <div className="text-center">
            <p className="text-gray-600 text-lg">No test orders found</p>
          </div>
        </Card>
      )}

      <div className="text-sm text-gray-600">
        Showing {filteredOrders.length} of {testOrders.length} test orders
      </div>
    </div>
  )
}
