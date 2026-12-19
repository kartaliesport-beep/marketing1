package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Banner
import com.example.data.model.Category
import com.example.data.model.Coupon
import com.example.data.model.GlobalSettings
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.Store
import com.example.data.model.UserProfile
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.formatTry
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyError
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzySuccess
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    users: List<UserProfile>,
    stores: List<Store>,
    categories: List<Category>,
    products: List<Product>,
    orders: List<Order>,
    coupons: List<Coupon>,
    banners: List<Banner>,
    settings: GlobalSettings,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onUpdateStoreStatus: (Store, String, Double) -> Unit,
    onSaveCategory: (String?, String, String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, String) -> Unit,
    onSaveCoupon: (String, Long, Double, Double, String) -> Unit,
    onToggleCoupon: (Coupon) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onSaveBanner: (String, String, String, String, String) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveSettings: (Double, Double, Double, String, Boolean) -> Unit,
    onBroadcastNotification: (String, String) -> Unit
) {
    if (!isAdmin) {
        Column(modifier = Modifier.fillMaxSize().background(EzyBackground), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Bu alana erişim yetkiniz bulunmamaktadır.", style = MaterialTheme.typography.titleMedium, color = EzyError)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = EzyOrange)) { Text("Geri Dön") }
        }
        return
    }

    val tabs = listOf("Özet", "Satıcılar", "Kategoriler", "Ürünler", "Siparişler", "Kuponlar", "Banner", "Bildirim")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().background(EzyBackground)) {
        Surface(color = EzyWhite, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                }
                Text("Yönetici Paneli", style = MaterialTheme.typography.titleLarge, color = EzyTextPrimary)
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = EzyWhite,
            contentColor = EzyOrange,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewTab(users, stores, products, orders, settings, onSeedCatalog, onSaveSettings)
            1 -> AdminStoresTab(stores, onUpdateStoreStatus)
            2 -> AdminCategoriesTab(categories, onSaveCategory, onDeleteCategory)
            3 -> AdminProductsTab(products, onDeleteProduct)
            4 -> AdminOrdersTab(orders, onUpdateOrderStatus)
            5 -> AdminCouponsTab(coupons, onSaveCoupon, onToggleCoupon, onDeleteCoupon)
            6 -> AdminBannersTab(banners, categories, onSaveBanner, onDeleteBanner)
            7 -> AdminBroadcastTab(users.size, onBroadcastNotification)
        }
    }
}

