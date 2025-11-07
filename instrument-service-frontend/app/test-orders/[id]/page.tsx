"use client"

import type React from "react"

import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { useParams } from "next/navigation"
import Link from "next/link"
import { useState } from "react"

export default function TestOrderDetailPage() {
  const params = useParams()
  const id = params.id
  const [comments, setComments] = useState([
    { id: 1, author: "Dr. Smith", text: "Initial test ordered", date: "2024-10-10 10:00" },
  ])
  const [newComment, setNewComment] = useState("")

  // Mock data
  const testOrder = {
    id,
    patientName: "John Doe",
    patientId: "P001",
    age: 45,
    gender: "Male",
    dateOfBirth: "1979-05-15",
    email: "john@example.com",
    phone: "+1 (555) 123-4567",
    address: "123 Main St, City, State 12345",
    testType: "CBC",
    status: "Completed",
    createdDate: "2024-10-10",
    createdBy: "Dr. Smith",
    runDate: "2024-10-10",
    runBy: "Tech Johnson",
    results: [
      { parameter: "WBC", value: "7.2", unit: "K/uL", range: "4.0-10.0", status: "Normal" },
      { parameter: "RBC", value: "4.8", unit: "M/uL", range: "4.5-5.9", status: "Normal" },
      { parameter: "Hemoglobin", value: "15.2", unit: "g/dL", range: "13.5-17.5", status: "Normal" },
      { parameter: "Hematocrit", value: "45", unit: "%", range: "41-53", status: "Normal" },
      { parameter: "Platelet", value: "245", unit: "K/uL", range: "150-400", status: "Normal" },
    ],
  }

  const handleAddComment = (e: React.FormEvent) => {
    e.preventDefault()
    if (newComment.trim()) {
      setComments([
        ...comments,
        {
          id: comments.length + 1,
          author: "Current User",
          text: newComment,
          date: new Date().toLocaleString(),
        },
      ])
      setNewComment("")
    }
  }

  return (
    <div className="p-8">
      <Link href="/test-orders" className="text-blue-600 hover:text-blue-700 mb-6 inline-block">
        ← Back to Test Orders
      </Link>

      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Test Order #{testOrder.id}</h1>
        <p className="text-gray-600 mt-2">{testOrder.patientName}</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        {/* Patient Info */}
        <Card>
          <div className="p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Patient Information</h3>
            <div className="space-y-3">
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Patient ID</p>
                <p className="font-mono text-gray-900">{testOrder.patientId}</p>
              </div>
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Date of Birth</p>
                <p className="text-gray-900">{testOrder.dateOfBirth}</p>
              </div>
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Contact</p>
                <p className="text-gray-900">{testOrder.phone}</p>
                <p className="text-gray-900">{testOrder.email}</p>
              </div>
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Address</p>
                <p className="text-gray-900 text-sm">{testOrder.address}</p>
              </div>
            </div>
          </div>
        </Card>

        {/* Order Info */}
        <Card>
          <div className="p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Order Information</h3>
            <div className="space-y-3">
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Test Type</p>
                <p className="font-semibold text-gray-900">{testOrder.testType}</p>
              </div>
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Status</p>
                <p className="text-lg font-bold text-green-600">{testOrder.status}</p>
              </div>
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Created</p>
                <p className="text-gray-900">
                  {testOrder.createdDate} by {testOrder.createdBy}
                </p>
              </div>
              <div>
                <p className="text-xs text-gray-600 uppercase tracking-wide">Run</p>
                <p className="text-gray-900">
                  {testOrder.runDate} by {testOrder.runBy}
                </p>
              </div>
            </div>
          </div>
        </Card>

        {/* Actions */}
        <Card>
          <div className="p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Actions</h3>
            <div className="space-y-2">
              <Button className="w-full bg-blue-600 hover:bg-blue-700">Edit Order</Button>
              <Button variant="outline" className="w-full bg-transparent">
                Print Results
              </Button>
              <Button variant="outline" className="w-full bg-transparent">
                Export Data
              </Button>
              <Button variant="outline" className="w-full text-red-600 bg-transparent">
                Delete Order
              </Button>
            </div>
          </div>
        </Card>
      </div>

      {/* Test Results */}
      {testOrder.status === "Completed" && (
        <Card className="mb-8">
          <div className="p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Test Results</h3>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b border-gray-200 bg-gray-50">
                    <th className="text-left py-3 px-4 font-semibold text-gray-700 text-sm">Parameter</th>
                    <th className="text-left py-3 px-4 font-semibold text-gray-700 text-sm">Result</th>
                    <th className="text-left py-3 px-4 font-semibold text-gray-700 text-sm">Unit</th>
                    <th className="text-left py-3 px-4 font-semibold text-gray-700 text-sm">Normal Range</th>
                    <th className="text-left py-3 px-4 font-semibold text-gray-700 text-sm">Status</th>
                  </tr>
                </thead>
                <tbody>
                  {testOrder.results.map((result, idx) => (
                    <tr key={idx} className="border-b border-gray-100 hover:bg-gray-50">
                      <td className="py-3 px-4 font-medium text-gray-900">{result.parameter}</td>
                      <td className="py-3 px-4 font-semibold text-gray-900">{result.value}</td>
                      <td className="py-3 px-4 text-gray-600">{result.unit}</td>
                      <td className="py-3 px-4 text-gray-600">{result.range}</td>
                      <td className="py-3 px-4">
                        <span className="text-xs font-medium px-2 py-1 rounded-full bg-green-100 text-green-800">
                          {result.status}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </Card>
      )}

      {/* Comments */}
      <Card>
        <div className="p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Comments</h3>

          <div className="space-y-4 mb-6">
            {comments.map((comment) => (
              <div key={comment.id} className="border-l-4 border-blue-600 pl-4">
                <div className="flex items-center justify-between mb-1">
                  <p className="font-semibold text-gray-900">{comment.author}</p>
                  <p className="text-xs text-gray-600">{comment.date}</p>
                </div>
                <p className="text-gray-700">{comment.text}</p>
              </div>
            ))}
          </div>

          <form onSubmit={handleAddComment} className="border-t pt-4">
            <textarea
              value={newComment}
              onChange={(e) => setNewComment(e.target.value)}
              placeholder="Add a comment..."
              rows={3}
              className="w-full px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 mb-2"
            />
            <Button type="submit" className="bg-blue-600 hover:bg-blue-700">
              Add Comment
            </Button>
          </form>
        </div>
      </Card>
    </div>
  )
}
