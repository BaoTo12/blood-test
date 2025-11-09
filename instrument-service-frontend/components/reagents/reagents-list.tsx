"use client"

import { Card } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { useState, useEffect, useRef, useCallback, useMemo } from "react"

interface Reagent {
  id: number
  name: string
  vendor: string
  lotNumber: string
  quantity: number
  unit: string
  expirationDate: string
  status: string
  installDate: string
}

interface ReagentsListProps {
  reagents: Reagent[]
}

const ITEMS_PER_LOAD = 6

export function ReagentsList({ reagents }: ReagentsListProps) {
  const [filter, setFilter] = useState("all")
  const [displayedItems, setDisplayedItems] = useState<Reagent[]>([])
  const [hasMore, setHasMore] = useState(true)
  const observerTarget = useRef<HTMLDivElement>(null)

  const filteredReagents = useMemo(
    () => (filter === "all" ? reagents : reagents.filter((r) => r.status === filter)),
    [filter, reagents],
  )

  const isExpiringSoon = (date: string) => {
    const expiry = new Date(date)
    const today = new Date()
    const daysUntilExpiry = Math.ceil((expiry.getTime() - today.getTime()) / (1000 * 60 * 60 * 24))
    return daysUntilExpiry <= 30 && daysUntilExpiry > 0
  }

  const isExpired = (date: string) => {
    return new Date(date) < new Date()
  }

  useEffect(() => {
    setDisplayedItems(filteredReagents.slice(0, ITEMS_PER_LOAD))
    setHasMore(filteredReagents.length > ITEMS_PER_LOAD)
  }, [filteredReagents])

  const loadMore = useCallback(() => {
    setDisplayedItems((prev) => {
      const nextIndex = prev.length
      const newItems = filteredReagents.slice(nextIndex, nextIndex + ITEMS_PER_LOAD)
      setHasMore(nextIndex + ITEMS_PER_LOAD < filteredReagents.length)
      return [...prev, ...newItems]
    })
  }, [filteredReagents])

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
        {["all", "In Use", "Not In Use"].map((status) => (
          <button
            key={status}
            onClick={() => setFilter(status)}
            className={`px-4 py-2 rounded-lg font-medium transition ${
              filter === status ? "bg-red-600 text-white" : "bg-gray-200 text-gray-700 hover:bg-gray-300"
            }`}
          >
            {status}
          </button>
        ))}
      </div>

      {/* Reagents Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {displayedItems.map((reagent) => (
          <Card key={reagent.id} className="overflow-hidden hover:shadow-lg transition">
            <div className="p-6">
              <div className="flex items-start justify-between mb-4">
                <div className="flex-1">
                  <h3 className="text-lg font-semibold text-gray-900">{reagent.name}</h3>
                  <p className="text-sm text-gray-600">{reagent.vendor}</p>
                </div>
                <span
                  className={`px-3 py-1 rounded-full text-xs font-semibold ${
                    reagent.status === "In Use" ? "bg-green-100 text-green-800" : "bg-gray-100 text-gray-800"
                  }`}
                >
                  {reagent.status}
                </span>
              </div>

              <div className="space-y-2 mb-4">
                <div className="flex justify-between">
                  <span className="text-sm text-gray-600">Lot Number</span>
                  <span className="font-mono text-sm font-medium">{reagent.lotNumber}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-sm text-gray-600">Quantity</span>
                  <span className="font-medium">
                    {reagent.quantity} {reagent.unit}
                  </span>
                </div>
                <div className="flex justify-between">
                  <span className="text-sm text-gray-600">Installed</span>
                  <span className="text-sm">{reagent.installDate}</span>
                </div>
              </div>

              <div
                className={`p-3 rounded-lg mb-4 ${
                  isExpired(reagent.expirationDate)
                    ? "bg-red-50 border border-red-200"
                    : isExpiringSoon(reagent.expirationDate)
                      ? "bg-yellow-50 border border-yellow-200"
                      : "bg-green-50 border border-green-200"
                }`}
              >
                <p className="text-xs text-gray-600 mb-1">Expiration Date</p>
                <p
                  className={`font-semibold ${
                    isExpired(reagent.expirationDate)
                      ? "text-red-700"
                      : isExpiringSoon(reagent.expirationDate)
                        ? "text-yellow-700"
                        : "text-green-700"
                  }`}
                >
                  {reagent.expirationDate}
                </p>
              </div>

              <div className="flex gap-2">
                <Button variant="outline" className="flex-1 text-sm bg-transparent">
                  Edit
                </Button>
                <Button variant="outline" className="flex-1 text-sm text-red-600 bg-transparent">
                  Remove
                </Button>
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
            <p className="text-gray-600 text-lg">No reagents found</p>
          </div>
        </Card>
      )}

      <div className="text-sm text-gray-600 text-center">
        Showing {displayedItems.length} of {filteredReagents.length} reagents
      </div>
    </div>
  )
}
