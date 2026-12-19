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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Address
import com.example.data.model.AppNotification
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Review
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.formatTry
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyError
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyStar
import com.example.ui.theme.EzySuccess
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

@Composable
private fun SubPageTopBar(title: String, onBack: () -> Unit) {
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
            Text(title, style = MaterialTheme.typography.titleLarge, color = EzyTextPrimary)
        }
    }
}

@Composable
fun OrdersScreen(
    orders: List<Order>,
    onBack: () -> Unit,
    onCancelOrder: (String) -> Unit,
    onRequestReturn: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(EzyBackground)) {
        SubPageTopBar("Siparişlerim", onBack)
        if (orders.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.ReceiptLong,
                title = "Henüz Siparişiniz Yok",
                subtitle = "Verdiğiniz siparişleri ve kargo durumlarını burada takip edebilirsiniz."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders, key = { it.id }) { order ->
                    OrderCard(
                        order = order,
                        onCancel = { onCancelOrder(order.id) },
                        onReturn = { onRequestReturn(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, onCancel: () -> Unit, onReturn: () -> Unit) {
    val steps = listOf(OrderStatus.PENDING, OrderStatus.PREPARING, OrderStatus.SHIPPED, OrderStatus.DELIVERED)
    val currentIdx = steps.indexOfFirst { it.name == order.status }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = EzyWhite,
        border = BorderStroke(1.dp, EzyDivider)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Takip No: ${order.trackingCode.ifBlank { order.id }}",
                        style = MaterialTheme.typography.titleSmall,
                        color = EzyTextPrimary
                    )
                    Text(
                        text = "${order.items.size} ürün · Ref: ${order.paymentRef}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EzyTextSecondary
                    )
                }
                OrderStatusChip(order.status)
            }

            if (currentIdx >= 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.forEachIndexed { idx, step ->
                        val reached = idx <= currentIdx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (reached) EzyOrange else EzyDivider),
                                contentAlignment = Alignment.Center
                            ) {
                                if (reached) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EzyWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = when (step) {
                                    OrderStatus.PENDING -> "Alındı"
                                    OrderStatus.PREPARING -> "Hazır"
                                    OrderStatus.SHIPPED -> "Kargo"
                                    else -> "Teslim"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (reached) EzyOrange else EzyTextSecondary
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = EzyDivider)

            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.quantity}x ${item.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EzyTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formatTry(item.unitPrice * item.quantity),
                        style = MaterialTheme.typography.labelMedium,
                        color = EzyTextPrimary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = EzyTextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = formatTry(order.totalAmount),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = EzyOrange
                    )
                }
                when (order.status) {
                    OrderStatus.PENDING.name -> {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, EzyError.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EzyError)
                        ) {
                            Text("İptal Et", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    OrderStatus.DELIVERED.name -> {
                        OutlinedButton(
                            onClick = onReturn,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, EzyOrange),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EzyOrange)
                        ) {
                            Text("İade Talebi", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddressesScreen(
    addresses: List<Address>,
    onBack: () -> Unit,
    onSaveAddress: (String?, String, String, String, String, String, String, Boolean) -> Unit,
    onDeleteAddress: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Address?>(null) }

    Scaffold(
        containerColor = EzyBackground,
        topBar = { SubPageTopBar("Adreslerim", onBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showDialog = true },
                containerColor = EzyOrange,
                contentColor = EzyWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Yeni Adres")
            }
        }
    ) { padding ->
        if (addresses.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.LocationOn,
                title = "Kayıtlı Adres Yok",
                subtitle = "Hızlı teslimat için ev veya iş adresinizi ekleyin.",
                actionLabel = "Adres Ekle",
                onAction = { editing = null; showDialog = true },
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(addresses, key = { it.id }) { addr ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = EzyWhite,
                        border = BorderStroke(1.dp, if (addr.defaultAddress) EzyOrange else EzyDivider)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(addr.title, style = MaterialTheme.typography.titleMedium, color = EzyTextPrimary)
                                    if (addr.defaultAddress) {
                                        Spacer(Modifier.width(8.dp))
                                        Surface(shape = RoundedCornerShape(6.dp), color = EzyOrangeSoft) {
                                            Text(
                                                "Varsayılan",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EzyOrange,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editing = addr; showDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Düzenle", tint = EzyTextSecondary)
                                    }
                                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil", tint = EzyError)
                                    }
                                }
                            }
                            Text(addr.fullName, style = MaterialTheme.typography.titleSmall, color = EzyTextPrimary)
                            Text("${addr.addressLine}, ${addr.district}/${addr.city}", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                            Text(addr.phone, style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddressEditorDialog(
            existing = editing,
            onDismiss = { showDialog = false },
            onSave = { title, name, phone, city, district, line, isDef ->
                onSaveAddress(editing?.id, title, name, phone, city, district, line, isDef)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AddressEditorDialog(
    existing: Address?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "Ev") }
    var fullName by remember { mutableStateOf(existing?.fullName ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var city by remember { mutableStateOf(existing?.city ?: "") }
    var district by remember { mutableStateOf(existing?.district ?: "") }
    var line by remember { mutableStateOf(existing?.addressLine ?: "") }
    var defaultAddr by remember { mutableStateOf(existing?.defaultAddress ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EzyWhite,
        title = { Text(if (existing == null) "Yeni Adres Ekle" else "Adresi Düzenle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Başlık (Ev, İş)") }, singleLine = true)
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Ad Soyad") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefon") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("İl") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("İlçe") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = line, onValueChange = { line = it }, label = { Text("Açık Adres") }, minLines = 2)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = defaultAddr,
                        onCheckedChange = { defaultAddr = it },
                        colors = CheckboxDefaults.colors(checkedColor = EzyOrange)
                    )
                    Text("Varsayılan adres olarak ayarla", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, fullName, phone, city, district, line, defaultAddr) },
                enabled = title.isNotBlank() && fullName.length >= 2 && city.length >= 2 && line.length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(EzyBackground)) {
        SubPageTopBar("Bildirimler", onBack)
        if (notifications.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Notifications,
                title = "Bildirim Yok",
                subtitle = "Sipariş güncellemeleri ve kampanyalar burada görünecek."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { if (!notif.read) onMarkRead(notif.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (notif.read) EzyWhite else EzyOrangeSoft,
                        border = BorderStroke(1.dp, if (notif.read) EzyDivider else EzyOrange.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall, color = EzyTextPrimary)
                                if (!notif.read) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EzyOrange))
                                }
                            }
                            Text(notif.message, style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyReviewsScreen(reviews: List<Review>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(EzyBackground)) {
        SubPageTopBar("Değerlendirmelerim", onBack)
        if (reviews.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.RateReview,
                title = "Henüz Yorum Yapmadınız",
                subtitle = "Ürün detay sayfalarından deneyimlerinizi paylaşabilirsiniz."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(reviews, key = { it.id }) { rev ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = EzyWhite,
                        border = BorderStroke(1.dp, EzyDivider)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row {
                                repeat(5) { idx ->
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < rev.rating) EzyStar else EzyDivider,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = EzyTextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountSettingsScreen(
    userProfile: UserProfile?,
    isLocalMode: Boolean = false,
    onBack: () -> Unit,
    onSaveProfile: (String, String) -> Unit
) {
    var name by remember(userProfile) { mutableStateOf(userProfile?.displayName ?: "") }
    var phone by remember(userProfile) { mutableStateOf(userProfile?.phone ?: "") }

    Column(modifier = Modifier.fillMaxSize().background(EzyBackground)) {
        SubPageTopBar("Hesap Ayarları", onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = EzyWhite,
                border = BorderStroke(1.dp, EzyDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Ad Soyad") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Telefon Numarası") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (isLocalMode) {
                        OutlinedTextField(
                            value = "Misafir / Yerel Kullanım",
                            onValueChange = {},
                            label = { Text("Oturum Modu") },
                            enabled = false,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    } else {
                        OutlinedTextField(
                            value = userProfile?.email ?: "",
                            onValueChange = {},
                            label = { Text("E-Posta (Google Hesabı)") },
                            enabled = false,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    Button(
                        onClick = { onSaveProfile(name, phone) },
                        enabled = name.trim().isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                    ) {
                        Text("Değişiklikleri Kaydet", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = EzyWhite,
                border = BorderStroke(1.dp, EzyDivider)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EzySuccess)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isLocalMode) {
                            "Google ile giriş şu an kapalıdır. Yaptığınız değişiklikler bu oturumda yerel olarak tutulur."
                        } else {
                            "Hesabınız Google Kimlik Doğrulama ile korunmaktadır."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = EzyTextSecondary
                    )
                }
            }
        }
    }
}
