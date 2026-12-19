package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class RoleLabel { USER, SELLER, ADMIN }
enum class SellerStatus { NONE, PENDING, APPROVED, REJECTED }
enum class StoreStatus { PENDING, APPROVED, REJECTED, SUSPENDED }
enum class ProductStatus { ACTIVE, INACTIVE }
enum class OrderStatus(val labelTr: String) {
    PENDING("Sipariş Alındı"),
    PREPARING("Hazırlanıyor"),
    SHIPPED("Kargoya Verildi"),
    DELIVERED("Teslim Edildi"),
    CANCELLED("İptal Edildi"),
    RETURN_REQUESTED("İade Talebi")
}
enum class PaymentMethod(val labelTr: String, val subtitleTr: String) {
    CARD_TEST("Kredi / Banka Kartı (Test)", "Test ödeme simülasyonu — kart bilgisi saklanmaz"),
    IYZICO_READY("İyzico (Altyapı Hazır)", "Güvenli sanal POS entegrasyon adaptörü"),
    PAYTR_READY("PayTR (Altyapı Hazır)", "Taksitli ödeme entegrasyon adaptörü"),
    SHOPIER_READY("Shopier (Altyapı Hazır)", "Hızlı link / kart ödeme adaptörü"),
    WIRE_TRANSFER("Havale / EFT", "Sipariş numarası ile banka transferi")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val roleLabel: String = "USER",
    val sellerStatus: String = "NONE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Address(
    @DocumentId val id: String = "",
    val title: String = "",
    val fullName: String = "",
    val phone: String = "",
    val city: String = "",
    val district: String = "",
    val addressLine: String = "",
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val title: String = "",
    val sellerId: String = "",
    val storeName: String = "",
    val unitPrice: Double = 0.0,
    val oldPrice: Double = 0.0,
    val quantity: Long = 1L,
    val imageKey: String = "img_banner_deals",
    val imageUrl: String = "",
    val freeShipping: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val title: String = "",
    val price: Double = 0.0,
    val oldPrice: Double = 0.0,
    val imageKey: String = "img_banner_deals",
    val storeName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RecentlyViewed(
    @DocumentId val id: String = "",
    val productId: String = "",
    @ServerTimestamp val viewedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "SYSTEM",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val iconKey: String = "category",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Banner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badge: String = "",
    val imageKey: String = "img_banner_deals",
    val categoryId: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Store(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val city: String = "",
    val taxNumber: String = "",
    val rating: Double = 4.8,
    val followerCount: Long = 0L,
    val commissionRate: Double = 12.0,
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val storeId: String = "",
    val storeName: String = "",
    val title: String = "",
    val description: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val price: Double = 0.0,
    val oldPrice: Double = 0.0,
    val stock: Long = 0L,
    val rating: Double = 4.5,
    val reviewCount: Long = 0L,
    val imageKey: String = "img_banner_deals",
    val imageUrl: String = "",
    val shippingInfo: String = "Ücretsiz Kargo",
    val freeShipping: Boolean = true,
    val bestSeller: Boolean = false,
    val newArrival: Boolean = false,
    val flashDeal: Boolean = false,
    val status: String = "ACTIVE",
    val tags: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val discountPercent: Int
        get() = if (oldPrice > price && oldPrice > 0.0) {
            (((oldPrice - price) / oldPrice) * 100.0).toInt().coerceIn(1, 95)
        } else 0
}

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderItem(
    val productId: String = "",
    val title: String = "",
    val sellerId: String = "",
    val storeName: String = "",
    val quantity: Long = 1L,
    val unitPrice: Double = 0.0,
    val imageKey: String = "img_banner_deals"
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val sellerIds: List<String> = emptyList(),
    val items: List<OrderItem> = emptyList(),
    val subtotal: Double = 0.0,
    val shippingFee: Double = 0.0,
    val discountAmount: Double = 0.0,
    val couponCode: String = "",
    val totalAmount: Double = 0.0,
    val paymentMethod: String = "CARD_TEST",
    val paymentRef: String = "",
    val cardLast4: String = "",
    val shippingAddressText: String = "",
    val status: String = "PENDING",
    val trackingCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Coupon(
    @DocumentId val id: String = "",
    val code: String = "",
    val discountPercent: Long = 10L,
    val minOrderAmount: Double = 0.0,
    val maxDiscountAmount: Double = 500.0,
    val expiresLabel: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalSettings(
    @DocumentId val id: String = "global",
    val defaultCommissionRate: Double = 12.0,
    val freeShippingThreshold: Double = 500.0,
    val standardShippingFee: Double = 49.90,
    val announcementText: String = "500 TL ve üzeri siparişlerde ücretsiz kargo!",
    val maintenanceMode: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
