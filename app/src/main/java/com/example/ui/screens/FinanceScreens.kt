package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.CampusTab
import com.example.model.CampusUiState
import com.example.model.FeeInvoice
import com.example.model.FinancialSummary
import com.example.model.InvoiceStatus
import com.example.model.Student
import com.example.model.UserRole
import com.example.model.formatInr
import com.example.ui.components.QrCodeCanvas
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletSecondary
import com.example.ui.theme.White

@Composable
fun PaymentsPortalScreen(
    state: CampusUiState,
    financialSummary: FinancialSummary,
    onFilterChange: (String, String) -> Unit,
    onNavigateInvoices: () -> Unit,
    onPayInvoice: (FeeInvoice) -> Unit,
    onOpenReceipt: (FeeInvoice) -> Unit,
    onSendReminder: (String) -> Unit,
    onCreateInvoice: (String, String, Int, String, String) -> Unit,
) {
    val feeHeads = listOf("Tuition Fee", "Lab & Library Fee", "Exam Enrollment Fee", "Hostel & Mess Fee", "Transport Fee")
    val filtered = financialSummary.invoices.filter { inv ->
        val matchStatus = state.feeFilterStatus == "all" || inv.status.label == state.feeFilterStatus
        val matchHead = state.feeFilterHead == "all" || inv.feeHead == state.feeFilterHead
        matchStatus && matchHead
    }
    var showCreateInvoice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FinanceKpiCard("Total Annual Fees", formatInr(financialSummary.totalAnnual), "${financialSummary.invoices.size} Invoices", IndigoPrimary, Modifier.weight(1f))
                    FinanceKpiCard("Paid to Date", formatInr(financialSummary.totalPaid), "Verified Receipts", EmeraldAccent, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FinanceKpiCard("Pending Balance", formatInr(financialSummary.pendingBalance), "After Credits", if (financialSummary.pendingBalance > 0) RoseAccent else EmeraldAccent, Modifier.weight(1f))
                    FinanceKpiCard("Credit Notes", formatInr(financialSummary.totalCredits), "${financialSummary.credits.size} Applied", VioletSecondary, Modifier.weight(1f))
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("all" to "All Statuses", "Paid" to "Paid", "Pending" to "Pending", "Overdue" to "Overdue").forEach { (key, label) ->
                            FilterChip(
                                selected = state.feeFilterStatus == key,
                                onClick = { onFilterChange(key, state.feeFilterHead) },
                                label = { Text(label) },
                            )
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = state.feeFilterHead == "all", onClick = { onFilterChange(state.feeFilterStatus, "all") }, label = { Text("All Fee Heads") })
                        feeHeads.forEach { head ->
                            FilterChip(selected = state.feeFilterHead == head, onClick = { onFilterChange(state.feeFilterStatus, head) }, label = { Text(head) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onNavigateInvoices, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Percent, contentDescription = null, modifier = Modifier.size(16.dp), tint = VioletSecondary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Credit Notes (${financialSummary.credits.size})")
                        }
                        if (state.currentRole == UserRole.ADMIN) {
                            Button(onClick = { showCreateInvoice = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).testTag("create_invoice_button")) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Invoice")
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Text("No fee invoices match this filter.", style = MaterialTheme.typography.bodyMedium, color = Slate500, modifier = Modifier.fillMaxWidth().padding(24.dp))
                }
            }
        }

        items(filtered, key = { it.id }) { inv ->
            val stu = state.students.find { it.id == inv.studentId }
            val (bg, fg) = when (inv.status) {
                InvoiceStatus.PAID -> EmeraldContainer to EmeraldAccent
                InvoiceStatus.PENDING -> AmberContainer to AmberAccent
                InvoiceStatus.OVERDUE -> RoseContainer to RoseAccent
            }
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(inv.id, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                        Surface(shape = CircleShape, color = bg) {
                            Text(inv.status.label, style = MaterialTheme.typography.labelSmall, color = fg, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(inv.feeHead, style = MaterialTheme.typography.titleSmall)
                            Text("${stu?.name ?: ""} (${stu?.gradeLevel ?: ""}) · ${inv.term}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            Text("Due: ${inv.dueDate}", style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(top = 2.dp))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatInr(inv.amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            if (inv.paidAmount > 0 && inv.status != InvoiceStatus.PAID) {
                                Text("Paid: ${formatInr(inv.paidAmount)}", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        if (inv.status != InvoiceStatus.PAID) {
                            if (state.currentRole == UserRole.ADMIN && inv.status == InvoiceStatus.OVERDUE) {
                                OutlinedButton(onClick = { onSendReminder(inv.id) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(end = 8.dp)) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Remind")
                                }
                            }
                            Button(onClick = { onPayInvoice(inv) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.testTag("pay_invoice_${inv.id}")) {
                                Icon(Icons.Filled.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pay ${formatInr(inv.balanceDue)}")
                            }
                        } else {
                            OutlinedButton(onClick = { onOpenReceipt(inv) }, shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Receipt (${inv.receiptNo})")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateInvoice) {
        GenerateInvoiceDialog(
            students = state.students,
            onDismiss = { showCreateInvoice = false },
            onSubmit = { stuId, head, amount, term, due ->
                onCreateInvoice(stuId, head, amount, term, due)
                showCreateInvoice = false
            },
        )
    }
}

@Composable
private fun FinanceKpiCard(title: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = Slate500)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.ExtraBold)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = Slate500)
        }
    }
}

@Composable
private fun GenerateInvoiceDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int, String, String) -> Unit,
) {
    var selectedStudent by remember { mutableStateOf(students.first().id) }
    var feeHead by remember { mutableStateOf("Tuition Fee") }
    var amount by remember { mutableStateOf("12000") }
    var term by remember { mutableStateOf("Winter Session 2026") }
    var dueDate by remember { mutableStateOf("2026-12-15") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Generate New Fee Invoice", style = MaterialTheme.typography.titleMedium)

                Text("Student", style = MaterialTheme.typography.labelMedium, color = Slate500)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    students.forEach { s ->
                        FilterChip(
                            selected = selectedStudent == s.id,
                            onClick = { selectedStudent = s.id },
                            label = { Text("${s.name} (${s.gradeLevel.removePrefix("Grade ")})") },
                        )
                    }
                }

                Text("Fee Head", style = MaterialTheme.typography.labelMedium, color = Slate500)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tuition Fee", "Lab & Library Fee", "Exam Enrollment Fee", "Hostel & Mess Fee", "Transport Fee").forEach { h ->
                        FilterChip(
                            selected = feeHead == h,
                            onClick = { feeHead = h },
                            label = { Text(h) },
                        )
                    }
                }

                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (₹ INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Term / Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            onSubmit(selectedStudent, feeHead, amount.toIntOrNull()?.coerceAtLeast(100) ?: 5000, term.ifBlank { "Winter Session 2026" }, dueDate)
                        },
                    ) { Text("Create Invoice") }
                }
            }
        }
    }
}

