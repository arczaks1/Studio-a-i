package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.StudioDatabase
import com.example.data.model.BookingRequest
import com.example.data.model.ClientProject
import com.example.data.model.PaymentInvoice
import com.example.data.model.PortfolioItem
import com.example.data.model.ProjectMilestone
import com.example.data.model.ProjectUpdate
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudioRepository

    val projects: StateFlow<List<ClientProject>>
    val portfolioItems: StateFlow<List<PortfolioItem>>
    val bookings: StateFlow<List<BookingRequest>>
    val invoices: StateFlow<List<PaymentInvoice>>

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _selectedProjectId = MutableStateFlow("PRJ-9021")
    val selectedProjectId: StateFlow<String> = _selectedProjectId.asStateFlow()

    private val _portfolioFilter = MutableStateFlow("ALL")
    val portfolioFilter: StateFlow<String> = _portfolioFilter.asStateFlow()

    val filteredPortfolioItems: StateFlow<List<PortfolioItem>>

    val activeProject: StateFlow<ClientProject?>
    val projectMilestones: StateFlow<List<ProjectMilestone>>
    val projectUpdates: StateFlow<List<ProjectUpdate>>
    val projectInvoices: StateFlow<List<PaymentInvoice>>

    // Dialog & Flow States
    private val _selectedPortfolioItem = MutableStateFlow<PortfolioItem?>(null)
    val selectedPortfolioItem: StateFlow<PortfolioItem?> = _selectedPortfolioItem.asStateFlow()

    private val _bookingSuccessRequest = MutableStateFlow<BookingRequest?>(null)
    val bookingSuccessRequest: StateFlow<BookingRequest?> = _bookingSuccessRequest.asStateFlow()

    private val _paymentModalInvoice = MutableStateFlow<PaymentInvoice?>(null)
    val paymentModalInvoice: StateFlow<PaymentInvoice?> = _paymentModalInvoice.asStateFlow()

    private val _paymentSuccessRef = MutableStateFlow<String?>(null)
    val paymentSuccessRef: StateFlow<String?> = _paymentSuccessRef.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        val database = StudioDatabase.getDatabase(application)
        repository = StudioRepository(database.studioDao())

        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }

        projects = repository.projects.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        portfolioItems = repository.portfolioItems.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        bookings = repository.bookings.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        invoices = repository.invoices.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        filteredPortfolioItems = combine(portfolioItems, _portfolioFilter) { items, filter ->
            if (filter == "ALL") items
            else items.filter { it.category.equals(filter, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        activeProject = _selectedProjectId.flatMapLatest { id ->
            repository.getProjectById(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        projectMilestones = _selectedProjectId.flatMapLatest { id ->
            repository.getMilestonesForProject(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        projectUpdates = _selectedProjectId.flatMapLatest { id ->
            repository.getUpdatesForProject(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        projectInvoices = _selectedProjectId.flatMapLatest { id ->
            repository.getInvoicesForProject(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun selectProject(projectId: String) {
        _selectedProjectId.value = projectId
    }

    fun setPortfolioFilter(category: String) {
        _portfolioFilter.value = category
    }

    fun selectPortfolioItem(item: PortfolioItem?) {
        _selectedPortfolioItem.value = item
    }

    fun toggleBookmark(item: PortfolioItem) {
        viewModelScope.launch {
            repository.togglePortfolioBookmark(item.id, !item.isBookmarked)
        }
    }

    fun submitBooking(
        serviceCategory: String,
        packageTier: String,
        preferredDate: String,
        preferredTime: String,
        name: String,
        email: String,
        phone: String,
        brief: String,
        budget: String,
        estimatedCost: Double
    ) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val booking = BookingRequest(
                id = "BKG-" + (1000..9999).random(),
                serviceCategory = serviceCategory,
                packageTier = packageTier,
                preferredDate = preferredDate,
                preferredTime = preferredTime,
                clientName = name,
                clientEmail = email,
                clientPhone = phone,
                projectBrief = brief,
                budgetRange = budget,
                estimatedCost = estimatedCost,
                status = "CONFIRMED",
                createdAt = dateFormat.format(Date())
            )
            repository.createBooking(booking)
            _bookingSuccessRequest.value = booking
            showToast("Booking Confirmed! Studio A.I.NG team will contact you.")
        }
    }

    fun dismissBookingSuccess() {
        _bookingSuccessRequest.value = null
    }

    fun approveMilestone(milestone: ProjectMilestone) {
        viewModelScope.launch {
            repository.approveMilestone(milestone.id, milestone.projectId, milestone.title)
            showToast("Milestone '${milestone.title}' Approved!")
        }
    }

    fun postClientMessage(message: String) {
        if (message.isBlank()) return
        val projId = _selectedProjectId.value
        viewModelScope.launch {
            repository.addProjectUpdate(
                projectId = projId,
                author = "Client",
                role = "Project Owner",
                message = message
            )
            showToast("Feedback sent to Studio team!")
        }
    }

    fun openPaymentModal(invoice: PaymentInvoice) {
        _paymentModalInvoice.value = invoice
    }

    fun closePaymentModal() {
        _paymentModalInvoice.value = null
    }

    fun processPayment(invoice: PaymentInvoice, paymentMethod: String) {
        viewModelScope.launch {
            val txRef = repository.processPayment(invoice.id, paymentMethod)
            _paymentSuccessRef.value = txRef
            _paymentModalInvoice.value = null
            showToast("Payment Successful! Invoice marked as paid.")
        }
    }

    fun dismissPaymentSuccess() {
        _paymentSuccessRef.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }
}
