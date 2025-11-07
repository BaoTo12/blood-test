"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { InstrumentsList } from "@/components/instruments/instruments-list"
import { AddInstrumentDialog } from "@/components/instruments/add-instrument-dialog"

export default function InstrumentsPage() {
  const [showDialog, setShowDialog] = useState(false)
  const [instruments, setInstruments] = useState([
    {
      id: 1,
      name: "Sysmex XN-Series #1",
      model: "XN-1000",
      status: "Ready",
      reagentsLevel: 85,
      lastCalibration: "2024-10-05",
      nextMaintenance: "2024-11-05",
    },
    {
      id: 2,
      name: "Beckman Coulter DxH #1",
      model: "DxH 900",
      status: "Processing",
      reagentsLevel: 45,
      lastCalibration: "2024-10-08",
      nextMaintenance: "2024-11-08",
    },
    {
      id: 3,
      name: "Abbott CELL-DYN #1",
      model: "CELL-DYN Ruby",
      status: "Maintenance",
      reagentsLevel: 10,
      lastCalibration: "2024-09-28",
      nextMaintenance: "2024-10-28",
    },
  ])

  const handleAddInstrument = (data: any) => {
    const newInstrument = {
      id: instruments.length + 1,
      ...data,
      reagentsLevel: 100,
    }
    setInstruments([...instruments, newInstrument])
    setShowDialog(false)
  }

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Instruments</h1>
          <p className="text-gray-600 mt-2">Manage and monitor laboratory instruments</p>
        </div>
        <Button className="bg-blue-600 hover:bg-blue-700" onClick={() => setShowDialog(true)}>
          Add Instrument
        </Button>
      </div>

      <InstrumentsList instruments={instruments} />

      <AddInstrumentDialog open={showDialog} onOpenChange={setShowDialog} onAdd={handleAddInstrument} />
    </div>
  )
}
