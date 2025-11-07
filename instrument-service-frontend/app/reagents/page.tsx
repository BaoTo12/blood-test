"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { ReagentsList } from "@/components/reagents/reagents-list"
import { AddReagentDialog } from "@/components/reagents/add-reagent-dialog"

export default function ReagentsPage() {
  const [showDialog, setShowDialog] = useState(false)
  const [reagents, setReagents] = useState([
    {
      id: 1,
      name: "Diluent",
      vendor: "Sysmex",
      lotNumber: "LOT-2024-001",
      quantity: 500,
      unit: "ml",
      expirationDate: "2025-10-10",
      status: "In Use",
      installDate: "2024-10-01",
    },
    {
      id: 2,
      name: "Lysing",
      vendor: "Sysmex",
      lotNumber: "LOT-2024-002",
      quantity: 250,
      unit: "ml",
      expirationDate: "2025-12-15",
      status: "In Use",
      installDate: "2024-09-15",
    },
    {
      id: 3,
      name: "Staining",
      vendor: "Beckman Coulter",
      lotNumber: "LOT-2024-003",
      quantity: 100,
      unit: "ml",
      expirationDate: "2025-08-20",
      status: "Not In Use",
      installDate: "2024-10-05",
    },
  ])

  const handleAddReagent = (data: any) => {
    const newReagent = {
      id: reagents.length + 1,
      ...data,
      installDate: new Date().toISOString().split("T")[0],
    }
    setReagents([...reagents, newReagent])
    setShowDialog(false)
  }

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Reagents Management</h1>
          <p className="text-gray-600 mt-2">Track and manage laboratory reagents</p>
        </div>
        <Button className="bg-blue-600 hover:bg-blue-700" onClick={() => setShowDialog(true)}>
          Add Reagent
        </Button>
      </div>

      <ReagentsList reagents={reagents} />

      <AddReagentDialog open={showDialog} onOpenChange={setShowDialog} onAdd={handleAddReagent} />
    </div>
  )
}
