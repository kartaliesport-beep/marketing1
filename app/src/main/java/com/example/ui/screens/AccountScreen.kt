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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.components.EzyYoTopHeader
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyError
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

@Composable
fun AccountScreen(
    userProfile: UserProfile?,
    fallbackEmail: String,
    isAdmin: Boolean,
    orderCount: Int,
    favoriteCount: Int,
    reviewCount: Int,
    cartCount: Int,
    unreadNotifications: Int,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onAddressesClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onReviewsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSellerPanelClick: () -> Unit,
    onAdminPanelClick: () -> Unit,
    showSignOut: Boolean = false,
    isLocalMode: Boolean = false,
    onSignOutClick: () -> Unit = {}
) {
    val displayName = userProfile?.displayName?.ifBlank { "EzyYo Kullanıcısı" } ?: "EzyYo Kullanıcısı"
    val email = userProfile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail
    val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "E"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        EzyYoTopHeader(
            title = "Hesabım",
            cartCount = cartCount,
            unreadNotifications = unreadNotifications,
            onSearchClick = {},
            onNotificationsClick = onNotificationsClick,
            onCartClick = onCartClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile Card
            item(key = "profile_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = EzyWhite,
                    border = BorderStroke(1.dp, EzyDivider)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(EzyOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = EzyWhite
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(displayName, style = MaterialTheme.typography.titleLarge, color = EzyTextPrimary)
                            Text(
                                text = email.ifBlank { "Misafir oturumu (Yerel mod)" },
                                style = MaterialTheme.typography.bodySmall,
                                color = EzyTextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(shape = RoundedCornerShape(6.dp), color = EzyOrangeSoft) {
                                Text(
                                    text = when {
                                        userProfile?.sellerStatus == "APPROVED" -> "Onaylı Satıcı"
                                        userProfile?.sellerStatus == "PENDING" -> "Satıcı Başvurusu İnceleniyor"
                                        isLocalMode -> "Yerel Mod"
                                        isAdmin -> "Yönetici Hesabı"
                                        else -> "Standart Üye"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EzyOrange,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Counters
            item(key = "counters") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniTile("Sipariş", orderCount.toString(), Modifier.weight(1f), onOrdersClick)
                    StatMiniTile("Favori", favoriteCount.toString(), Modifier.weight(1f), onFavoritesClick)
                    StatMiniTile("Yorum", reviewCount.toString(), Modifier.weight(1f), onReviewsClick)
                }
            }

            // Marketplace Panels
            item(key = "panels") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = EzyWhite,
                    border = BorderStroke(1.dp, EzyDivider)
                ) {
                    Column {
                        AccountMenuItem(
                            icon = Icons.Rounded.Storefront,
                            title = "Satıcı Paneli",
                            subtitle = "Mağaza aç, ürün ekle ve siparişlerini yönet",
                            tint = EzyOrange,
                            testTag = "open_seller_panel_button",
                            onClick = onSellerPanelClick
                        )
                        if (isAdmin) {
                            AccountMenuItem(
                                icon = Icons.Rounded.AdminPanelSettings,
                                title = "Yönetici (Admin) Paneli",
                                subtitle = "Satıcı onayı, kategoriler, kuponlar ve ayarlar",
                                tint = EzyOrange,
                                testTag = "open_admin_panel_button",
                                onClick = onAdminPanelClick
                            )
                        }
                    }
                }
            }

            // Shopping Menu
            item(key = "menu_list") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = EzyWhite,
                    border = BorderStroke(1.dp, EzyDivider)
                ) {
                    Column {
                        AccountMenuItem(Icons.Rounded.ReceiptLong, "Sipariş Geçmişim", "Sipariş durumu ve kargo takibi", onClick = onOrdersClick)
                        AccountMenuItem(Icons.Rounded.LocationOn, "Adreslerim", "Teslimat adreslerini düzenle", onClick = onAddressesClick)
                        AccountMenuItem(Icons.Rounded.Favorite, "Favorilerim", "Kaydettiğin ürünler", onClick = onFavoritesClick)
                        AccountMenuItem(Icons.Rounded.RateReview, "Değerlendirmelerim", "Yazdığın ürün yorumları", onClick = onReviewsClick)
                        AccountMenuItem(Icons.Rounded.Notifications, "Bildirimler", "$unreadNotifications okunmamış bildirim", onClick = onNotificationsClick)
                        AccountMenuItem(Icons.Rounded.Settings, "Hesap Ayarları", "Profil ve iletişim bilgileri", onClick = onSettingsClick)
                    }
                }
            }

            if (showSignOut) {
                item(key = "sign_out") {
                    OutlinedButton(
                        onClick = onSignOutClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sign_out_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EzyError.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EzyError)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Çıkış Yap", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniTile(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = EzyWhite,
        border = BorderStroke(1.dp, EzyDivider)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = EzyOrange)
            Text(label, style = MaterialTheme.typography.labelMedium, color = EzyTextSecondary)
        }
    }
}

@Composable
private fun AccountMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color = EzyTextPrimary,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (tint == EzyOrange) EzyOrangeSoft else EzyBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = EzyTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = EzyTextSecondary
        )
    }
}
