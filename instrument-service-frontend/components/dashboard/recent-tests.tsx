"use client"

import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"

export function RecentTests() {
  const tests = [
    { id: 1, patient: "John Doe", test: "CBC", status: "Completed", time: "2 mins ago" },
    { id: 2, patient: "Jane Smith", test: "WBC", status: "Processing", time: "5 mins ago" },
    { id: 3, patient: "Bob Johnson", test: "RBC", status: "Pending", time: "10 mins ago" },
  ]

  return (
    <Card>
      <div className="p-6">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-lg font-semibold text-gray-900">Recent Tests</h2>
          <Button variant="outline" size="sm">
            View All
          </Button>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-gray-200">
                <th className="text-left py-3 px-4 font-medium text-gray-600 text-sm">Patient</th>
                <th className="text-left py-3 px-4 font-medium text-gray-600 text-sm">Test Type</th>
                <th className="text-left py-3 px-4 font-medium text-gray-600 text-sm">Status</th>
                <th className="text-left py-3 px-4 font-medium text-gray-600 text-sm">Time</th>
              </tr>
            </thead>
            <tbody>
              {tests.map((test) => (
                <tr key={test.id} className="border-b border-gray-100 hover:bg-gray-50">
                  <td className="py-3 px-4 text-sm text-gray-900">{test.patient}</td>
                  <td className="py-3 px-4 text-sm text-gray-600">{test.test}</td>
                  <td className="py-3 px-4">
                    <span
                      className={`text-xs font-medium px-2 py-1 rounded-full ${
                        test.status === "Completed"
                          ? "bg-green-100 text-green-800"
                          : test.status === "Processing"
                            ? "bg-blue-100 text-blue-800"
                            : "bg-gray-100 text-gray-800"
                      }`}
                    >
                      {test.status}
                    </span>
                  </td>
                  <td className="py-3 px-4 text-sm text-gray-600">{test.time}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </Card>
  )
}
