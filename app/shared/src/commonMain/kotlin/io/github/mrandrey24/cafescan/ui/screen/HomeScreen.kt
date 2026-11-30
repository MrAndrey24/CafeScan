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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafescan.app.shared.generated.resources.Res
import cafescan.app.shared.generated.resources.app_name
import cafescan.app.shared.generated.resources.basket_is_empty
import cafescan.app.shared.generated.resources.charge_amount
import cafescan.app.shared.generated.resources.clear_all
import cafescan.app.shared.generated.resources.error_invalid_qr
import cafescan.app.shared.generated.resources.error_out_of_stock
import cafescan.app.shared.generated.resources.error_product_not_found
import cafescan.app.shared.generated.resources.items_count
import cafescan.app.shared.generated.resources.nav_catalog
import cafescan.app.shared.generated.resources.nav_scanner
import cafescan.app.shared.generated.resources.nav_stock
import cafescan.app.shared.generated.resources.nav_today
import cafescan.app.shared.generated.resources.scanned_basket
import cafescan.app.shared.generated.resources.total_balance
import io.github.mrandrey24.cafescan.presentation.ScannerViewModel
import io.github.mrandrey24.cafescan.presentation.state.ScanError
import io.github.mrandrey24.cafescan.ui.components.OrderItemRow
import io.github.mrandrey24.cafescan.ui.components.QrPreviewCard
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    viewModel: ScannerViewModel,
) {
  val uiState by viewModel.uiState.collectAsState()
  val snackBarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.scanError) {
    when (uiState.scanError) {
      is ScanError.InvalidFormat ->
          snackBarHostState.showSnackbar(getString(Res.string.error_invalid_qr))
      is ScanError.ProductNotFound ->
          snackBarHostState.showSnackbar(getString(Res.string.error_product_not_found))

      is ScanError.OutOfStock,
      is ScanError.InsufficientStock ->
          snackBarHostState.showSnackbar(getString(Res.string.error_out_of_stock))
      null -> Unit
    }
    viewModel.clearScanError()
  }

  Scaffold(
      snackbarHost = { SnackbarHost(snackBarHostState) },
      topBar = {
        CenterAlignedTopAppBar(
            title = {
              Text(
                  stringResource(Res.string.app_name),
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
              )
            },
            actions = {
              // Items Badge
              Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.padding(end = 16.dp),
              ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Box(
                      modifier =
                          Modifier.size(8.dp)
                              .background(MaterialTheme.colorScheme.primary, CircleShape),
                  )
                  Text(
                      stringResource(Res.string.items_count, uiState.totalItems),
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
        )
      },
      bottomBar = {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            tonalElevation = 8.dp,
        ) {
          NavigationBarItem(
              selected = true,
              onClick = { /* Already here */ },
              icon = {
                Icon(
                    Icons.Default.QrCodeScanner,
                    contentDescription = stringResource(Res.string.nav_scanner),
                )
              },
              label = { Text(stringResource(Res.string.nav_scanner)) },
              colors =
                  NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      selectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                  ),
          )
          NavigationBarItem(
              selected = false,
              onClick = onNavigateToDashboard,
              icon = {
                Icon(
                    Icons.Default.History,
                    contentDescription = stringResource(Res.string.nav_today),
                )
              },
              label = { Text(stringResource(Res.string.nav_today)) },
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
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Scanner Section
      QrPreviewCard(
          onScan = { rawString -> viewModel.onQrScanned(rawString) },
          modifier = Modifier.padding(top = 8.dp),
      )

      // Basket Header
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
            stringResource(Res.string.scanned_basket),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (uiState.basket.isNotEmpty()) {
          TextButton(onClick = { viewModel.clearBasket() }) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                  imageVector = Icons.Default.Delete,
                  contentDescription = stringResource(Res.string.clear_all),
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(18.dp),
              )
              Text(
                  stringResource(Res.string.clear_all),
                  color = MaterialTheme.colorScheme.error,
                  fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      // Basket Items
      LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(bottom = 8.dp),
      ) {
        items(uiState.basket, key = { it.product.id }) { item ->
          OrderItemRow(
              item = item,
              onIncrease = { viewModel.onIncreaseQty(item.product.id) },
              onDecrease = { viewModel.onDecreaseQty(item.product.id) },
              onRemove = { viewModel.onRemoveItem(item.product.id) },
          )
        }
      }

      // Total Section
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
      ) {
        Text(
            stringResource(Res.string.total_balance),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            "₡${uiState.totalAmount}",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 36.sp,
        )
      }

      // Purchase / Charge Button
      Button(
          onClick = {
            viewModel.checkout()
            onNavigateToDashboard()
          },
          modifier = Modifier.fillMaxWidth().height(56.dp),
          shape = MaterialTheme.shapes.large,
          enabled = uiState.basket.isNotEmpty(),
          colors =
              ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
      ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
              Icons.Default.ShoppingCart,
              contentDescription = stringResource(Res.string.nav_scanner),
          )
          Text(
              text =
                  if (uiState.basket.isNotEmpty())
                      stringResource(Res.string.charge_amount, uiState.totalAmount)
                  else stringResource(Res.string.basket_is_empty),
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
          )
        }
      }
    }
  }
}
