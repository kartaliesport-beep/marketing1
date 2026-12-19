package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildFriendly
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyError
import com.example.ui.theme.EzyErrorSoft
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyStar
import com.example.ui.theme.EzySuccess
import com.example.ui.theme.EzySuccessSoft
import com.example.ui.theme.EzySurfaceAlt
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWarning
import com.example.ui.theme.EzyWarningSoft
import com.example.ui.theme.EzyWhite
import java.text.NumberFormat
import java.util.Locale

private val turkishLocale = Locale.forLanguageTag("tr-TR")

fun formatTry(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(turkishLocale).apply {
        minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        maximumFractionDigits = 2
    }
    return "${nf.format(amount)} TL"
}

fun drawableForKey(imageKey: String): Int = when (imageKey) {
    "img_banner_deals" -> R.drawable.img_banner_deals
    "img_banner_fashion" -> R.drawable.img_banner_fashion
    "img_banner_home" -> R.drawable.img_banner_home
    "img_banner_cosmetics" -> R.drawable.img_banner_cosmetics
    else -> R.drawable.img_banner_deals
}

fun categoryIconForKey(iconKey: String): ImageVector = when (iconKey) {
    "devices" -> Icons.Rounded.Devices
    "smartphone" -> Icons.Rounded.Smartphone
    "laptop" -> Icons.Rounded.Laptop
    "checkroom" -> Icons.Rounded.Checkroom
    "directions_run" -> Icons.Rounded.DirectionsRun
    "spa" -> Icons.Rounded.Spa
    "weekend" -> Icons.Rounded.Weekend
    "fitness_center" -> Icons.Rounded.FitnessCenter
    "toys" -> Icons.Rounded.Toys
    "child_friendly" -> Icons.Rounded.ChildFriendly
    "directions_car" -> Icons.Rounded.DirectionsCar
    "local_grocery_store" -> Icons.Rounded.LocalGroceryStore
    else -> Icons.Rounded.Storefront
}

@Composable
fun EzyYoLogo(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(EzyOrange),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = "EzyYo",
                tint = EzyWhite,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(7.dp))
        Text(
            text = "Ezy",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = EzyTextPrimary
        )
        Text(
            text = "Yo",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = EzyOrange
        )
    }
}

@Composable
fun EzyYoTopHeader(
    cartCount: Int,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = EzyWhite,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = EzyTextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    EzyYoLogo(modifier = Modifier.weight(1f))
                }

                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("top_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifications > 0) {
                                Badge(containerColor = EzyOrange, contentColor = EzyWhite) {
                                    Text(
                                        text = unreadNotifications.coerceAtMost(9).toString(),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Bildirimler",
                            tint = EzyTextPrimary
                        )
                    }
                }

                IconButton(
                    onClick = onCartClick,
                    modifier = Modifier.testTag("top_cart_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(containerColor = EzyOrange, contentColor = EzyWhite) {
                                    Text(
                                        text = cartCount.coerceAtMost(99).toString(),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = "Sepet",
                            tint = EzyTextPrimary
                        )
                    }
                }
            }

            if (title == null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        .height(48.dp)
                        .clickable { onSearchClick() }
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(12.dp),
                    color = EzySurfaceAlt,
                    border = BorderStroke(1.dp, EzyDivider)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Ara",
                            tint = EzyOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Ürün, marka veya mağaza ara...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EzyTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductVisual(
    imageKey: String,
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (imageUrl.isNotBlank() && (imageUrl.startsWith("https://") || imageUrl.startsWith("http://"))) {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
            error = painterResource(drawableForKey(imageKey)),
            placeholder = painterResource(drawableForKey(imageKey))
        )
    } else {
        Image(
            painter = painterResource(drawableForKey(imageKey)),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onProductClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val heartColor by animateColorAsState(
        targetValue = if (isFavorite) EzyOrange else EzyTextSecondary,
        label = "fav_color"
    )

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onProductClick() }
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = EzyWhite),
        border = BorderStroke(1.dp, EzyDivider),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .background(EzySurfaceAlt)
            ) {
                ProductVisual(
                    imageKey = product.imageKey,
                    imageUrl = product.imageUrl,
                    contentDescription = product.title,
                    modifier = Modifier.fillMaxSize()
                )

                if (product.discountPercent > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = EzyOrange
                    ) {
                        Text(
                            text = "%${product.discountPercent}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EzyWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("fav_toggle_${product.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(EzyWhite.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = heartColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.storeName,
                    style = MaterialTheme.typography.labelSmall,
                    color = EzyTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = EzyTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = EzyStar,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = String.format(turkishLocale, "%.1f", product.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = EzyTextPrimary
                    )
                    Text(
                        text = " (${product.reviewCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = EzyTextSecondary
                    )
                }

                if (product.freeShipping) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            tint = EzySuccess,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Ücretsiz Kargo",
                            style = MaterialTheme.typography.labelSmall,
                            color = EzySuccess
                        )
                    }
                } else {
                    Spacer(Modifier.height(14.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (product.oldPrice > product.price) {
                            Text(
                                text = formatTry(product.oldPrice),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = EzyTextSecondary,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = formatTry(product.price),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = EzyOrange,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = onAddToCartClick,
                        modifier = Modifier.testTag("add_cart_${product.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EzyOrangeSoft)
                                .border(1.dp, EzyOrange.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddShoppingCart,
                                contentDescription = "Sepete Ekle",
                                tint = EzyOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = EzyTextPrimary
        )
        if (actionText != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onActionClick() }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = EzyOrange
                )
            }
        }
    }
}

@Composable
fun OrderStatusChip(status: String) {
    val parsed = enumValues<OrderStatus>().firstOrNull { it.name == status } ?: OrderStatus.PENDING
    val (bg, fg) = when (parsed) {
        OrderStatus.PENDING -> EzyWarningSoft to EzyWarning
        OrderStatus.PREPARING -> EzyOrangeSoft to EzyOrange
        OrderStatus.SHIPPED -> Color(0xFFE8F1FD) to Color(0xFF1A73E8)
        OrderStatus.DELIVERED -> EzySuccessSoft to EzySuccess
        OrderStatus.CANCELLED -> EzyErrorSoft to EzyError
        OrderStatus.RETURN_REQUESTED -> EzyWarningSoft to EzyWarning
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = parsed.labelTr,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(EzyOrangeSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EzyOrange,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = EzyTextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = EzyTextSecondary
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun EzyYoMessageBanner(message: String, isError: Boolean = false, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) EzyErrorSoft else EzySuccessSoft,
        border = BorderStroke(1.dp, (if (isError) EzyError else EzySuccess).copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) EzyError else EzySuccess,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Kapat",
                    tint = if (isError) EzyError else EzySuccess,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
