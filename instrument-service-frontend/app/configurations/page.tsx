"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"

export default function ConfigurationsPage() {
  const [configs, setConfigs] = useState([
    {
      id: 1,
      name: "Lockout Policy",
      description: "Number of failed login attempts before account lockout",
      value: "5 times",
      category: "Security",
    },
    {
      id: 2,
      name: "Session Timeout",
      description: "Duration of user session inactivity",
      value: "15 minutes",
      category: "Security",
    },
    {
      id: 3,
      name: "Password Expiry",
      description: "Password expiration period",
      value: "90 days",
      category: "Security",
    },
    {
      id: 4,
      name: "AI Auto Review",
      description: "Enable automated test result review",
      value: "Off",
      category: "System",
    },
    {
      id: 5,
      name: "Automatic Deactivation",
      description: "Deactivate inactive accounts",
      value: "30 days",
      category: "System",
    },
  ])

  const [editingId, setEditingId] = useState<number | null>(null)
  const [editValue, setEditValue] = useState("")

  const handleEdit = (config: any) => {
    setEditingId(config.id)
    setEditValue(config.value)
  }

  const handleSave = (id: number) => {
    setConfigs(configs.map((c) => (c.id === id ? { ...c, value: editValue } : c)))
    setEditingId(null)
  }

  return (
    <div className="p-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">System Configurations</h1>
        <p className="text-gray-600 mt-2">Manage system-wide settings and policies</p>
      </div>

      <div className="space-y-6">
        {/* Security Configurations */}
        <div>
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Security Settings</h2>
          <div className="space-y-4">
            {configs
              .filter((c) => c.category === "Security")
              .map((config) => (
                <Card key={config.id} className="p-6">
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <h3 className="font-semibold text-gray-900">{config.name}</h3>
                      <p className="text-sm text-gray-600 mt-1">{config.description}</p>
                    </div>
                    <div className="flex items-center gap-3">
                      {editingId === config.id ? (
                        <>
                          <input
                            type="text"
                            value={editValue}
                            onChange={(e) => setEditValue(e.target.value)}
                            className="px-4 py-2 border border-gray-200 rounded-lg"
                          />
                          <Button className="bg-blue-600 hover:bg-blue-700" onClick={() => handleSave(config.id)}>
                            Save
                          </Button>
                        </>
                      ) : (
                        <>
                          <div className="text-right">
                            <p className="font-semibold text-gray-900">{config.value}</p>
                          </div>
                          <Button variant="outline" onClick={() => handleEdit(config)}>
                            Edit
                          </Button>
                        </>
                      )}
                    </div>
                  </div>
                </Card>
              ))}
          </div>
        </div>

        {/* System Configurations */}
        <div>
          <h2 className="text-xl font-semibold text-gray-900 mb-4">System Settings</h2>
          <div className="space-y-4">
            {configs
              .filter((c) => c.category === "System")
              .map((config) => (
                <Card key={config.id} className="p-6">
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <h3 className="font-semibold text-gray-900">{config.name}</h3>
                      <p className="text-sm text-gray-600 mt-1">{config.description}</p>
                    </div>
                    <div className="flex items-center gap-3">
                      {editingId === config.id ? (
                        <>
                          <input
                            type="text"
                            value={editValue}
                            onChange={(e) => setEditValue(e.target.value)}
                            className="px-4 py-2 border border-gray-200 rounded-lg"
                          />
                          <Button className="bg-blue-600 hover:bg-blue-700" onClick={() => handleSave(config.id)}>
                            Save
                          </Button>
                        </>
                      ) : (
                        <>
                          <div className="text-right">
                            <p className="font-semibold text-gray-900">{config.value}</p>
                          </div>
                          <Button variant="outline" onClick={() => handleEdit(config)}>
                            Edit
                          </Button>
                        </>
                      )}
                    </div>
                  </div>
                </Card>
              ))}
          </div>
        </div>
      </div>
    </div>
  )
}
