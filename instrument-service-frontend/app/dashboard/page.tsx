"use client"

import { DashboardHeader } from "@/components/dashboard/header"
import { InstrumentStatus } from "@/components/dashboard/instrument-status"
import { RecentTests } from "@/components/dashboard/recent-tests"
import { SystemHealth } from "@/components/dashboard/system-health"

export default function DashboardPage() {
  return (
    <div className="p-8">
      <DashboardHeader />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        <InstrumentStatus />
        <SystemHealth />
      </div>

      <RecentTests />
    </div>
  )
}
