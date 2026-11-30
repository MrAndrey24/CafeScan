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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafescan.app.shared.generated.resources.Res
import cafescan.app.shared.generated.resources.btn_back
import cafescan.app.shared.generated.resources.btn_go_back
import cafescan.app.shared.generated.resources.btn_print_qr
import cafescan.app.shared.generated.resources.btn_share_image
import cafescan.app.shared.generated.resources.label_price
import cafescan.app.shared.generated.resources.label_profit
import cafescan.app.shared.generated.resources.msg_could_not_load_product
import cafescan.app.shared.generated.resources.msg_qr_not_available
import cafescan.app.shared.generated.resources.nav_catalog
import cafescan.app.shared.generated.resources.nav_scanner
import cafescan.app.shared.generated.resources.nav_stock
import cafescan.app.shared.generated.resources.nav_today
import cafescan.app.shared.generated.resources.title_generated_qr
import io.github.mrandrey24.cafescan.presentation.QrViewModel
import io.github.mrandrey24.cafescan.ui.components.StatSmallCard
import org.jetbrains.compose.resources.stringResource
import qrgenerator.QRCodeImage
import qrgenerator.shareQrCodeImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrPreviewScreen(
    productId: String,
    onBack: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToInventory: () -> Unit,
    viewModel: QrViewModel,
) {
  val uiState by viewModel.uiState.collectAsState()

  LaunchedEffect(productId) { viewModel.loadProduct(productId) }

  Scaffold(
      topBar = {
        CenterAlignedTopAppBar(
            title = {
              Text(
                  stringResource(Res.string.title_generated_qr),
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
              selected = true,
              onClick = {},
              icon = {
                Icon(
                    Icons.Default.LocalOffer,
                    contentDescription = stringResource(Res.string.nav_catalog),
                )
              },
              label = { Text(stringResource(Res.string.nav_catalog)) },
              colors =
                  NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      selectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                  ),
          )
        }
      },
      containerColor = MaterialTheme.colorScheme.background,
  ) { padding ->
    if (uiState.isLoading) {
      Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      return@Scaffold
    }

    val product = uiState.product
    if (product == null) {
      Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
              stringResource(Res.string.msg_could_not_load_product),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.outline,
          )
          TextButton(onClick = onBack) { Text(stringResource(Res.string.btn_go_back)) }
        }
      }
      return@Scaffold
    }

    Column(
        modifier =
            Modifier.fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

      // QR Card
      Card(
          modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          if (product.qrString != null) {
            key(product.id) {
              QRCodeImage(
                  modifier = Modifier.size(200.dp),
                  url = product.qrString!!,
                  contentDescription = "QR de ${product.name}",
                  onSuccess = { bitmap -> bitmap?.let { viewModel.onQrBitmapReady(it) } },
              )
            }
          } else {
            Box(
                modifier =
                    Modifier.size(200.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            RoundedCornerShape(12.dp),
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
              Text(
                  stringResource(Res.string.msg_qr_not_available),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.outline,
              )
            }
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              product.emoji?.let { Text(it, fontSize = 20.sp) }
              Text(
                  product.name,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
              )
            }
            val profit = product.price - product.cost
            Text(
                "₡${product.price} · profit ₡${profit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
            )
          }
        }
      }

      // Stats
      val marginPercent =
          if (product.price > 0) (((product.price - product.cost) / product.price) * 100).toInt()
          else 0

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatSmallCard(
            label = stringResource(Res.string.label_price),
            value = "₡${product.price}",
            modifier = Modifier.weight(1f),
        )
        StatSmallCard(
            label = stringResource(Res.string.label_profit),
            value = "$marginPercent%",
            valueColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
        )
      }

      // Action buttons
      Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(top = 8.dp),
      ) {
        Button(
            onClick = { uiState.qrBitmap?.let { shareQrCodeImage(it, product.name) } },
            enabled = uiState.qrBitmap != null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.large,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
        ) {
          Text(stringResource(Res.string.btn_print_qr), fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = { uiState.qrBitmap?.let { shareQrCodeImage(it, product.name) } },
            enabled = uiState.qrBitmap != null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.large,
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        ) {
          Text(stringResource(Res.string.btn_share_image), fontWeight = FontWeight.Bold)
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
