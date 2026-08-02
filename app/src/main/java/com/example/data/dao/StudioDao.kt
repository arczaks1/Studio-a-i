package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BookingRequest
import com.example.data.model.ClientProject
import com.example.data.model.PaymentInvoice
import com.example.data.model.PortfolioItem
import com.example.data.model.ProjectMilestone
import com.example.data.model.ProjectUpdate
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {
    // Client Projects
    @Query("SELECT * FROM projects ORDER BY startDate DESC")
    fun getAllProjects(): Flow<List<ClientProject>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun getProjectById(id: String): Flow<ClientProject?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ClientProject)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ClientProject>)

    @Query("UPDATE projects SET progressPercentage = :percentage, status = :status WHERE id = :id")
    suspend fun updateProjectProgress(id: String, percentage: Int, status: String)

    // Milestones
    @Query("SELECT * FROM milestones WHERE projectId = :projectId ORDER BY id ASC")
    fun getMilestonesForProject(projectId: String): Flow<List<ProjectMilestone>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(milestones: List<ProjectMilestone>)

    @Query("UPDATE milestones SET isApprovedByClient = :isApproved, status = :status, completedDate = :completedDate WHERE id = :id")
    suspend fun updateMilestoneApproval(id: String, isApproved: Boolean, status: String, completedDate: String?)

    // Updates
    @Query("SELECT * FROM project_updates WHERE projectId = :projectId ORDER BY id DESC")
    fun getUpdatesForProject(projectId: String): Flow<List<ProjectUpdate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdate(update: ProjectUpdate)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdates(updates: List<ProjectUpdate>)

    // Bookings
    @Query("SELECT * FROM booking_requests ORDER BY createdAt DESC")
    fun getAllBookings(): Flow<List<BookingRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingRequest)

    // Invoices
    @Query("SELECT * FROM invoices ORDER BY id DESC")
    fun getAllInvoices(): Flow<List<PaymentInvoice>>

    @Query("SELECT * FROM invoices WHERE projectId = :projectId ORDER BY id DESC")
    fun getInvoicesForProject(projectId: String): Flow<List<PaymentInvoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: PaymentInvoice)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<PaymentInvoice>)

    @Query("UPDATE invoices SET status = 'PAID', paidDate = :paidDate, paymentMethod = :paymentMethod, transactionRef = :txRef WHERE id = :id")
    suspend fun markInvoiceAsPaid(id: String, paidDate: String, paymentMethod: String, txRef: String)

    // Portfolio
    @Query("SELECT * FROM portfolio_items ORDER BY id ASC")
    fun getAllPortfolioItems(): Flow<List<PortfolioItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortfolioItems(items: List<PortfolioItem>)

    @Query("UPDATE portfolio_items SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun toggleBookmark(id: String, isBookmarked: Boolean)
}