@Composable
fun SecureCheckoutDialog(
    invoice: FeeInvoice,
    student: Student?,
    onDismiss: () -> Unit,
    onCompletePayment: (Int, String) -> Unit,
) {
    val balanceDue = invoice.balanceDue
    var isPartial by remember { mutableStateOf(false) }
    var customAmount by remember { mutableStateOf((balanceDue / 2).coerceAtLeast(500).toString()) }
    var methodTab by remember { mutableIntStateOf(0) } // 0=UPI, 1=Card, 2=NetBanking
    var upiId by remember { mutableStateOf("meera.sharma@okhdfcbank") }
    var cardNumber by remember { mutableStateOf("4532 •••• •••• 8841") }
    var selectedBank by remember { mutableStateOf("HDFC Bank NetBanking") }

    val payAmount = if (isPartial) {
        (customAmount.toIntOrNull() ?: balanceDue).coerceIn(100.coerceAtMost(balanceDue), balanceDue)
    } else balanceDue

    val methodLabel = when (methodTab) {
        0 -> "UPI / QR Instant"
        1 -> "Credit / Debit Card"
        else -> selectedBank
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(IndigoPrimary), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("CampusPulse Secure Pay", style = MaterialTheme.typography.titleMedium)
                            Text("256-bit Encrypted · ${invoice.id}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }

                Surface(shape = RoundedCornerShape(14.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${student?.name ?: ""} (${student?.gradeLevel ?: ""})", style = MaterialTheme.typography.labelSmall, color = Slate500)
                            Text(invoice.feeHead, style = MaterialTheme.typography.titleSmall)
                            Text(invoice.term, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Balance Due", style = MaterialTheme.typography.labelSmall, color = Slate500)
                            Text(formatInr(balanceDue), style = MaterialTheme.typography.titleMedium, color = IndigoPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                // Full vs Partial
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { isPartial = false }) {
                        RadioButton(selected = !isPartial, onClick = { isPartial = false })
                        Text("Full Balance (${formatInr(balanceDue)})", style = MaterialTheme.typography.labelLarge)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { isPartial = true }) {
                        RadioButton(selected = isPartial, onClick = { isPartial = true })
                        Text("Partial Installment", style = MaterialTheme.typography.labelLarge)
                    }
                    if (isPartial) {
                        OutlinedTextField(
                            value = customAmount,
                            onValueChange = { customAmount = it },
                            label = { Text("Installment Amount (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                // Method Selector
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("UPI / QR", "Card", "NetBanking").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = methodTab == idx,
                            onClick = { methodTab = idx },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                when (methodTab) {
                    0 -> {
                        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                QrCodeCanvas(seed = invoice.id, sizeDp = 96.dp)
                                Text("Scan with GPay, PhonePe, or Paytm", style = MaterialTheme.typography.labelMedium)
                                Text("campuspulse.fees@okicici", style = MaterialTheme.typography.bodySmall, color = IndigoPrimary)
                                OutlinedTextField(
                                    value = upiId,
                                    onValueChange = { upiId = it },
                                    label = { Text("Or Enter Parent UPI ID") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    1 -> {
                        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = cardNumber, onValueChange = { cardNumber = it }, label = { Text("Card Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = "09/29", onValueChange = {}, label = { Text("Expiry") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = "***", onValueChange = {}, label = { Text("CVV") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    else -> {
                        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("HDFC Bank NetBanking", "State Bank of India (SBI)", "ICICI Bank NetBanking", "Axis Bank NetBanking").forEach { bank ->
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { selectedBank = bank }) {
                                        RadioButton(selected = selectedBank == bank, onClick = { selectedBank = bank })
                                        Text(bank, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onCompletePayment(payAmount, methodLabel) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("confirm_payment_button"),
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pay ${formatInr(payAmount)}")
                    }
                }
            }
        }
    }
}

@Composable
fun InvoicesAndCreditNotesScreen(
    state: CampusUiState,
    financialSummary: FinancialSummary,
    onNavigatePayments: () -> Unit,
    onPayInvoice: (FeeInvoice) -> Unit,
    onOpenReceipt: (FeeInvoice) -> Unit,
    onIssueCreditNote: (String, String, Int, String) -> Unit,
) {
    var showIssueCredit by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Invoices & Credit Notes", style = MaterialTheme.typography.titleMedium)
                    Text("Sibling concessions, merit scholarships & billing ledger.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                if (state.currentRole == UserRole.ADMIN) {
                    Button(
                        onClick = { showIssueCredit = true },
                        colors = ButtonDefaults.buttonColors(containerColor = VioletSecondary),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Filled.Percent, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Issue Credit")
                    }
                }
            }
        }

        // Credit Notes Header
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = VioletContainer.copy(alpha = 0.4f), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Credit Notes & Waivers", style = MaterialTheme.typography.titleSmall)
                    Text("Total: ${formatInr(financialSummary.totalCredits)}", style = MaterialTheme.typography.labelLarge, color = VioletSecondary)
                }
            }
        }

        items(financialSummary.credits, key = { it.id }) { cn ->
            val stu = state.students.find { it.id == cn.studentId }
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cn.id} · ${cn.title}", style = MaterialTheme.typography.titleSmall)
                        Text(cn.reason, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        Text("${stu?.name ?: ""} · Issued ${cn.issuedDate}", style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(top = 4.dp))
                    }
                    Text("-${formatInr(cn.amount)}", style = MaterialTheme.typography.titleMedium, color = EmeraldAccent, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("All Fee Invoices", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onNavigatePayments) { Text("Checkout Portal →") }
            }
        }

        items(financialSummary.invoices, key = { it.id }) { inv ->
            val stu = state.students.find { it.id == inv.studentId }
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${inv.id} · ${stu?.name ?: ""}", style = MaterialTheme.typography.labelLarge)
                        Text("${inv.feeHead} (${inv.term})", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(formatInr(inv.amount), style = MaterialTheme.typography.titleSmall)
                        if (inv.status == InvoiceStatus.PAID) {
                            OutlinedButton(onClick = { onOpenReceipt(inv) }, shape = RoundedCornerShape(10.dp)) {
                                Text("Receipt")
                            }
                        } else {
                            Button(onClick = { onPayInvoice(inv) }, shape = RoundedCornerShape(10.dp)) {
                                Text("Pay Now")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showIssueCredit) {
        IssueCreditNoteDialog(
            students = state.students,
            onDismiss = { showIssueCredit = false },
            onSubmit = { stuId, title, amt, reason ->
                onIssueCreditNote(stuId, title, amt, reason)
                showIssueCredit = false
            },
        )
    }
}

@Composable
private fun IssueCreditNoteDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int, String) -> Unit,
) {
    var selectedStudent by remember { mutableStateOf(students.first().id) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("3000") }
    var reason by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Issue Fee Credit Note", style = MaterialTheme.typography.titleMedium)
                Text("Student", style = MaterialTheme.typography.labelMedium, color = Slate500)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    students.forEach { s ->
                        FilterChip(
                            selected = selectedStudent == s.id,
                            onClick = { selectedStudent = s.id },
                            label = { Text(s.name) },
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Credit Note Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Credit Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Justification / Reason") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && reason.isNotBlank()) {
                                onSubmit(selectedStudent, title, amount.toIntOrNull()?.coerceAtLeast(100) ?: 3000, reason)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VioletSecondary),
                    ) { Text("Apply Credit") }
                }
            }
        }
    }
}
