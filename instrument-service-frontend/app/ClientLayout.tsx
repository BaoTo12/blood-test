"use client"

import type React from "react"
import { usePathname } from "next/navigation"
import { Sidebar } from "@/components/layout/sidebar"
import { Header } from "@/components/layout/header"

export function ClientLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const pathname = usePathname()
  const isLoginPage = pathname === "/login"

  if (isLoginPage) {
    return <div>{children}</div>
  }

  return (
    <div className="flex h-screen bg-gray-50">
      <Sidebar open={true} onToggle={() => {}} />
      <div className="flex-1 flex flex-col overflow-hidden">
        <Header onMenuClick={() => {}} />
        <main className="flex-1 overflow-auto">{children}</main>
      </div>
    </div>
  )
}
