/**
 * MIT License
 *
 * Copyright (c) 2026 Andrey Acosta  Ramirez
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package io.github.mrandrey24.cafescan.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafescan.app.shared.generated.resources.Res
import cafescan.app.shared.generated.resources.btn_back
import cafescan.app.shared.generated.resources.metric_daily_total
import cafescan.app.shared.generated.resources.metric_est_profit
import cafescan.app.shared.generated.resources.metric_items
import cafescan.app.shared.generated.resources.metric_total_charged
import cafescan.app.shared.generated.resources.msg_no_sales_today
import cafescan.app.shared.generated.resources.msg_stock_updated_automatically
import cafescan.app.shared.generated.resources.nav_catalog
import cafescan.app.shared.generated.resources.nav_scanner
import cafescan.app.shared.generated.resources.nav_stock
import cafescan.app.shared.generated.resources.nav_today
import cafescan.app.shared.generated.resources.order_item_details_format
import cafescan.app.shared.generated.resources.subtitle_sales_analytics
import cafescan.app.shared.generated.resources.title_sale_registered
import cafescan.app.shared.generated.resources.title_sales_analytics
import cafescan.app.shared.generated.resources.title_todays_sales_breakdown
import io.github.mrandrey24.cafescan.domain.entities.OrderItem
import io.github.mrandrey24.cafescan.presentation.SaleViewModel
import io.github.mrandrey24.cafescan.presentation.ScannerViewModel
import io.github.mrandrey24.cafescan.ui.components.MetricCard
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onBack: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    onNavigateToSummary: () -> Unit = {},
    saleViewModel: SaleViewModel,
    scannerViewModel: ScannerViewModel,
) {
  val saleUiState by saleViewModel.uiState.collectAsState()
  val scannerUiState by scannerViewModel.uiState.collectAsState()
  val lastSale = scannerUiState.lastSale

  LaunchedEffect(Unit) { saleViewModel.loadTodaySales() }

  val displayTotalCharged = saleUiState.totalChargedToday
  val displayEstProfit = saleUiState.totalProfitToday
  val displayItems = saleUiState.totalItemsToday

  Scaffold(
      topBar = {
        CenterAlignedTopAppBar(
            title = {
              Text(
                  stringResource(Res.string.title_sale_registered),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
              )
            },
            navigationIcon = {
              IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.btn_back),
                    tint = MaterialTheme.colorScheme.primary,
                )
              }
            },
            actions = {
              IconButton(onClick = onNavigateToSummary) {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = stringResource(Res.string.title_sales_analytics),
                    tint = MaterialTheme.colorScheme.primary,
                )
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
      },
      bottomBar = {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            tonalElevation = 8.dp,
        ) {
          NavigationBarItem(
              selected = false,
              onClick = onNavigateToScanner,
              icon = {
                Icon(
                    Icons.Default.QrCodeScanner,
                    contentDescription = stringResource(Res.string.nav_scanner),
                )
              },
              label = { Text(stringResource(Res.string.nav_scanner)) },
          )
          NavigationBarItem(
              selected = true,
              onClick = { /* Already here */ },
              icon = {
                Icon(
                    Icons.Default.History,
                    contentDescription = stringResource(Res.string.nav_today),
                )
              },
              label = { Text(stringResource(Res.string.nav_today)) },
              colors =
                  NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      selectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                  ),
          )
          NavigationBarItem(
              selected = false,
              onClick = onNavigateToInventory,
              icon = {
                Icon(
                    Icons.Default.Inventory,
                    contentDescription = stringResource(Res.string.nav_stock),
                )
              },
              label = { Text(stringResource(Res.string.nav_stock)) },
          )
          NavigationBarItem(
              selected = false,
              onClick = onNavigateToCatalog,
              icon = {
                Icon(
                    Icons.Default.LocalOffer,
                    contentDescription = stringResource(Res.string.nav_catalog),
                )
              },
              label = { Text(stringResource(Res.string.nav_catalog)) },
          )
        }
      },
      containerColor = MaterialTheme.colorScheme.background,
  ) { padding ->
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
      // Success Indicator
      item {
        Box(
            modifier =
                Modifier.size(80.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
          Icon(
              imageVector = Icons.Default.Check,
              contentDescription = null,
              modifier = Modifier.size(40.dp),
              tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Metrics Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = stringResource(Res.string.metric_total_charged),
                value = "₡${displayTotalCharged}",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = stringResource(Res.string.metric_est_profit),
                value = "+₡${displayEstProfit}",
                valueColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = stringResource(Res.string.metric_items),
                value = "$displayItems",
                icon = Icons.Default.Inventory,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = stringResource(Res.string.metric_daily_total),
                value = "₡${displayTotalCharged}",
                modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Sales Summary & Top Products Analytics Banner
      item {
        Surface(
            modifier = Modifier.fillMaxWidth().clickable { onNavigateToSummary() },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                  imageVector = Icons.Default.Analytics,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(24.dp),
              )
              Column {
                Text(
                    stringResource(Res.string.title_sales_analytics),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    stringResource(Res.string.subtitle_sales_analytics),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
              }
            }
          }
        }
      }

      // Section Header
      item {
        Text(
            text = stringResource(Res.string.title_todays_sales_breakdown),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
      }

      // Detail List
      val recentSaleItems = saleUiState.todaySales.flatMap { it.items }

      if (recentSaleItems.isNotEmpty()) {
        items(recentSaleItems) { item -> OrderItemDetailRow(item) }
      } else {
        item {
          Box(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              contentAlignment = Alignment.Center,
          ) {
            Text(
                text = stringResource(Res.string.msg_no_sales_today),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
            )
          }
        }
      }

      // Status Banner
      val displayUpdateTimestamp =
          if (saleUiState.todaySales.isNotEmpty()) {
            formatTime(saleUiState.todaySales.first().timestamp)
          } else lastSale?.timestamp

      if (!displayUpdateTimestamp.isNullOrBlank()) {
        item {
          Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    stringResource(Res.string.msg_stock_updated_automatically),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                )
              }
              Text(
                  displayUpdateTimestamp,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.outline,
              )
            }
          }
        }
      }
    }
  }
}

private fun formatTime(epochMs: Long): String {
  if (epochMs <= 0L) return ""
  val timeZone = TimeZone.currentSystemDefault()
  val instant = Instant.fromEpochMilliseconds(epochMs)
  val localTime = instant.toLocalDateTime(timeZone).time
  val hour24 = localTime.hour
  val minute = localTime.minute
  val isPm = hour24 >= 12
  val hour12 =
      when (val h = hour24 % 12) {
        0 -> 12
        else -> h
      }
  val minStr = if (minute < 10) "0$minute" else "$minute"
  val amPm = if (isPm) "PM" else "AM"
  return "$hour12:$minStr $amPm"
}

@Composable
fun OrderItemDetailRow(item: OrderItem) {
  Card(
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Row(
        modifier = Modifier.padding(16.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(item.product.emoji ?: "📦", fontSize = 24.sp)
        Column {
          Text(
              text = item.product.name,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Bold,
          )
          Text(
              text =
                  stringResource(
                      Res.string.order_item_details_format,
                      item.quantity,
                      item.product.price,
                  ),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.outline,
          )
        }
      }
      Text(
          text = "₡${item.subtotal}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
      )
    }
  }
}
