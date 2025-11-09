"use client"

import type React from "react"
import { useState, useEffect } from "react"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"

interface AddInstrumentDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onAdd: (data: any) => void
}

export function AddInstrumentDialog({ open, onOpenChange, onAdd }: AddInstrumentDialogProps) {
  const [formData, setFormData] = useState({
    name: "",
    model: "",
    status: "Ready",
    lastCalibration: new Date().toISOString().split("T")[0],
    nextMaintenance: "",
  })

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === "Escape" && open) {
        onOpenChange(false)
      }
    }

    if (open) {
      window.addEventListener("keydown", handleKeyDown)
      return () => window.removeEventListener("keydown", handleKeyDown)
    }
  }, [open, onOpenChange])

  const calculateMaintenanceDate = () => {
    const today = new Date()
    const nextMaintenance = new Date(today.getFullYear(), today.getMonth() + 6, today.getDate())
    return nextMaintenance.toISOString().split("T")[0]
  }

  const handleOpenChange = (newOpen: boolean) => {
    if (newOpen && !formData.nextMaintenance) {
      setFormData((prev) => ({
        ...prev,
        nextMaintenance: calculateMaintenanceDate(),
      }))
    }
    onOpenChange(newOpen)
  }

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    onAdd(formData)
    setFormData({
      name: "",
      model: "",
      status: "Ready",
      lastCalibration: new Date().toISOString().split("T")[0],
      nextMaintenance: "",
    })
  }

  if (!open) return null

  return (
    <>
      <div
        className="fixed inset-0 bg-gradient-to-b from-transparent to-white bg-opacity-40 flex items-center justify-center z-50 p-4 backdrop-blur-sm"
        onClick={() => onOpenChange(false)}
      />

      <div className="fixed inset-0 flex items-center justify-center z-50 p-4 pointer-events-none">
        <Card className="w-full max-w-md pointer-events-auto">
          <div className="p-6">
            <h2 className="text-2xl font-bold text-gray-900 mb-6">Add New Instrument</h2>

            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-900 mb-2">Instrument Name</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  placeholder="e.g., Sysmex XN-Series #1"
                  className="w-full px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-500"
                  required
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-900 mb-2">Model</label>
                <input
                  type="text"
                  value={formData.model}
                  onChange={(e) => setFormData({ ...formData, model: e.target.value })}
                  placeholder="e.g., XN-1000"
                  className="w-full px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-500"
                  required
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-900 mb-2">Initial Status</label>
                <select
                  value={formData.status}
                  onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                  className="w-full px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-500"
                >
                  <option>Ready</option>
                  <option>Maintenance</option>
                  <option>Inactive</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-900 mb-2">
                  Next Maintenance <span className="text-xs text-gray-600">(Auto-calculated to +6 months)</span>
                </label>
                <input
                  type="date"
                  value={formData.nextMaintenance}
                  onChange={(e) => setFormData({ ...formData, nextMaintenance: e.target.value })}
                  className="w-full px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-500"
                  required
                />
              </div>

              <div className="flex gap-3 pt-4">
                <Button
                  type="button"
                  variant="outline"
                  className="flex-1 bg-transparent"
                  onClick={() => onOpenChange(false)}
                >
                  Cancel
                </Button>
                <Button type="submit" className="flex-1 bg-red-600 hover:bg-red-700">
                  Add Instrument
                </Button>
              </div>
            </form>
          </div>
        </Card>
      </div>
    </>
  )
}
