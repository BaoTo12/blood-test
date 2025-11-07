"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { TestOrdersList } from "@/components/test-orders/test-orders-list"
import { CreateTestOrderDialog } from "@/components/test-orders/create-test-order-dialog"

export default function TestOrdersPage() {
  const [showDialog, setShowDialog] = useState(false)
  const [testOrders, setTestOrders] = useState([
    {
      id: 1,
      patientName: "John Doe",
      patientId: "P001",
      age: 45,
      gender: "Male",
      testType: "CBC",
      status: "Completed",
      createdDate: "2024-10-10",
      createdBy: "Dr. Smith",
      runDate: "2024-10-10",
      runBy: "Tech Johnson",
    },
    {
      id: 2,
      patientName: "Jane Smith",
      patientId: "P002",
      age: 32,
      gender: "Female",
      testType: "WBC",
      status: "Processing",
      createdDate: "2024-10-11",
      createdBy: "Dr. Brown",
      runDate: "2024-10-11",
      runBy: "Tech Davis",
    },
    {
      id: 3,
      patientName: "Bob Johnson",
      patientId: "P003",
      age: 58,
      gender: "Male",
      testType: "RBC",
      status: "Pending",
      createdDate: "2024-10-11",
      createdBy: "Dr. Wilson",
      runDate: null,
      runBy: null,
    },
  ])

  const handleCreateOrder = (data: any) => {
    const newOrder = {
      id: testOrders.length + 1,
      ...data,
      status: "Pending",
      createdDate: new Date().toISOString().split("T")[0],
      createdBy: "Current User",
    }
    setTestOrders([...testOrders, newOrder])
    setShowDialog(false)
  }

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Test Orders</h1>
          <p className="text-gray-600 mt-2">Manage and track patient blood tests</p>
        </div>
        <Button className="bg-blue-600 hover:bg-blue-700" onClick={() => setShowDialog(true)}>
          Create Test Order
        </Button>
      </div>

      <TestOrdersList testOrders={testOrders} />

      <CreateTestOrderDialog open={showDialog} onOpenChange={setShowDialog} onCreate={handleCreateOrder} />
    </div>
  )
}