@Composable
private fun AdminOverviewTab(
    users: List<UserProfile>,
    stores: List<Store>,
    products: List<Product>,
    orders: List<Order>,
    settings: GlobalSettings,
    onSeedCatalog: () -> Unit,
    onSaveSettings: (Double, Double, Double, String, Boolean) -> Unit
) {
    val gmv = orders.filter { it.status != "CANCELLED" }.sumOf { it.totalAmount }
    var commission by remember(settings) { mutableStateOf(settings.defaultCommissionRate.toString()) }
    var freeThreshold by remember(settings) { mutableStateOf(settings.freeShippingThreshold.toString()) }
    var shippingFee by remember(settings) { mutableStateOf(settings.standardShippingFee.toString()) }
    var announcement by remember(settings) { mutableStateOf(settings.announcementText) }
    var maintenance by remember(settings) { mutableStateOf(settings.maintenanceMode) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Toplam Ciro", formatTry(gmv), Modifier.weight(1f))
                KpiCard("Sipariş", orders.size.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Kullanıcı", users.size.toString(), Modifier.weight(1f))
                KpiCard("Satıcı / Mağaza", stores.size.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Aktif Ürün", products.size.toString(), Modifier.weight(1f))
                KpiCard("Bekleyen Mağaza", stores.count { it.status == "PENDING" }.toString(), Modifier.weight(1f))
            }
        }
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sistem & Komisyon Ayarları", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = commission, onValueChange = { commission = it }, label = { Text("Komisyon (%)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = shippingFee, onValueChange = { shippingFee = it }, label = { Text("Kargo (TL)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = freeThreshold, onValueChange = { freeThreshold = it }, label = { Text("Ücretsiz Kargo Limiti (TL)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("Ana Sayfa Duyurusu") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Bakım Modu", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = maintenance, onCheckedChange = { maintenance = it }, colors = SwitchDefaults.colors(checkedThumbColor = EzyOrange))
                    }
                    Button(
                        onClick = {
                            onSaveSettings(
                                commission.toDoubleOrNull() ?: 12.0,
                                freeThreshold.toDoubleOrNull() ?: 500.0,
                                shippingFee.toDoubleOrNull() ?: 49.9,
                                announcement,
                                maintenance
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                    ) { Text("Ayarları Kaydet") }
                    OutlinedButton(onClick = onSeedCatalog, modifier = Modifier.fillMaxWidth()) {
                        Text("Başlangıç Kataloğunu Yükle")
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = EzyTextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = EzyOrange)
        }
    }
}

@Composable
private fun AdminStoresTab(stores: List<Store>, onUpdateStoreStatus: (Store, String, Double) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(stores, key = { it.id }) { store ->
            Surface(shape = RoundedCornerShape(14.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(store.name, style = MaterialTheme.typography.titleMedium)
                            Text("${store.category} · ${store.city} · Komisyon: %${store.commissionRate}", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = EzyOrangeSoft) {
                            Text(store.status, style = MaterialTheme.typography.labelSmall, color = EzyOrange, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onUpdateStoreStatus(store, "APPROVED", store.commissionRate) },
                            colors = ButtonDefaults.buttonColors(containerColor = EzySuccess, contentColor = EzyWhite)
                        ) { Text("Onayla") }
                        OutlinedButton(onClick = { onUpdateStoreStatus(store, "REJECTED", store.commissionRate) }) { Text("Reddet") }
                        OutlinedButton(onClick = { onUpdateStoreStatus(store, "SUSPENDED", store.commissionRate) }) { Text("Askıya Al") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<Category>,
    onSaveCategory: (String?, String, String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Yeni Kategori Adı") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onSaveCategory(null, newName, "category", categories.size.toLong() + 1L)
                        newName = ""
                    },
                    enabled = newName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                ) { Text("Ekle") }
            }
        }
        items(categories, key = { it.id }) { cat ->
            Surface(shape = RoundedCornerShape(12.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${cat.sortOrder}. ${cat.name}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil", tint = EzyError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminProductsTab(products: List<Product>, onDeleteProduct: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(products, key = { it.id }) { p ->
            Surface(shape = RoundedCornerShape(12.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleSmall)
                        Text("${p.storeName} · Stok: ${p.stock} · ${formatTry(p.price)}", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                    }
                    IconButton(onClick = { onDeleteProduct(p.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil", tint = EzyError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrdersTab(orders: List<Order>, onUpdateOrderStatus: (String, String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(orders, key = { it.id }) { order ->
            Surface(shape = RoundedCornerShape(14.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${order.customerName} · ${order.trackingCode}", style = MaterialTheme.typography.titleSmall)
                        OrderStatusChip(order.status)
                    }
                    Text(formatTry(order.totalAmount), style = MaterialTheme.typography.titleMedium, color = EzyOrange)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(OrderStatus.entries) { st ->
                            OutlinedButton(onClick = { onUpdateOrderStatus(order.id, st.name) }) {
                                Text(st.labelTr, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCouponsTab(
    coupons: List<Coupon>,
    onSaveCoupon: (String, Long, Double, Double, String) -> Unit,
    onToggleCoupon: (Coupon) -> Unit,
    onDeleteCoupon: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var pct by remember { mutableStateOf("10") }
    var minAmt by remember { mutableStateOf("250") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Yeni Kupon Oluştur", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Kod") }, singleLine = true, modifier = Modifier.weight(1.2f))
                        OutlinedTextField(value = pct, onValueChange = { pct = it.filter(Char::isDigit) }, label = { Text("%") }, singleLine = true, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(value = minAmt, onValueChange = { minAmt = it.filter(Char::isDigit) }, label = { Text("Min TL") }, singleLine = true, modifier = Modifier.weight(0.9f))
                    }
                    Button(
                        onClick = {
                            onSaveCoupon(code, pct.toLongOrNull() ?: 10L, minAmt.toDoubleOrNull() ?: 0.0, 1000.0, "Kampanya kuponu")
                            code = ""
                        },
                        enabled = code.trim().length >= 3,
                        colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                    ) { Text("Kupon Ekle") }
                }
            }
        }
        items(coupons, key = { it.id }) { c ->
            Surface(shape = RoundedCornerShape(12.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${c.code} · %${c.discountPercent}", style = MaterialTheme.typography.titleSmall)
                        Text("Min: ${formatTry(c.minOrderAmount)}", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                    }
                    Switch(checked = c.active, onCheckedChange = { onToggleCoupon(c) }, colors = SwitchDefaults.colors(checkedThumbColor = EzyOrange))
                    IconButton(onClick = { onDeleteCoupon(c.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil", tint = EzyError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBannersTab(
    banners: List<Banner>,
    categories: List<Category>,
    onSaveBanner: (String, String, String, String, String) -> Unit,
    onDeleteBanner: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("KAMPANYA") }
    var imageKey by remember { mutableStateOf("img_banner_deals") }
    val keys = listOf("img_banner_deals", "img_banner_fashion", "img_banner_home", "img_banner_cosmetics")

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Yeni Banner Ekle", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Başlık") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Alt Başlık") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Etiket") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(keys) { k -> FilterChip(selected = imageKey == k, onClick = { imageKey = k }, label = { Text(k.removePrefix("img_banner_")) }) }
                    }
                    Button(
                        onClick = {
                            onSaveBanner(title, subtitle, badge, imageKey, categories.firstOrNull()?.id ?: "")
                            title = ""
                            subtitle = ""
                        },
                        enabled = title.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                    ) { Text("Banner Oluştur") }
                }
            }
        }
        items(banners, key = { it.id }) { b ->
            Surface(shape = RoundedCornerShape(12.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(b.title, style = MaterialTheme.typography.titleSmall)
                        Text("${b.badge} · ${b.subtitle}", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                    }
                    IconButton(onClick = { onDeleteBanner(b.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil", tint = EzyError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBroadcastTab(userCount: Int, onBroadcast: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(14.dp), color = EzyWhite, border = BorderStroke(1.dp, EzyDivider)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Toplu Kampanya Bildirimi Gönder", style = MaterialTheme.typography.titleMedium)
                Text("Kayıtlı $userCount kullanıcıya bildirim gönderilir.", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Bildirim Başlığı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Mesaj") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onBroadcast(title, message)
                        title = ""
                        message = ""
                    },
                    enabled = title.isNotBlank() && message.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                ) { Text("Bildirimi Gönder") }
            }
        }
    }
}
