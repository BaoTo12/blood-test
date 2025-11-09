import type React from "react"
import type { Metadata } from "next"
import "./globals.css"
import { ClientLayout } from "./ClientLayout"

export const metadata: Metadata = {
  title: "Instrument Service Management",
  description: "Laboratory instrument management system",
    generator: 'v0.app'
}

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html lang="en">
      <body className="antialiased">
        <ClientLayout>{children}</ClientLayout>
      </body>
    </html>
  )
}
