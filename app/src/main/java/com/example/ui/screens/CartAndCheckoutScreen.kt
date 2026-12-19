package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Address
import com.example.data.model.CartItem
import com.example.data.model.PaymentMethod
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductVisual
import com.example.ui.components.formatTry
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzySuccess
import com.example.ui.theme.EzySuccessSoft
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite
import com.example.ui.viewmodel.CheckoutSummary

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    summary: CheckoutSummary,
    onBack: () -> Unit,
    onUpdateQuantity: (String, Long) -> Unit,
    onRemoveItem: (String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onProceedToCheckout: () -> Unit,
    onBrowseClick: () -> Unit
) {
    var couponInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        Surface(color = EzyWhite, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                }
                Text(
                    text = "Sepetim (${cartItems.sumOf { it.quantity }})",
                    style = MaterialTheme.typography.titleLarge,
                    color = EzyTextPrimary
                )
            }
        }

        if (cartItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.ShoppingCart,
                title = "Sepetiniz Şu An Boş",
                subtitle = "Günün fırsatlarını keşfedip ürünlerinizi sepete ekleyebilirsiniz.",
                actionLabel = "Alışverişe Devam Et",
                onAction = onBrowseClick
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Free Shipping Progress Banner
                item(key = "shipping_info") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (summary.freeShippingRemaining <= 0.0) EzySuccessSoft else EzyOrangeSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.LocalShipping,
                                contentDescription = null,
                                tint = if (summary.freeShippingRemaining <= 0.0) EzySuccess else EzyOrange
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (summary.freeShippingRemaining <= 0.0)
                                    "Tebrikler! Siparişinizde kargo ücretsiz."
                                else
                                    "Ücretsiz kargo için ${formatTry(summary.freeShippingRemaining)} daha ürün ekleyin.",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (summary.freeShippingRemaining <= 0.0) EzySuccess else EzyTextPrimary
                            )
                        }
                    }
                }

                // Cart Items
                items(cartItems, key = { it.productId }) { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = EzyWhite,
                        border = BorderStroke(1.dp, EzyDivider)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductVisual(
                                imageKey = item.imageKey,
                                imageUrl = item.imageUrl,
                                contentDescription = item.title,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.storeName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EzyTextSecondary
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EzyTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = formatTry(item.unitPrice * item.quantity),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = EzyOrange
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = EzyBackground,
                                        border = BorderStroke(1.dp, EzyDivider)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onUpdateQuantity(item.productId, item.quantity - 1L) }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Remove,
                                                    contentDescription = "Azalt",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = item.quantity.toString(),
                                                style = MaterialTheme.typography.titleSmall,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                            IconButton(
                                                onClick = { onUpdateQuantity(item.productId, item.quantity + 1L) }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Add,
                                                    contentDescription = "Artır",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.weight(1f))
                                    IconButton(onClick = { onRemoveItem(item.productId) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Sil",
                                            tint = EzyTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Coupon Code Card
                item(key = "coupon_card") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = EzyWhite,
                        border = BorderStroke(1.dp, EzyDivider)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Kupon Kodu",
                                style = MaterialTheme.typography.titleMedium,
                                color = EzyTextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it.uppercase() },
                                    placeholder = { Text("Örn: EZYYO10") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("coupon_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EzyOrange,
                                        unfocusedBorderColor = EzyDivider
                                    )
                                )
                                Button(
                                    onClick = { onApplyCoupon(couponInput) },
                                    modifier = Modifier.height(54.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                                ) {
                                    Text("Uygula")
                                }
                            }
                            if (summary.appliedCouponCode.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${summary.appliedCouponCode} uygulandı (-${formatTry(summary.discountAmount)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EzySuccess
                                    )
                                    TextButton(onClick = onRemoveCoupon) {
                                        Text("Kaldır")
                                    }
                                }
                            }
                        }
                    }
                }

                // Order Summary
                item(key = "summary_card") {
                    OrderSummaryCard(summary = summary)
                }
            }

            // Sticky Proceed Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                color = EzyWhite,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ödenecek Tutar",
                            style = MaterialTheme.typography.labelSmall,
                            color = EzyTextSecondary
                        )
                        Text(
                            text = formatTry(summary.total),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EzyOrange
                        )
                    }
                    Button(
                        onClick = onProceedToCheckout,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("proceed_checkout_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                    ) {
                        Text("Sepeti Onayla", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun CheckoutScreen(
    addresses: List<Address>,
    summary: CheckoutSummary,
    isBusy: Boolean,
    onBack: () -> Unit,
    onAddAddressClick: () -> Unit,
    onConfirmOrder: (Address, PaymentMethod, String, String) -> Unit
) {
    var selectedAddressId by remember(addresses) {
        mutableStateOf(
            addresses.firstOrNull { it.defaultAddress }?.id
                ?: addresses.firstOrNull()?.id
        )
    }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.CARD_TEST) }
    var cardHolder by remember { mutableStateOf("") }
    var cardDigits by remember { mutableStateOf("") }

    val activeAddress = addresses.firstOrNull { it.id == selectedAddressId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        Surface(color = EzyWhite, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                }
                Text(
                    text = "Güvenli Ödeme",
                    style = MaterialTheme.typography.titleLarge,
                    color = EzyTextPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Address Selection
            item(key = "addr_section") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = EzyWhite,
                    border = BorderStroke(1.dp, EzyDivider)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = EzyOrange)
                                Spacer(Modifier.width(6.dp))
                                Text("Teslimat Adresi", style = MaterialTheme.typography.titleMedium)
                            }
                            TextButton(onClick = onAddAddressClick) {
                                Text("+ Yeni Adres")
                            }
                        }

                        if (addresses.isEmpty()) {
                            OutlinedButton(
                                onClick = onAddAddressClick,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Devam etmek için adres ekleyin")
                            }
                        } else {
                            addresses.forEach { addr ->
                                val selected = addr.id == selectedAddressId
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedAddressId = addr.id },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) EzyOrangeSoft else EzyBackground,
                                    border = BorderStroke(1.dp, if (selected) EzyOrange else EzyDivider)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { selectedAddressId = addr.id },
                                            colors = RadioButtonDefaults.colors(selectedColor = EzyOrange)
                                        )
                                        Column {
                                            Text(
                                                text = "${addr.title} · ${addr.fullName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EzyTextPrimary
                                            )
                                            Text(
                                                text = "${addr.addressLine}, ${addr.district}/${addr.city}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EzyTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Payment Method Selection
            item(key = "payment_section") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = EzyWhite,
                    border = BorderStroke(1.dp, EzyDivider)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Payment, contentDescription = null, tint = EzyOrange)
                            Spacer(Modifier.width(6.dp))
                            Text("Ödeme Yöntemi", style = MaterialTheme.typography.titleMedium)
                        }

                        PaymentMethod.entries.forEach { method ->
                            val selected = selectedPayment == method
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedPayment = method },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) EzyOrangeSoft else EzyBackground,
                                border = BorderStroke(1.dp, if (selected) EzyOrange else EzyDivider)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { selectedPayment = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = EzyOrange)
                                    )
                                    Column {
                                        Text(method.labelTr, style = MaterialTheme.typography.titleSmall)
                                        Text(method.subtitleTr, style = MaterialTheme.typography.labelSmall, color = EzyTextSecondary)
                                    }
                                }
                            }
                        }

                        if (selectedPayment != PaymentMethod.WIRE_TRANSFER) {
                            Spacer(Modifier.height(4.dp))
                            OutlinedTextField(
                                value = cardHolder,
                                onValueChange = { cardHolder = it },
                                label = { Text("Kart Üzerindeki İsim (Test)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cardDigits,
                                onValueChange = { cardDigits = it.filter { ch -> ch.isDigit() }.take(16) },
                                label = { Text("Test Kart Numarası (Saklanmaz)") },
                                placeholder = { Text("4242 •••• •••• 4242") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = EzySuccessSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Security, contentDescription = null, tint = EzySuccess, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Kart numaraları hiçbir zaman veritabanına kaydedilmez. Sadece son 4 hane ve işlem referansı tutulur.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EzySuccess
                                )
                            }
                        }
                    }
                }
            }

            item(key = "checkout_summary") {
                OrderSummaryCard(summary = summary)
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            color = EzyWhite,
            shadowElevation = 8.dp
        ) {
            Button(
                onClick = {
                    if (activeAddress != null) {
                        onConfirmOrder(activeAddress, selectedPayment, cardHolder, cardDigits)
                    }
                },
                enabled = activeAddress != null && !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp)
                    .testTag("confirm_order_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = EzyWhite, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = "Siparişi Tamamla · ${formatTry(summary.total)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryCard(summary: CheckoutSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = EzyWhite,
        border = BorderStroke(1.dp, EzyDivider)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Sipariş Özeti", style = MaterialTheme.typography.titleMedium, color = EzyTextPrimary)
            SummaryRow("Ürün Toplamı", formatTry(summary.subtotal))
            SummaryRow(
                "Kargo Ücreti",
                if (summary.shippingFee == 0.0) "Ücretsiz" else formatTry(summary.shippingFee),
                valueColor = if (summary.shippingFee == 0.0) EzySuccess else EzyTextPrimary
            )
            if (summary.discountAmount > 0.0) {
                SummaryRow(
                    "Kupon İndirimi (${summary.appliedCouponCode})",
                    "-${formatTry(summary.discountAmount)}",
                    valueColor = EzySuccess
                )
            }
            HorizontalDivider(color = EzyDivider)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Toplam", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(
                    formatTry(summary.total),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = EzyOrange
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = EzyTextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = EzyTextSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
    }
}
