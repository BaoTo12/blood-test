"use client"

import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { useState, useEffect, useRef, useCallback, useMemo } from "react"
import Link from "next/link"

interface Instrument {
  id: number
  name: string
  model: string
  status: string
  reagentsLevel: number
  lastCalibration: string
  nextMaintenance: string
}

interface InstrumentsListProps {
  instruments: Instrument[]
}

const ITEMS_PER_LOAD = 6

export function InstrumentsList({ instruments }: InstrumentsListProps) {
  const [filter, setFilter] = useState("all")
  const [displayedItems, setDisplayedItems] = useState<Instrument[]>([])
  const [hasMore, setHasMore] = useState(true)
  const observerTarget = useRef<HTMLDivElement>(null)

  const statusColors = {
    Ready: "bg-green-100 text-green-800",
    Processing: "bg-blue-100 text-blue-800",
    Maintenance: "bg-yellow-100 text-yellow-800",
    Error: "bg-red-100 text-red-800",
    Inactive: "bg-gray-100 text-gray-800",
  }

  const filteredInstruments = useMemo(
    () => (filter === "all" ? instruments : instruments.filter((i) => i.status.toLowerCase() === filter.toLowerCase())),
    [filter, instruments],
  )

  useEffect(() => {
    setDisplayedItems(filteredInstruments.slice(0, ITEMS_PER_LOAD))
    setHasMore(filteredInstruments.length > ITEMS_PER_LOAD)
  }, [filteredInstruments])

  const loadMore = useCallback(() => {
    setDisplayedItems((prev) => {
      const nextIndex = prev.length
      const newItems = filteredInstruments.slice(nextIndex, nextIndex + ITEMS_PER_LOAD)
      setHasMore(nextIndex + ITEMS_PER_LOAD < filteredInstruments.length)
      return [...prev, ...newItems]
    })
  }, [filteredInstruments])

  useEffect(() => {
    if (!observerTarget.current) return

    const observer = new IntersectionObserver(
      (entries) => {
        if (entries[0].isIntersecting && hasMore) {
          loadMore()
        }
      },
      { threshold: 0.1 },
    )

    observer.observe(observerTarget.current)
    return () => observer.disconnect()
  }, [hasMore, loadMore])

  return (
    <div className="space-y-6">
      {/* Filters */}
      <div className="flex gap-2 flex-wrap">
        {["all", "Ready", "Processing", "Maintenance", "Error"].map((status) => (
          <button
            key={status}
            onClick={() => setFilter(status)}
            className={`px-4 py-2 rounded-lg font-medium transition ${
              filter === status ? "bg-red-600 text-white" : "bg-gray-200 text-gray-700 hover:bg-gray-300"
            }`}
          >
            {status.charAt(0).toUpperCase() + status.slice(1)}
          </button>
        ))}
      </div>

      {/* Instruments Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {displayedItems.map((instrument) => (
          <Card key={instrument.id} className="overflow-hidden hover:shadow-lg transition">
            <div className="p-6">
              <div className="flex items-start justify-between mb-4">
                <div className="flex-1">
                  <h3 className="text-lg font-semibold text-gray-900">{instrument.name}</h3>
                  <p className="text-sm text-gray-600">{instrument.model}</p>
                </div>
                <span
                  className={`px-3 py-1 rounded-full text-sm font-medium ${statusColors[instrument.status as keyof typeof statusColors]}`}
                >
                  {instrument.status}
                </span>
              </div>

              {/* Reagents Level */}
              <div className="mb-4">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm font-medium text-gray-700">Reagent Level</span>
                  <span className="text-sm font-semibold text-gray-900">{instrument.reagentsLevel}%</span>
                </div>
                <div className="w-full bg-gray-200 rounded-full h-2">
                  <div
                    className={`h-2 rounded-full transition ${
                      instrument.reagentsLevel > 60
                        ? "bg-green-500"
                        : instrument.reagentsLevel > 30
                          ? "bg-yellow-500"
                          : "bg-red-500"
                    }`}
                    style={{ width: `${instrument.reagentsLevel}%` }}
                  />
                </div>
              </div>

              {/* Info Grid */}
              <div className="grid grid-cols-2 gap-4 mb-4">
                <div className="bg-gray-50 p-3 rounded-lg">
                  <p className="text-xs text-gray-600">Last Calibration</p>
                  <p className="text-sm font-semibold text-gray-900">{instrument.lastCalibration}</p>
                </div>
                <div className="bg-gray-50 p-3 rounded-lg">
                  <p className="text-xs text-gray-600">Next Maintenance</p>
                  <p className="text-sm font-semibold text-gray-900">{instrument.nextMaintenance}</p>
                </div>
              </div>

              {/* Actions */}
              <div className="flex gap-2">
                <Link href={`/instruments/${instrument.id}`} className="flex-1">
                  <Button variant="outline" className="w-full bg-transparent">
                    View Details
                  </Button>
                </Link>
                <Button className="bg-red-600 hover:bg-red-700">Manage</Button>
              </div>
            </div>
          </Card>
        ))}
      </div>

      {/* Intersection observer target */}
      {hasMore && <div ref={observerTarget} className="h-4" />}

      {displayedItems.length === 0 && (
        <Card className="p-12">
          <div className="text-center">
            <p className="text-gray-600 text-lg">No instruments found</p>
          </div>
        </Card>
      )}

      <div className="text-sm text-gray-600 text-center">
        Showing {displayedItems.length} of {filteredInstruments.length} instruments
      </div>
    </div>
  )
}
