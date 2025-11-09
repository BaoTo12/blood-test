"use client"

import Link from "next/link"
import { usePathname } from "next/navigation"
import { X } from "lucide-react"

interface SidebarProps {
  open: boolean
  onToggle: (open: boolean) => void
}

export function Sidebar({ open, onToggle }: SidebarProps) {
  const pathname = usePathname()

  const menuItems = [
    { href: "/dashboard", label: "Dashboard", icon: "📊" },
    { href: "/instruments", label: "Instruments", icon: "🔬" },
    { href: "/test-orders", label: "Test Orders", icon: "📋" },
    { href: "/reagents", label: "Reagents", icon: "🧪" },
    { href: "/analytics", label: "Analytics", icon: "📈" },
    { href: "/configurations", label: "Configurations", icon: "⚙️" },
    { href: "/users", label: "Users", icon: "👥" },
    { href: "/event-logs", label: "Event Logs", icon: "📝" },
  ]

  return (
    <>
      {/* Mobile overlay */}
      {open && <div className="fixed inset-0 bg-black bg-opacity-50 z-40 lg:hidden" onClick={() => onToggle(false)} />}

      {/* Sidebar */}
      <aside
        className={`${
          open ? "translate-x-0" : "-translate-x-full"
        } fixed lg:relative lg:translate-x-0 w-64 h-screen bg-white shadow-lg z-50 transition-transform duration-300`}
      >
        <div className="p-6 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 bg-gradient-to-br from-blue-600 to-purple-600 rounded-lg flex items-center justify-center text-white font-bold">
              IS
            </div>
            <span className="font-bold text-gray-900">Instrument Service</span>
          </div>
          <button onClick={() => onToggle(false)} className="lg:hidden p-1 hover:bg-gray-100 rounded">
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="px-4 space-y-2">
          {menuItems.map((item) => (
            <Link
              key={item.href}
              href={item.href}
              className={`flex items-center gap-3 px-4 py-3 rounded-lg transition ${
                pathname === item.href ? "bg-blue-50 text-blue-600 font-semibold" : "text-gray-700 hover:bg-gray-50"
              }`}
            >
              <span className="text-lg">{item.icon}</span>
              <span>{item.label}</span>
            </Link>
          ))}
        </nav>

        <div className="absolute bottom-0 left-0 right-0 p-4 border-t">
          <button className="w-full px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg text-sm">Logout</button>
        </div>
      </aside>
    </>
  )
}
