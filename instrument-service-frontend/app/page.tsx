import Link from "next/link"
import { Button } from "@/components/ui/button"

export default function Home() {
  return (
    <main className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
      {/* Navigation */}
      <nav className="flex items-center justify-between px-6 py-4 bg-white shadow-sm">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 bg-gradient-to-br from-blue-600 to-purple-600 rounded-lg flex items-center justify-center text-white font-bold">
            IS
          </div>
          <span className="text-xl font-bold text-gray-900">Instrument Service</span>
        </div>
        <div className="flex gap-3">
          <Link href="/login">
            <Button variant="outline">Sign In</Button>
          </Link>
          <Link href="/login">
            <Button className="bg-blue-600 hover:bg-blue-700">Get Started</Button>
          </Link>
        </div>
      </nav>

      {/* Hero Section */}
      <section className="px-6 py-20 text-center">
        <h1 className="text-5xl font-bold text-gray-900 mb-6">
          Laboratory Instrument{" "}
          <span className="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
            Management System
          </span>
        </h1>
        <p className="text-xl text-gray-600 mb-12 max-w-2xl mx-auto">
          Streamline your laboratory operations with real-time instrument monitoring, test order management, and reagent
          tracking.
        </p>
        <div className="flex gap-4 justify-center">
          <Link href="/login">
            <Button size="lg" className="bg-blue-600 hover:bg-blue-700">
              Start Now
            </Button>
          </Link>
          <Button size="lg" variant="outline">
            Learn More
          </Button>
        </div>
      </section>

      {/* Features */}
      <section className="px-6 py-16 max-w-6xl mx-auto">
        <h2 className="text-3xl font-bold text-center mb-12 text-gray-900">Key Features</h2>
        <div className="grid md:grid-cols-3 gap-8">
          {[
            {
              title: "Real-Time Monitoring",
              description:
                "Monitor instrument status, reagent levels, and test progress in real-time with live dashboards.",
              icon: "📊",
            },
            {
              title: "Test Order Management",
              description:
                "Create, track, and manage blood test orders with automated status updates and notifications.",
              icon: "📋",
            },
            {
              title: "Reagent Tracking",
              description:
                "Track reagent inventory, usage history, and vendor information for compliance and audit trails.",
              icon: "🧪",
            },
            {
              title: "Multi-User Access",
              description:
                "Role-based access control for administrators, lab managers, service users, and lab technicians.",
              icon: "👥",
            },
            {
              title: "Reporting & Export",
              description: "Generate comprehensive reports and export data to Excel and PDF formats.",
              icon: "📄",
            },
            {
              title: "Audit Logging",
              description: "Complete audit trails for all system actions ensuring compliance and accountability.",
              icon: "📝",
            },
          ].map((feature, idx) => (
            <div
              key={idx}
              className="bg-white p-6 rounded-lg shadow-sm border border-gray-200 hover:shadow-md transition"
            >
              <div className="text-4xl mb-4">{feature.icon}</div>
              <h3 className="text-lg font-semibold text-gray-900 mb-2">{feature.title}</h3>
              <p className="text-gray-600">{feature.description}</p>
            </div>
          ))}
        </div>
      </section>
    </main>
  )
}
