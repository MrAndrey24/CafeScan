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
package io.github.mrandrey24.cafescan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafescan.app.shared.generated.resources.Res
import cafescan.app.shared.generated.resources.btn_cancel
import cafescan.app.shared.generated.resources.btn_delete
import cafescan.app.shared.generated.resources.btn_delete_product
import cafescan.app.shared.generated.resources.btn_print
import cafescan.app.shared.generated.resources.btn_save_changes
import cafescan.app.shared.generated.resources.btn_share
import cafescan.app.shared.generated.resources.dialog_adjust_stock_price
import cafescan.app.shared.generated.resources.dialog_delete_product_msg
import cafescan.app.shared.generated.resources.dialog_delete_product_title
import cafescan.app.shared.generated.resources.error_invalid_price
import cafescan.app.shared.generated.resources.error_invalid_stock
import cafescan.app.shared.generated.resources.label_product_price
import cafescan.app.shared.generated.resources.label_product_qr_code
import cafescan.app.shared.generated.resources.label_stock_quantity
import io.github.mrandrey24.cafescan.domain.entities.QrPayload
import io.github.mrandrey24.cafescan.domain.entities.StockItem
import org.jetbrains.compose.resources.stringResource
import qrgenerator.QRCodeImage
import qrgenerator.shareQrCodeImage

@Composable
fun UpdateStockDialog(
    item: StockItem,
    onDismiss: () -> Unit,
    onSave: (newStock: Int, newPrice: Double) -> Unit,
    onDelete: ((productId: String) -> Unit)? = null,
) {
  var stockText by remember { mutableStateOf(item.currentQty.toString()) }
  var priceText by remember { mutableStateOf(item.product.price.toString()) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var showDeleteConfirmation by remember { mutableStateOf(false) }
  var qrBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

  val currentStock = stockText.toIntOrNull() ?: 0

  val invalidStockError = stringResource(Res.string.error_invalid_stock)
  val invalidPriceError = stringResource(Res.string.error_invalid_price)

  if (showDeleteConfirmation) {
    AlertDialog(
        onDismissRequest = { showDeleteConfirmation = false },
        title = {
          Text(
              text = stringResource(Res.string.dialog_delete_product_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
          )
        },
        text = {
          Text(
              text = stringResource(Res.string.dialog_delete_product_msg, item.product.name),
              style = MaterialTheme.typography.bodyMedium,
          )
        },
        confirmButton = {
          Button(
              onClick = {
                showDeleteConfirmation = false
                onDelete?.invoke(item.product.id)
                onDismiss()
              },
              colors =
                  ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.error,
                      contentColor = MaterialTheme.colorScheme.onError,
                  ),
              shape = RoundedCornerShape(12.dp),
          ) {
            Text(stringResource(Res.string.btn_delete))
          }
        },
        dismissButton = {
          OutlinedButton(
              onClick = { showDeleteConfirmation = false },
              shape = RoundedCornerShape(12.dp),
          ) {
            Text(stringResource(Res.string.btn_cancel))
          }
        },
        shape = RoundedCornerShape(20.dp),
    )
  }

  AlertDialog(
      onDismissRequest = onDismiss,
      title = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
                modifier =
                    Modifier.size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(10.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
              Text(item.product.emoji ?: "📦", fontSize = 20.sp)
            }
            Column {
              Text(
                  text = item.product.name,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
              )
              Text(
                  text = stringResource(Res.string.dialog_adjust_stock_price),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.outline,
              )
            }
          }

          if (onDelete != null) {
            IconButton(onClick = { showDeleteConfirmation = true }) {
              Icon(
                  imageVector = Icons.Default.Delete,
                  contentDescription = stringResource(Res.string.btn_delete_product),
                  tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      },
      text = {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 8.dp).verticalScroll(rememberScrollState()),
        ) {
          // QR Code preview
          Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
                text = stringResource(Res.string.label_product_qr_code),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Start),
            )

            val qrData =
                QrPayload(
                        id = item.product.id,
                        name = item.product.name,
                        price = priceText.ifBlank { item.product.price.toString() },
                        cost = item.product.cost.toString(),
                    )
                    .toQrString()

            Card(
                modifier = Modifier.padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
              Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                QRCodeImage(
                    modifier = Modifier.size(130.dp),
                    url = qrData,
                    contentDescription = "QR Code for ${item.product.name}",
                    onSuccess = { bitmap -> qrBitmap = bitmap },
                )
              }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
              OutlinedButton(
                  onClick = { qrBitmap?.let { shareQrCodeImage(it, item.product.name) } },
                  enabled = qrBitmap != null,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).height(40.dp),
              ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = stringResource(Res.string.btn_share),
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    stringResource(Res.string.btn_share),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
              }

              OutlinedButton(
                  onClick = { qrBitmap?.let { shareQrCodeImage(it, item.product.name) } },
                  enabled = qrBitmap != null,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).height(40.dp),
              ) {
                Icon(
                    imageVector = Icons.Default.Print,
                    contentDescription = stringResource(Res.string.btn_print),
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    stringResource(Res.string.btn_print),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          // Stock section
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.label_stock_quantity),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
              IconButton(
                  onClick = {
                    val newQty = (currentStock - 1).coerceAtLeast(0)
                    stockText = newQty.toString()
                  },
              ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease stock")
              }

              OutlinedTextField(
                  value = stockText,
                  onValueChange = { input ->
                    if (input.isEmpty() || input.all { it.isDigit() }) {
                      stockText = input
                    }
                  },
                  modifier = Modifier.weight(1f),
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  shape = RoundedCornerShape(12.dp),
              )

              IconButton(
                  onClick = { stockText = (currentStock + 1).toString() },
              ) {
                Icon(Icons.Default.Add, contentDescription = "Increase stock")
              }
            }
          }

          // Price section
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.label_product_price),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { input ->
                  if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d*$"))) {
                    priceText = input
                  }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                prefix = { Text("₡ ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
            )
          }

          if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      },
      confirmButton = {
        Button(
            onClick = {
              val stockVal = stockText.toIntOrNull()
              val priceVal = priceText.toDoubleOrNull()
              if (stockVal == null || stockVal < 0) {
                errorMessage = invalidStockError
                return@Button
              }
              if (priceVal == null || priceVal < 0) {
                errorMessage = invalidPriceError
                return@Button
              }
              onSave(stockVal, priceVal)
            },
            shape = RoundedCornerShape(12.dp),
        ) {
          Text(stringResource(Res.string.btn_save_changes))
        }
      },
      dismissButton = {
        OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(12.dp),
        ) {
          Text(stringResource(Res.string.btn_cancel))
        }
      },
      shape = RoundedCornerShape(20.dp),
  )
}
