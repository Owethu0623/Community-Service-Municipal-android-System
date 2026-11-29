package com.municipal.msmp.presentation.screens.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSoft
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun FinanceDashboardScreen(
    viewModel: FinanceDashboardViewModel,
    onOpenInvoices: () -> Unit,
    onOpenCreateInvoice: (Long?) -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit,
    onOpenPaymentsQueue: () -> Unit,
    onOpenPaymentDetail: (Long) -> Unit,
    onOpenRefunds: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenProjectFinancials: () -> Unit = {},
    onOpenProcurementPayables: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Finance Dashboard",
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh dashboard")
                    }
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notification Centre")
                    }
                    IconButton(onClick = onOpenDocuments) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = "Document Centre")
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "My Profile")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign Out")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 600.dp
            Column(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = NavyPrimary
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Municipal Finance & Revenue Workspace",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentBlueSoft
                        )
                        Text(
                            text = "Welcome, ${uiState.officerName}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Manage municipal invoices, verify payment proofs, oversee facility booking settlements, review refunds, and inspect date-filtered revenue reports.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentBlueSoft
                        )
                    }
                }

                FinancePrototypeBanner()

                if (uiState.errorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.WarningAmber,
                        title = "Finance Data Notice",
                        message = uiState.errorMessage!!,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Calculating figures from stored Room records...", color = TextSecondary)
                        }
                    }
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "Municipal Finance records are restricted to active Finance Officers and read-only Auditors.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    if (!uiState.canMutateFinance) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.Info,
                            title = "Read-Only Auditor View",
                            message = "Inspect financial figures, payment verification queues, and revenue reports without mutation privileges.",
                            containerColor = AccentBlueSurface,
                            contentColor = NavyPrimary
                        )
                    }
                    val s = uiState.stats
                    val statCards = listOf(
                        Triple("Total Invoices", s.totalInvoices.toString(), "${s.draftInvoices} drafts · ${s.paidInvoices} paid · ${s.creditNotesIssuedCount} credit notes"),
                        Triple("Outstanding", s.outstandingInvoices.toString(), "${formatCurrencyCents(s.outstandingBalanceTotalCents)} due"),
                        Triple("Overdue Invoices", s.overdueInvoices.toString(), "${formatCurrencyCents(s.overdueBalanceTotalCents)} overdue"),
                        Triple("Awaiting Verification", s.paymentsAwaitingVerificationCount.toString(), formatCurrencyCents(s.paymentsAwaitingVerificationTotalCents)),
                        Triple("Verified Payments", s.verifiedPaymentsCount.toString(), formatCurrencyCents(s.verifiedPaymentsTotalCents)),
                        Triple("Net Revenue (Sim.)", formatCurrencyCents(s.netRecordedRevenueCents), "Refunded: ${formatCurrencyCents(s.processedRefundsTotalCents)} (${s.refundRequestsPendingCount} pending)")
                    )
                    val cols = if (isWide) 3 else 2
                    statCards.chunked(cols).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { (label, valText, sub) ->
                                FinanceStatCard(
                                    label = label,
                                    value = valText,
                                    subtitle = sub,
                                    accentColor = when (label) {
                                        "Overdue Invoices" -> if (s.overdueInvoices > 0) ErrorRed else SuccessGreen
                                        "Awaiting Verification" -> if (s.paymentsAwaitingVerificationCount > 0) WarningAmber else NavyPrimary
                                        "Net Revenue (Sim.)", "Verified Payments" -> SuccessGreen
                                        else -> NavyPrimary
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Quick Navigation Actions
                    MsmpCard {
                        Text(
                            text = "Finance Operations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MsmpPrimaryButton(
                                text = "Invoices (${uiState.stats.totalInvoices})",
                                onClick = onOpenInvoices,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpPrimaryButton(
                                text = "Verify Queue (${uiState.stats.paymentsAwaitingVerificationCount})",
                                onClick = onOpenPaymentsQueue,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.canMutateFinance) {
                                MsmpOutlinedButton(
                                    text = "Create Invoice",
                                    onClick = { onOpenCreateInvoice(null) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            MsmpOutlinedButton(
                                text = "Refunds (${uiState.stats.refundRequestsPendingCount})",
                                onClick = onOpenRefunds,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MsmpOutlinedButton(
                            text = "Revenue & Outstanding Reports",
                            onClick = onOpenReports
                        )
                        MsmpOutlinedButton(
                            text = "Capital Project Financials (${s.projectExpendituresCount} · ${formatCurrencyCents(s.projectExpendituresTotalCents)})",
                            onClick = onOpenProjectFinancials
                        )
                        MsmpOutlinedButton(
                            text = "Procurement Payables Prep (${s.preparedProcurementPayablesCount} · ${formatCurrencyCents(s.preparedProcurementPayablesTotalCents)})",
                            onClick = onOpenProcurementPayables
                        )
                    }

                    // Approved Facility Bookings Ready for Invoicing
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.EventAvailable, contentDescription = null, tint = NavyPrimary)
                            Text(
                                text = "Approved Bookings Awaiting Invoice (${uiState.approvedBookingsAwaitingInvoice.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                        if (uiState.approvedBookingsAwaitingInvoice.isEmpty()) {
                            Text(
                                text = "All approved facility bookings currently have an active invoice or none are queued.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else if (uiState.canMutateFinance) {
                            uiState.approvedBookingsAwaitingInvoice.take(5).forEach { (bookingId, label) ->
                                MsmpOutlinedButton(
                                    text = "Invoice: $label",
                                    onClick = { onOpenCreateInvoice(bookingId) }
                                )
                            }
                        } else {
                            uiState.approvedBookingsAwaitingInvoice.take(5).forEach { (_, label) ->
                                Text(
                                    text = "• $label",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    // Payments Awaiting Finance Officer Verification
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Payments Awaiting Finance Verification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (uiState.pendingVerificationPayments.isEmpty()) {
                            MsmpCard {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.ReceiptLong,
                                    title = "Verification Queue Clear",
                                    message = "No payment proofs or recorded payments are awaiting verification.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        } else {
                            uiState.pendingVerificationPayments.forEach { payment ->
                                PaymentSummaryCard(
                                    payment = payment,
                                    onClick = { onOpenPaymentDetail(payment.paymentId) }
                                )
                            }
                        }
                    }

                    // Overdue Invoices Alert List
                    if (uiState.overdueInvoices.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Overdue Invoices Requiring Follow-Up",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ErrorRed
                            )
                            uiState.overdueInvoices.forEach { invoice ->
                                InvoiceSummaryCard(
                                    invoice = invoice,
                                    onClick = { onOpenInvoiceDetail(invoice.invoiceId) }
                                )
                            }
                        }
                    }

                    if (uiState.pendingRefunds.isNotEmpty()) {
                        MsmpCard {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.WarningAmber,
                                title = "Refund Requests Open (${uiState.pendingRefunds.size})",
                                message = "Review refund requests linked to verified payments before recording simulated processing references.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                            MsmpOutlinedButton(
                                text = "Open Refund Queue",
                                onClick = onOpenRefunds
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
