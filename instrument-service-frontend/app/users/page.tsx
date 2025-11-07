"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { UsersList } from "@/components/users/users-list"
import { AddUserDialog } from "@/components/users/add-user-dialog"

export default function UsersPage() {
  const [showDialog, setShowDialog] = useState(false)
  const [users, setUsers] = useState([
    {
      id: 1,
      name: "Dr. Sarah Johnson",
      email: "sarah.johnson@lab.com",
      role: "Administrator",
      status: "Active",
      joinDate: "2024-01-15",
      lastLogin: "2024-10-11 14:30",
    },
    {
      id: 2,
      name: "Dr. Michael Chen",
      email: "m.chen@lab.com",
      role: "Lab Manager",
      status: "Active",
      joinDate: "2024-02-20",
      lastLogin: "2024-10-11 13:45",
    },
    {
      id: 3,
      name: "Tech Lisa Davis",
      email: "lisa.davis@lab.com",
      role: "Lab Technician",
      status: "Active",
      joinDate: "2024-03-10",
      lastLogin: "2024-10-11 15:20",
    },
    {
      id: 4,
      name: "Service John Wilson",
      email: "j.wilson@lab.com",
      role: "Service User",
      status: "Inactive",
      joinDate: "2024-04-05",
      lastLogin: "2024-09-20 10:15",
    },
  ])

  const handleAddUser = (data: any) => {
    const newUser = {
      id: users.length + 1,
      ...data,
      status: "Active",
      joinDate: new Date().toISOString().split("T")[0],
      lastLogin: "Never",
    }
    setUsers([...users, newUser])
    setShowDialog(false)
  }

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">User Management</h1>
          <p className="text-gray-600 mt-2">Manage system users and their roles</p>
        </div>
        <Button className="bg-blue-600 hover:bg-blue-700" onClick={() => setShowDialog(true)}>
          Add User
        </Button>
      </div>

      <UsersList users={users} />

      <AddUserDialog open={showDialog} onOpenChange={setShowDialog} onAdd={handleAddUser} />
    </div>
  )
}
