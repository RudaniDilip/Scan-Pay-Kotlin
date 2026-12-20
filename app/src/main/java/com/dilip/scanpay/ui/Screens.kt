package com.dilip.scanpay.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dilip.scanpay.R
import com.dilip.scanpay.data.TransactionEntity
import com.dilip.scanpay.data.TxStatus
import com.dilip.scanpay.domain.CartLine
import com.dilip.scanpay.domain.asMoney
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.text.DateFormat
import java.util.Date

@Composable
fun BasketScreen(viewModel: BasketViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val itemCount = state.lines.sumOf { it.qty }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbar.showSnackbar(it) }
    }

    val scanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        result.contents?.let(viewModel::onScanned)
    }

    Scaffold(
        containerColor = ScanPayColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            CheckoutFooter(
                itemCount = itemCount,
                totalMinor = state.totalMinor,
                enabled = state.lines.isNotEmpty() && !state.paying,
                paying = state.paying,
                onPay = viewModel::pay,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            // Branded Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(ScanPayColors.TealPrimary, ScanPayColors.TealDark)
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_scan),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("ScanPay", style = MaterialTheme.typography.titleLarge)
                        Text("Express self-checkout", style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (itemCount > 0) {
                    Surface(
                        color = ScanPayColors.TealContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = if (itemCount == 1) "1 item" else "$itemCount items",
                            style = MaterialTheme.typography.labelSmall,
                            color = ScanPayColors.TealPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Primary Scan CTA Card
            ScanActionCard(
                onClick = {
                    scanner.launch(
                        ScanOptions()
                            .setPrompt("Align barcode inside the frame")
                            .setBeepEnabled(true)
                            .setOrientationLocked(true)
                    )
                },
            )

            Spacer(Modifier.height(20.dp))

            if (state.lines.isEmpty()) {
                EmptyBasketCard(modifier = Modifier.weight(1f))
            } else {
                Text(
                    text = "Your basket",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(state.lines, key = { it.product.barcode }) { line ->
                        CartItemCard(
                            line = line,
                            onDecrement = { viewModel.changeQty(line.product.barcode, -1) },
                            onIncrement = { viewModel.changeQty(line.product.barcode, +1) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanActionCard(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(ScanPayColors.TealPrimary, ScanPayColors.TealDark)
                    )
                )
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_scan),
                    contentDescription = "Scan item",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Scan item",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Point camera at a barcode or QR code",
                    color = Color.White.copy(alpha = 0.80f),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = "Scan",
                    color = ScanPayColors.TealPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyBasketCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(ScanPayColors.TealContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_basket),
                    contentDescription = null,
                    tint = ScanPayColors.TealPrimary,
                    modifier = Modifier.size(38.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Your basket is empty",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Skip the queue — tap Scan item above to add products to your bag.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CartItemCard(
    line: CartLine,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ScanPayColors.Surface,
        border = BorderStroke(1.dp, ScanPayColors.Border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ScanPayColors.SurfaceMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_tag),
                    contentDescription = null,
                    tint = ScanPayColors.TealPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = line.product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${line.product.priceMinor.asMoney()} each",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = line.totalMinor.asMoney(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ScanPayColors.TextPrimary,
                    ),
                )
            }
            Spacer(Modifier.width(8.dp))
            // Pill Quantity Stepper
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = ScanPayColors.SurfaceMuted,
                border = BorderStroke(1.dp, ScanPayColors.Border),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ScanPayColors.Surface)
                            .clickable(onClick = onDecrement),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(
                                if (line.qty <= 1) R.drawable.ic_trash else R.drawable.ic_minus
                            ),
                            contentDescription = if (line.qty <= 1) "Remove item" else "Decrease quantity",
                            tint = if (line.qty <= 1) ScanPayColors.Error else ScanPayColors.TextPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = "${line.qty}",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ScanPayColors.TealPrimary)
                            .clickable(onClick = onIncrement),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_plus),
                            contentDescription = "Increase quantity",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutFooter(
    itemCount: Int,
    totalMinor: Long,
    enabled: Boolean,
    paying: Boolean,
    onPay: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ScanPayColors.Surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, ScanPayColors.Border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Total", style = MaterialTheme.typography.bodySmall)
                    if (itemCount > 0) {
                        Text(
                            text = if (itemCount == 1) "1 item in bag" else "$itemCount items in bag",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ScanPayColors.TextSecondary.copy(alpha = 0.85f)
                            ),
                        )
                    }
                }
                Text(
                    text = totalMinor.asMoney(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = ScanPayColors.TextPrimary
                    ),
                )
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onPay,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScanPayColors.TealPrimary,
                    contentColor = Color.White,
                    disabledContainerColor = ScanPayColors.SurfaceMuted,
                    disabledContentColor = ScanPayColors.TextSecondary.copy(alpha = 0.6f),
                ),
            ) {
                if (paying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.2.dp,
                        color = ScanPayColors.TealPrimary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Processing payment...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text(
                        text = if (totalMinor > 0) "Pay ${totalMinor.asMoney()}" else "Pay now",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val items by viewModel.transactions.collectAsStateWithLifecycle()
    val fmt = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
    val approved = remember(items) { items.filter { it.status == TxStatus.APPROVED } }
    val totalSpentMinor = remember(approved) { approved.sumOf { it.totalMinor } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScanPayColors.Background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Transactions", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(2.dp))
        Text("Payment receipts and sync status", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(18.dp))

        // Summary Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryStatCard(
                label = "Paid orders",
                value = "${approved.size}",
                modifier = Modifier.weight(1f),
            )
            SummaryStatCard(
                label = "Total spent",
                value = totalSpentMinor.asMoney(),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(18.dp))

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(ScanPayColors.SurfaceMuted),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_nav_history),
                            contentDescription = null,
                            tint = ScanPayColors.TextSecondary,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("No transactions yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Completed payments will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(items, key = { it.id }) { tx ->
                    TransactionCard(tx = tx, formattedDate = fmt.format(Date(tx.createdAt)))
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ScanPayColors.Surface,
        border = BorderStroke(1.dp, ScanPayColors.Border),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransactionCard(tx: TransactionEntity, formattedDate: String) {
    val (statusColor, statusBg, statusLabel) = when (tx.status) {
        TxStatus.APPROVED -> Triple(ScanPayColors.Success, ScanPayColors.SuccessBg, "Approved")
        TxStatus.DECLINED -> Triple(ScanPayColors.Error, ScanPayColors.ErrorBg, "Declined")
        TxStatus.UNKNOWN -> Triple(ScanPayColors.Warning, ScanPayColors.WarningBg, "Verifying")
        else -> Triple(ScanPayColors.Warning, ScanPayColors.WarningBg, "Pending")
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ScanPayColors.Surface,
        border = BorderStroke(1.dp, ScanPayColors.Border),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tx.totalMinor.asMoney(),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                )
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = ScanPayColors.Border.copy(alpha = 0.7f))
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (tx.status == TxStatus.APPROVED) {
                    Text(
                        text = if (tx.synced) "Synced" else "Pending sync",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tx.synced) ScanPayColors.TealPrimary else ScanPayColors.Warning,
                    )
                }
            }
            tx.reference?.let { ref ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Ref: $ref",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = ScanPayColors.TextPrimary.copy(alpha = 0.75f),
                    ),
                )
            }
        }
    }
}
