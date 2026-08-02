package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ClientProject(
    @PrimaryKey val id: String,
    val title: String,
    val serviceType: String, // e.g., "AI App Development", "Web Studio Pro", "Mobile App"
    val clientName: String,
    val clientEmail: String,
    val progressPercentage: Int, // 0 to 100
    val status: String, // "DISCOVERY", "DESIGN", "DEVELOPMENT", "TESTING", "DEPLOYED"
    val startDate: String,
    val estimatedCompletion: String,
    val totalAmount: Double,
    val depositPaid: Double,
    val currency: String = "USD",
    val livePreviewUrl: String,
    val repoUrl: String,
    val projectManager: String,
    val projectDescription: String
)

@Entity(tableName = "milestones")
data class ProjectMilestone(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val description: String,
    val status: String, // "COMPLETED", "IN_PROGRESS", "PENDING_APPROVAL", "UPCOMING"
    val dueDate: String,
    val completedDate: String? = null,
    val deliverableUrl: String? = null,
    val requiresClientApproval: Boolean = false,
    val isApprovedByClient: Boolean = false
)

@Entity(tableName = "project_updates")
data class ProjectUpdate(
    @PrimaryKey val id: String,
    val projectId: String,
    val authorName: String,
    val authorRole: String, // e.g., "Lead AI Engineer", "UI/UX Director", "System"
    val message: String,
    val timestamp: String,
    val updateType: String // "MILESTONE", "DELIVERABLE", "PAYMENT", "GENERAL"
)

@Entity(tableName = "booking_requests")
data class BookingRequest(
    @PrimaryKey val id: String,
    val serviceCategory: String,
    val packageTier: String,
    val preferredDate: String,
    val preferredTime: String,
    val clientName: String,
    val clientEmail: String,
    val clientPhone: String,
    val projectBrief: String,
    val budgetRange: String,
    val estimatedCost: Double,
    val status: String = "CONFIRMED", // "CONFIRMED", "IN_REVIEW", "COMPLETED"
    val createdAt: String
)

@Entity(tableName = "invoices")
data class PaymentInvoice(
    @PrimaryKey val id: String,
    val projectId: String,
    val invoiceNumber: String,
    val title: String,
    val amount: Double,
    val currency: String = "USD",
    val status: String, // "PAID", "PENDING", "OVERDUE"
    val dueDate: String,
    val paidDate: String? = null,
    val paymentMethod: String? = null, // "CARD", "BANK_TRANSFER", "PAYSTACK"
    val transactionRef: String? = null
)

@Entity(tableName = "portfolio_items")
data class PortfolioItem(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // "AI & ML", "Web Apps", "Mobile Apps", "UI/UX Design"
    val clientName: String,
    val summary: String,
    val description: String,
    val techStack: String, // Comma separated: "Kotlin, Gemini API, Compose"
    val liveUrl: String,
    val imageDrawableName: String,
    val impactMetrics: String, // e.g., "+350% Conversion, 50k Users"
    val isBookmarked: Boolean = false
)
