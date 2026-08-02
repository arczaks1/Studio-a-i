package com.example.data.repository

import com.example.data.dao.StudioDao
import com.example.data.model.BookingRequest
import com.example.data.model.ClientProject
import com.example.data.model.PaymentInvoice
import com.example.data.model.PortfolioItem
import com.example.data.model.ProjectMilestone
import com.example.data.model.ProjectUpdate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudioRepository(private val dao: StudioDao) {

    val projects: Flow<List<ClientProject>> = dao.getAllProjects()
    val bookings: Flow<List<BookingRequest>> = dao.getAllBookings()
    val invoices: Flow<List<PaymentInvoice>> = dao.getAllInvoices()
    val portfolioItems: Flow<List<PortfolioItem>> = dao.getAllPortfolioItems()

    fun getProjectById(id: String): Flow<ClientProject?> = dao.getProjectById(id)
    fun getMilestonesForProject(projectId: String): Flow<List<ProjectMilestone>> = dao.getMilestonesForProject(projectId)
    fun getUpdatesForProject(projectId: String): Flow<List<ProjectUpdate>> = dao.getUpdatesForProject(projectId)
    fun getInvoicesForProject(projectId: String): Flow<List<PaymentInvoice>> = dao.getInvoicesForProject(projectId)

    suspend fun seedInitialDataIfNeeded() {
        val currentPortfolio = dao.getAllPortfolioItems().firstOrNull()
        if (currentPortfolio.isNullOrEmpty()) {
            val initialPortfolio = listOf(
                PortfolioItem(
                    id = "p1",
                    title = "PayPulse - AI-Powered NeoBank App",
                    category = "Mobile Apps",
                    clientName = "PayPulse Global",
                    summary = "Android & iOS app built with Kotlin Compose and real-time fraud detection AI.",
                    description = "Comprehensive mobile banking platform featuring automated expense categorization, instant biometric authentication, custom dark layout, and automated budget forecasting.",
                    techStack = "Kotlin, Jetpack Compose, Gemini API, Room, Ktor",
                    liveUrl = "https://studioa.i.ng/case-studies/paypulse",
                    imageDrawableName = "img_portfolio_1_1785657013764",
                    impactMetrics = "+310% App Retention, 4.9 Star Rating",
                    isBookmarked = true
                ),
                PortfolioItem(
                    id = "p2",
                    title = "Nexus AI - Enterprise Intelligence Portal",
                    category = "AI & ML",
                    clientName = "Nexus Corp",
                    summary = "Enterprise dashboard with custom LLM analytics engine and real-time collaborative docs.",
                    description = "Custom Web Studio Pro portal integrated with multi-tenant permissions, automated AI workflow triggers, dark glassmorphic UI, and instant database querying.",
                    techStack = "React, Node.js, Gemini Pro, PostgreSQL, WebSockets",
                    liveUrl = "https://studioa.i.ng/case-studies/nexus-ai",
                    imageDrawableName = "img_portfolio_2_1785657024194",
                    impactMetrics = "10k Active Daily Users, 65% Time Saved",
                    isBookmarked = false
                ),
                PortfolioItem(
                    id = "p3",
                    title = "Studio A.I.NG Core Platform Showcase",
                    category = "Web Apps",
                    clientName = "Studio A.I.NG",
                    summary = "High-performance digital agency showcase platform with live client monitoring.",
                    description = "Designed for seamless client onboarding, live sprint monitoring, instant invoice settlements, and automated appointment scheduling.",
                    techStack = "Kotlin Compose, Android Native, Firebase, Room",
                    liveUrl = "https://studioa.i.ng",
                    imageDrawableName = "img_hero_studio_1785657003251",
                    impactMetrics = "100% Client Transparency, Instant Sync",
                    isBookmarked = true
                )
            )
            dao.insertPortfolioItems(initialPortfolio)
        }

        val currentProjects = dao.getAllProjects().firstOrNull()
        if (currentProjects.isNullOrEmpty()) {
            val initialProject = ClientProject(
                id = "PRJ-9021",
                title = "PayPulse - AI Fintech Mobile App",
                serviceType = "Mobile App + AI Integration",
                clientName = "PayPulse Global Ltd",
                clientEmail = "zaksadam@gmail.com",
                progressPercentage = 68,
                status = "DEVELOPMENT",
                startDate = "Aug 01, 2026",
                estimatedCompletion = "Aug 25, 2026",
                totalAmount = 12500.0,
                depositPaid = 5000.0,
                currency = "USD",
                livePreviewUrl = "https://studioa.i.ng/preview/paypulse-build",
                repoUrl = "https://github.com/studioaing/paypulse-android",
                projectManager = "Adam Zaks (Lead Architect)",
                projectDescription = "Next-generation Android app featuring real-time transaction AI categorization, bio-security, and instant peer payments."
            )
            dao.insertProject(initialProject)

            val initialMilestones = listOf(
                ProjectMilestone(
                    id = "m1",
                    projectId = "PRJ-9021",
                    title = "Architecture & Wireframes",
                    description = "Database schema, M3 design system setup, security audit, and wireframe prototypes.",
                    status = "COMPLETED",
                    dueDate = "Aug 05, 2026",
                    completedDate = "Aug 04, 2026",
                    deliverableUrl = "https://studioa.i.ng/deliverables/m1-wireframes",
                    requiresClientApproval = true,
                    isApprovedByClient = true
                ),
                ProjectMilestone(
                    id = "m2",
                    projectId = "PRJ-9021",
                    title = "Sprint 1: Core Biometric & Database Engine",
                    description = "Room Local Database setup, security keys, user onboarding flow, and auth integration.",
                    status = "COMPLETED",
                    dueDate = "Aug 12, 2026",
                    completedDate = "Aug 11, 2026",
                    deliverableUrl = "https://studioa.i.ng/deliverables/m2-core-engine",
                    requiresClientApproval = true,
                    isApprovedByClient = true
                ),
                ProjectMilestone(
                    id = "m3",
                    projectId = "PRJ-9021",
                    title = "Sprint 2: Gemini AI Financial Analytics",
                    description = "Integration of Gemini API for automatic transaction labeling and spending advice.",
                    status = "IN_PROGRESS",
                    dueDate = "Aug 18, 2026",
                    deliverableUrl = "https://studioa.i.ng/deliverables/m3-ai-demo",
                    requiresClientApproval = true,
                    isApprovedByClient = false
                ),
                ProjectMilestone(
                    id = "m4",
                    projectId = "PRJ-9021",
                    title = "Sprint 3: QA, Performance & Play Store Prep",
                    description = "End-to-end testing, memory optimization, final client signoff, and release build creation.",
                    status = "UPCOMING",
                    dueDate = "Aug 25, 2026",
                    requiresClientApproval = true,
                    isApprovedByClient = false
                )
            )
            dao.insertMilestones(initialMilestones)

            val initialUpdates = listOf(
                ProjectUpdate(
                    id = "u1",
                    projectId = "PRJ-9021",
                    authorName = "Adam Zaks",
                    authorRole = "Lead Architect",
                    message = "Sprint 2 is live! Gemini API integration complete for intelligent budget tagging. Ready for client preview.",
                    timestamp = "Today at 09:30 AM",
                    updateType = "MILESTONE"
                ),
                ProjectUpdate(
                    id = "u2",
                    projectId = "PRJ-9021",
                    authorName = "System Bot",
                    authorRole = "Studio Automation",
                    message = "Milestone 2 signed off by client. Invoice #INV-2026-02 generated.",
                    timestamp = "Aug 11, 2026",
                    updateType = "PAYMENT"
                ),
                ProjectUpdate(
                    id = "u3",
                    projectId = "PRJ-9021",
                    authorName = "Elena Rostova",
                    authorRole = "UI/UX Director",
                    message = "Dark theme palette updated with subtle glowing cyan accents for maximum contrast.",
                    timestamp = "Aug 08, 2026",
                    updateType = "DELIVERABLE"
                )
            )
            dao.insertUpdates(initialUpdates)

            val initialInvoices = listOf(
                PaymentInvoice(
                    id = "inv1",
                    projectId = "PRJ-9021",
                    invoiceNumber = "INV-2026-01",
                    title = "Initial Project Deposit (40%)",
                    amount = 5000.0,
                    currency = "USD",
                    status = "PAID",
                    dueDate = "Aug 02, 2026",
                    paidDate = "Aug 02, 2026",
                    paymentMethod = "PAYSTACK_SECURE",
                    transactionRef = "TXN-884920192"
                ),
                PaymentInvoice(
                    id = "inv2",
                    projectId = "PRJ-9021",
                    invoiceNumber = "INV-2026-02",
                    title = "Milestone 2 Signoff Payment (35%)",
                    amount = 4375.0,
                    currency = "USD",
                    status = "PENDING",
                    dueDate = "Aug 19, 2026"
                ),
                PaymentInvoice(
                    id = "inv3",
                    projectId = "PRJ-9021",
                    invoiceNumber = "INV-2026-03",
                    title = "Final Launch Settlement (25%)",
                    amount = 3125.0,
                    currency = "USD",
                    status = "PENDING",
                    dueDate = "Aug 26, 2026"
                )
            )
            dao.insertInvoices(initialInvoices)

            val initialBooking = BookingRequest(
                id = "b1",
                serviceCategory = "AI App Development",
                packageTier = "Professional",
                preferredDate = "Aug 14, 2026",
                preferredTime = "02:00 PM EST",
                clientName = "Zaks Adam",
                clientEmail = "zaksadam@gmail.com",
                clientPhone = "+1 (555) 234-5678",
                projectBrief = "Build a custom AI mobile client dashboard for studioa.i.ng with live project progress tracking and automated scheduling.",
                budgetRange = "$10,000 - $25,000",
                estimatedCost = 12500.0,
                status = "CONFIRMED",
                createdAt = "Aug 01, 2026"
            )
            dao.insertBooking(initialBooking)
        }
    }

    suspend fun createBooking(booking: BookingRequest) {
        dao.insertBooking(booking)
    }

    suspend fun approveMilestone(milestoneId: String, projectId: String, milestoneTitle: String) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        dao.updateMilestoneApproval(milestoneId, true, "COMPLETED", todayStr)

        val newUpdate = ProjectUpdate(
            id = "u_" + System.currentTimeMillis(),
            projectId = projectId,
            authorName = "Client Approval",
            authorRole = "Client Portal",
            message = "Approved milestone '$milestoneTitle'. Progress updated automatically.",
            timestamp = "Just now",
            updateType = "MILESTONE"
        )
        dao.insertUpdate(newUpdate)
    }

    suspend fun addProjectUpdate(projectId: String, author: String, role: String, message: String) {
        val update = ProjectUpdate(
            id = "u_" + System.currentTimeMillis(),
            projectId = projectId,
            authorName = author,
            authorRole = role,
            message = message,
            timestamp = "Just now",
            updateType = "GENERAL"
        )
        dao.insertUpdate(update)
    }

    suspend fun processPayment(invoiceId: String, paymentMethod: String): String {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        val txRef = "TXN-" + (100000000..999999999).random()

        dao.markInvoiceAsPaid(invoiceId, todayStr, paymentMethod, txRef)
        return txRef
    }

    suspend fun togglePortfolioBookmark(id: String, isBookmarked: Boolean) {
        dao.toggleBookmark(id, isBookmarked)
    }
}
