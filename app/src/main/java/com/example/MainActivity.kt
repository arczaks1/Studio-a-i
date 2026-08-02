package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BookingSuccessDialog
import com.example.ui.components.HeaderBar
import com.example.ui.components.PaymentGatewayDialog
import com.example.ui.components.PaymentReceiptDialog
import com.example.ui.components.StudioBottomNav
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.LiveProgressScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.ShowcaseScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val snackbarHostState = remember { SnackbarHostState() }

                val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
                LaunchedEffect(toastMsg) {
                    toastMsg?.let { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                        viewModel.clearToast()
                    }
                }

                val projects by viewModel.projects.collectAsStateWithLifecycle()
                val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
                val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

                val portfolioItems by viewModel.filteredPortfolioItems.collectAsStateWithLifecycle()
                val portfolioFilter by viewModel.portfolioFilter.collectAsStateWithLifecycle()
                val selectedPortfolioItem by viewModel.selectedPortfolioItem.collectAsStateWithLifecycle()

                val bookings by viewModel.bookings.collectAsStateWithLifecycle()
                val bookingSuccessRequest by viewModel.bookingSuccessRequest.collectAsStateWithLifecycle()

                val milestones by viewModel.projectMilestones.collectAsStateWithLifecycle()
                val updates by viewModel.projectUpdates.collectAsStateWithLifecycle()

                val invoices by viewModel.projectInvoices.collectAsStateWithLifecycle()
                val paymentModalInvoice by viewModel.paymentModalInvoice.collectAsStateWithLifecycle()
                val paymentSuccessRef by viewModel.paymentSuccessRef.collectAsStateWithLifecycle()

                Scaffold(
                    topBar = {
                        HeaderBar(
                            projects = projects,
                            activeProject = activeProject,
                            onSelectProject = { projId -> viewModel.selectProject(projId) }
                        )
                    },
                    bottomBar = {
                        StudioBottomNav(
                            selectedTab = selectedTab,
                            onTabSelected = { tabIdx -> viewModel.selectTab(tabIdx) }
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        Crossfade(
                            targetState = selectedTab,
                            animationSpec = tween(durationMillis = 250),
                            label = "tab_crossfade"
                        ) { tab ->
                            when (tab) {
                                0 -> ShowcaseScreen(
                                    portfolioItems = portfolioItems,
                                    selectedFilter = portfolioFilter,
                                    onFilterSelected = { filter -> viewModel.setPortfolioFilter(filter) },
                                    selectedItem = selectedPortfolioItem,
                                    onSelectItem = { item -> viewModel.selectPortfolioItem(item) },
                                    onToggleBookmark = { item -> viewModel.toggleBookmark(item) },
                                    onBookProjectClick = { viewModel.selectTab(1) }
                                )

                                1 -> BookingScreen(
                                    bookings = bookings,
                                    onSubmitBooking = { cat, tier, dt, tm, name, email, phone, brief, budget, cost ->
                                        viewModel.submitBooking(cat, tier, dt, tm, name, email, phone, brief, budget, cost)
                                    }
                                )

                                2 -> LiveProgressScreen(
                                    activeProject = activeProject,
                                    milestones = milestones,
                                    updates = updates,
                                    onApproveMilestone = { milestone -> viewModel.approveMilestone(milestone) },
                                    onPostMessage = { msg -> viewModel.postClientMessage(msg) }
                                )

                                3 -> PaymentsScreen(
                                    activeProject = activeProject,
                                    invoices = invoices,
                                    onPayInvoiceClick = { invoice -> viewModel.openPaymentModal(invoice) }
                                )
                            }
                        }

                        // Dialog overlays
                        bookingSuccessRequest?.let { bkg ->
                            BookingSuccessDialog(
                                booking = bkg,
                                onDismiss = { viewModel.dismissBookingSuccess() },
                                onTrackProgress = { viewModel.selectTab(2) }
                            )
                        }

                        paymentModalInvoice?.let { inv ->
                            PaymentGatewayDialog(
                                invoice = inv,
                                onDismiss = { viewModel.closePaymentModal() },
                                onConfirmPayment = { invoice, method ->
                                    viewModel.processPayment(invoice, method)
                                }
                            )
                        }

                        paymentSuccessRef?.let { txRef ->
                            PaymentReceiptDialog(
                                transactionRef = txRef,
                                onDismiss = { viewModel.dismissPaymentSuccess() }
                            )
                        }
                    }
                }
            }
        }
    }
}
