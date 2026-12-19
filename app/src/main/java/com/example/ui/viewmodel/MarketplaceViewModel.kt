package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Address
import com.example.data.model.AppNotification
import com.example.data.model.Banner
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.Coupon
import com.example.data.model.FavoriteItem
import com.example.data.model.GlobalSettings
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.RecentlyViewed
import com.example.data.model.Review
import com.example.data.model.Store
import com.example.data.model.StoreStatus
import com.example.data.model.UserProfile
import com.example.data.payment.PaymentGatewayRegistry
import com.example.data.remote.DefaultCatalog
import com.example.data.repository.MarketplaceRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.UUID
import kotlin.math.roundToLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedbackBanner(
    val message: String,
    val isError: Boolean = false
)

data class CheckoutSummary(
    val subtotal: Double = 0.0,
    val shippingFee: Double = 0.0,
    val discountAmount: Double = 0.0,
    val appliedCouponCode: String = "",
    val total: Double = 0.0,
    val freeShippingRemaining: Double = 0.0
)

class MarketplaceViewModel(
    private val repository: MarketplaceRepository? = null,
    val currentUserId: String,
    val currentUserEmail: String,
    val isEmailVerified: Boolean
) : ViewModel() {

    val isLocalMode: Boolean = repository == null

    val isAdmin: Boolean =
        isLocalMode || (currentUserEmail.equals(DefaultCatalog.ADMIN_EMAIL, ignoreCase = true) && isEmailVerified)

    private val _feedback = MutableStateFlow<FeedbackBanner?>(null)
    val feedback: StateFlow<FeedbackBanner?> = _feedback.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _activeReviewsProductId = MutableStateFlow<String?>(null)

    // --- Local/Guest Mode In-Memory State (zero Firestore calls while unauthenticated) ---
    private val _localUserProfile = MutableStateFlow(
        UserProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = "EzyYo Kullanıcısı",
            email = currentUserEmail,
            phone = "",
            roleLabel = "USER",
            sellerStatus = "NONE",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )
    private val _localCategories = MutableStateFlow(DefaultCatalog.categories.map { it.second })
    private val _localBanners = MutableStateFlow(DefaultCatalog.banners.map { it.second })
    private val _localStores = MutableStateFlow(DefaultCatalog.stores.map { it.second })
    private val _localProducts = MutableStateFlow(DefaultCatalog.products.map { it.second })
    private val _localCoupons = MutableStateFlow(DefaultCatalog.coupons.map { it.second })
    private val _localSettings = MutableStateFlow(DefaultCatalog.defaultSettings)
    private val _localCartItems = MutableStateFlow<List<CartItem>>(emptyList())
    private val _localFavorites = MutableStateFlow<List<FavoriteItem>>(emptyList())
    private val _localRecentlyViewed = MutableStateFlow<List<RecentlyViewed>>(emptyList())
    private val _localAddresses = MutableStateFlow<List<Address>>(emptyList())
    private val _localNotifications = MutableStateFlow(
        listOf(
            AppNotification(
                id = "welcome_notif",
                title = "EzyYo'ya Hoş Geldiniz!",
                message = "HOSGELDIN kuponu ile ilk alışverişinizde %15 indirim fırsatını kaçırmayın.",
                type = "CAMPAIGN",
                read = false,
                createdAt = Timestamp.now()
            )
        )
    )
    private val _localOrders = MutableStateFlow<List<Order>>(emptyList())
    private val _localReviewsByProduct = MutableStateFlow<Map<String, List<Review>>>(emptyMap())

    private fun <T> Flow<T>.safeState(tag: String, initial: T): StateFlow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error in $tag", firestoreError ?: error)
            emit(initial)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initial
        )

    val userProfile: StateFlow<UserProfile?> =
        if (repository == null) _localUserProfile
        else repository.observeUserProfile(currentUserId).safeState("userProfile", null)

    val categories: StateFlow<List<Category>> =
        if (repository == null) _localCategories
        else repository.observeCategories()
            .map { list -> list.ifEmpty { DefaultCatalog.categories.map { it.second } } }
            .safeState("categories", DefaultCatalog.categories.map { it.second })

    val banners: StateFlow<List<Banner>> =
        if (repository == null) _localBanners
        else repository.observeBanners()
            .map { list -> list.ifEmpty { DefaultCatalog.banners.map { it.second } } }
            .safeState("banners", DefaultCatalog.banners.map { it.second })

    val stores: StateFlow<List<Store>> =
        if (repository == null) _localStores
        else repository.observeStores()
            .map { list -> list.ifEmpty { DefaultCatalog.stores.map { it.second } } }
            .safeState("stores", DefaultCatalog.stores.map { it.second })

    val products: StateFlow<List<Product>> =
        if (repository == null) _localProducts
        else repository.observeProducts()
            .map { list -> list.ifEmpty { DefaultCatalog.products.map { it.second } } }
            .safeState("products", DefaultCatalog.products.map { it.second })

    val coupons: StateFlow<List<Coupon>> =
        if (repository == null) _localCoupons
        else repository.observeCoupons()
            .map { list -> list.ifEmpty { DefaultCatalog.coupons.map { it.second } } }
            .safeState("coupons", DefaultCatalog.coupons.map { it.second })

    val settings: StateFlow<GlobalSettings> =
        if (repository == null) _localSettings
        else repository.observeGlobalSettings()
            .map { it ?: DefaultCatalog.defaultSettings }
            .safeState("settings", DefaultCatalog.defaultSettings)

    val cartItems: StateFlow<List<CartItem>> =
        if (repository == null) _localCartItems
        else repository.observeCart(currentUserId).safeState("cart", emptyList())

    val favorites: StateFlow<List<FavoriteItem>> =
        if (repository == null) _localFavorites
        else repository.observeFavorites(currentUserId).safeState("favorites", emptyList())

    val favoriteProductIds: StateFlow<Set<String>> = favorites
        .map { list -> list.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val recentlyViewedIds: StateFlow<List<RecentlyViewed>> =
        if (repository == null) _localRecentlyViewed
        else repository.observeRecentlyViewed(currentUserId).safeState("recentlyViewed", emptyList())

    val addresses: StateFlow<List<Address>> =
        if (repository == null) _localAddresses
        else repository.observeAddresses(currentUserId).safeState("addresses", emptyList())

    val notifications: StateFlow<List<AppNotification>> =
        if (repository == null) _localNotifications
        else repository.observeNotifications(currentUserId).safeState("notifications", emptyList())

    val unreadNotificationCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val cartItemCount: StateFlow<Int> = cartItems
        .map { list -> list.sumOf { it.quantity }.toInt() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val myOrders: StateFlow<List<Order>> =
        if (repository == null) _localOrders
        else repository.observeMyOrders(currentUserId).safeState("myOrders", emptyList())

    val myReviews: StateFlow<List<Review>> =
        if (repository == null) {
            _localReviewsByProduct
                .map { map ->
                    map.values.flatten()
                        .filter { it.userId == currentUserId }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            repository.observeAllUserReviews(currentUserId).safeState("myReviews", emptyList())
        }

    val sellerOrders: StateFlow<List<Order>> =
        if (repository == null) {
            _localOrders
                .map { list -> list.filter { currentUserId in it.sellerIds } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            repository.observeSellerOrders(currentUserId).safeState("sellerOrders", emptyList())
        }

    val adminOrders: StateFlow<List<Order>> =
        when {
            repository == null -> _localOrders
            isAdmin -> repository.observeAllOrdersForAdmin().safeState("adminOrders", emptyList())
            else -> flowOf(emptyList<Order>()).safeState("adminOrdersEmpty", emptyList())
        }

    val adminUsers: StateFlow<List<UserProfile>> =
        when {
            repository == null -> _localUserProfile
                .map { listOf(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), listOf(_localUserProfile.value))
            isAdmin -> repository.observeAllUsersForAdmin().safeState("adminUsers", emptyList())
            else -> flowOf(emptyList<UserProfile>()).safeState("adminUsersEmpty", emptyList())
        }

    val checkoutSummary: StateFlow<CheckoutSummary> =
        combine(cartItems, appliedCoupon, settings) { items, coupon, cfg ->
            val subtotal = items.sumOf { it.unitPrice * it.quantity }
            val allFree = items.isNotEmpty() && items.all { it.freeShipping }
            val shippingFee = when {
                items.isEmpty() -> 0.0
                allFree || subtotal >= cfg.freeShippingThreshold -> 0.0
                else -> cfg.standardShippingFee
            }
            val discount = if (coupon != null && coupon.active && subtotal >= coupon.minOrderAmount) {
                ((subtotal * coupon.discountPercent) / 100.0).coerceAtMost(coupon.maxDiscountAmount)
            } else {
                0.0
            }
            val total = (subtotal + shippingFee - discount).coerceAtLeast(0.0)
            val remaining = (cfg.freeShippingThreshold - subtotal).coerceAtLeast(0.0)
            CheckoutSummary(
                subtotal = subtotal,
                shippingFee = shippingFee,
                discountAmount = discount,
                appliedCouponCode = if (discount > 0.0 && coupon != null) coupon.code else "",
                total = total,
                freeShippingRemaining = if (allFree) 0.0 else remaining
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CheckoutSummary())

    val myStore: StateFlow<Store?> = stores
        .map { list -> list.firstOrNull { it.ownerId == currentUserId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    init {
        if (repository != null) {
            viewModelScope.launch {
                repository.ensureUserProfileAndSeedIfAdmin()
                    .onFailure { err ->
                        Log.w(TAG, "Profile init warning: ${err.message}")
                    }
            }
        }
    }

    fun observeReviewsForProduct(productId: String): Flow<List<Review>> =
        if (repository == null) {
            _localReviewsByProduct.map { it[productId].orEmpty() }
        } else {
            repository.observeReviews(productId).catch { emit(emptyList()) }
        }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    private fun showSuccess(msg: String) {
        _feedback.value = FeedbackBanner(msg, isError = false)
    }

    private fun showError(msg: String) {
        _feedback.value = FeedbackBanner(msg, isError = true)
    }

    private fun pushLocalNotification(title: String, message: String, type: String = "SYSTEM") {
        val notif = AppNotification(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            title = title,
            message = message,
            type = type,
            read = false,
            createdAt = Timestamp.now()
        )
        _localNotifications.update { list -> listOf(notif) + list }
    }

    // --- Buyer Actions ---

    fun addToCart(product: Product, quantity: Long = 1L) {
        val repo = repository
        if (repo == null) {
            val safeQty = quantity.coerceAtLeast(1L)
            _localCartItems.update { current ->
                val existing = current.firstOrNull { it.productId == product.id }
                if (existing != null) {
                    current.map { item ->
                        if (item.productId == product.id) {
                            item.copy(quantity = (item.quantity + safeQty).coerceAtMost(product.stock.coerceAtLeast(1L)))
                        } else item
                    }
                } else {
                    current + CartItem(
                        id = product.id,
                        productId = product.id,
                        title = product.title,
                        sellerId = product.sellerId,
                        storeName = product.storeName,
                        unitPrice = product.price,
                        oldPrice = product.oldPrice,
                        quantity = safeQty.coerceAtMost(product.stock.coerceAtLeast(1L)),
                        imageKey = product.imageKey,
                        imageUrl = product.imageUrl,
                        freeShipping = product.freeShipping,
                        createdAt = Timestamp.now(),
                        updatedAt = Timestamp.now()
                    )
                }
            }
            showSuccess("${product.title.take(28)} sepete eklendi")
            return
        }
        viewModelScope.launch {
            repo.addToCart(product, quantity)
                .onSuccess { showSuccess("${product.title.take(28)} sepete eklendi") }
                .onFailure { showError(it.localizedMessage ?: "Sepete eklenemedi") }
        }
    }

    fun updateCartQuantity(productId: String, qty: Long) {
        val repo = repository
        if (repo == null) {
            if (qty <= 0L) {
                _localCartItems.update { list -> list.filterNot { it.productId == productId } }
            } else {
                _localCartItems.update { list ->
                    list.map { item ->
                        if (item.productId == productId) item.copy(quantity = qty.coerceAtMost(99L))
                        else item
                    }
                }
            }
            return
        }
        viewModelScope.launch {
            repo.updateCartQuantity(productId, qty)
                .onFailure { showError(it.localizedMessage ?: "Sepet güncellenemedi") }
        }
    }

    fun removeFromCart(productId: String) {
        val repo = repository
        if (repo == null) {
            _localCartItems.update { list -> list.filterNot { it.productId == productId } }
            showSuccess("Ürün sepetten çıkarıldı")
            return
        }
        viewModelScope.launch {
            repo.removeFromCart(productId)
                .onSuccess { showSuccess("Ürün sepetten çıkarıldı") }
                .onFailure { showError(it.localizedMessage ?: "Ürün silinemedi") }
        }
    }

    fun toggleFavorite(product: Product) {
        val isFav = favoriteProductIds.value.contains(product.id)
        val repo = repository
        if (repo == null) {
            if (isFav) {
                _localFavorites.update { list -> list.filterNot { it.productId == product.id } }
                showSuccess("Favorilerden çıkarıldı")
            } else {
                val fav = FavoriteItem(
                    id = product.id,
                    productId = product.id,
                    title = product.title,
                    price = product.price,
                    oldPrice = product.oldPrice,
                    imageKey = product.imageKey,
                    storeName = product.storeName,
                    createdAt = Timestamp.now()
                )
                _localFavorites.update { list -> listOf(fav) + list.filterNot { it.productId == product.id } }
                showSuccess("Favorilere eklendi")
            }
            return
        }
        viewModelScope.launch {
            repo.toggleFavorite(product, isFav)
                .onSuccess { added ->
                    showSuccess(if (added) "Favorilere eklendi" else "Favorilerden çıkarıldı")
                }
                .onFailure { showError(it.localizedMessage ?: "Favori güncellenemedi") }
        }
    }

    fun recordViewed(productId: String) {
        _activeReviewsProductId.value = productId
        val repo = repository
        if (repo == null) {
            val item = RecentlyViewed(id = productId, productId = productId, viewedAt = Timestamp.now())
            _localRecentlyViewed.update { list ->
                (listOf(item) + list.filterNot { it.productId == productId }).take(15)
            }
            return
        }
        viewModelScope.launch {
            repo.recordRecentlyViewed(productId)
        }
    }

    fun applyCoupon(codeInput: String) {
        val clean = codeInput.trim().uppercase()
        if (clean.isEmpty()) {
            _appliedCoupon.value = null
            return
        }
        val match = coupons.value.firstOrNull { it.code.equals(clean, ignoreCase = true) && it.active }
        if (match == null) {
            showError("Geçersiz veya süresi dolmuş kupon kodu.")
            return
        }
        val subtotal = cartItems.value.sumOf { it.unitPrice * it.quantity }
        if (subtotal < match.minOrderAmount) {
            showError("Bu kupon için minimum sepet tutarı ${match.minOrderAmount.toInt()} TL olmalıdır.")
            return
        }
        _appliedCoupon.value = match
        showSuccess("${match.code} kuponu uygulandı (%${match.discountPercent} indirim)")
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun submitReview(productId: String, rating: Int, comment: String) {
        val trimmed = comment.trim()
        if (trimmed.isEmpty()) {
            showError("Lütfen yorum metnini girin.")
            return
        }
        val repo = repository
        if (repo == null) {
            val clampedRating = rating.coerceIn(1, 5).toLong()
            val review = Review(
                id = "rev_${UUID.randomUUID().toString().take(8)}",
                productId = productId,
                userId = currentUserId,
                userName = _localUserProfile.value.displayName.ifBlank { "EzyYo Kullanıcısı" },
                rating = clampedRating,
                comment = trimmed,
                createdAt = Timestamp.now()
            )
            _localReviewsByProduct.update { map ->
                val updated = listOf(review) + map[productId].orEmpty()
                map + (productId to updated)
            }
            _localProducts.update { list ->
                list.map { p ->
                    if (p.id == productId) {
                        val newCount = p.reviewCount + 1L
                        val newAvg = ((p.rating * p.reviewCount) + clampedRating) / newCount.toDouble()
                        p.copy(rating = ((newAvg * 10.0).roundToLong() / 10.0), reviewCount = newCount)
                    } else p
                }
            }
            showSuccess("Değerlendirmeniz paylaşıldı, teşekkürler!")
            return
        }
        viewModelScope.launch {
            repo.addReview(productId, rating, comment)
                .onSuccess { showSuccess("Değerlendirmeniz paylaşıldı, teşekkürler!") }
                .onFailure { showError(it.localizedMessage ?: "Değerlendirme gönderilemedi") }
        }
    }

    fun saveAddress(
        existingId: String? = null,
        title: String,
        fullName: String,
        phone: String,
        city: String,
        district: String,
        addressLine: String,
        defaultAddress: Boolean,
        onDone: () -> Unit = {}
    ) {
        val repo = repository
        if (repo == null) {
            val id = existingId ?: "addr_${UUID.randomUUID().toString().take(8)}"
            val addr = Address(
                id = id,
                title = title.trim(),
                fullName = fullName.trim(),
                phone = phone.trim(),
                city = city.trim(),
                district = district.trim(),
                addressLine = addressLine.trim(),
                defaultAddress = defaultAddress,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            _localAddresses.update { list ->
                val normalized = if (defaultAddress) list.map { it.copy(defaultAddress = false) } else list
                if (existingId != null && normalized.any { it.id == existingId }) {
                    normalized.map { if (it.id == existingId) addr else it }
                } else {
                    listOf(addr) + normalized
                }
            }
            showSuccess("Adres kaydedildi")
            onDone()
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repo.saveAddress(existingId, title, fullName, phone, city, district, addressLine, defaultAddress)
                .onSuccess {
                    showSuccess("Adres kaydedildi")
                    onDone()
                }
                .onFailure { showError(it.localizedMessage ?: "Adres kaydedilemedi") }
            _isBusy.value = false
        }
    }

    fun deleteAddress(addressId: String) {
        val repo = repository
        if (repo == null) {
            _localAddresses.update { list -> list.filterNot { it.id == addressId } }
            showSuccess("Adres silindi")
            return
        }
        viewModelScope.launch {
            repo.deleteAddress(addressId)
                .onSuccess { showSuccess("Adres silindi") }
                .onFailure { showError(it.localizedMessage ?: "Adres silinemedi") }
        }
    }

    fun updateProfile(displayName: String, phone: String) {
        val repo = repository
        if (repo == null) {
            _localUserProfile.update { current ->
                current.copy(
                    displayName = displayName.trim(),
                    phone = phone.trim(),
                    updatedAt = Timestamp.now()
                )
            }
            showSuccess("Profil bilgileriniz güncellendi")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repo.updateProfile(displayName, phone)
                .onSuccess { showSuccess("Profil bilgileriniz güncellendi") }
                .onFailure { showError(it.localizedMessage ?: "Profil güncellenemedi") }
            _isBusy.value = false
        }
    }

    fun markNotificationRead(id: String) {
        val repo = repository
        if (repo == null) {
            _localNotifications.update { list ->
                list.map { if (it.id == id) it.copy(read = true) else it }
            }
            return
        }
        viewModelScope.launch {
            repo.markNotificationRead(id)
        }
    }

    fun placeOrder(
        address: Address,
        paymentMethod: PaymentMethod,
        cardHolder: String,
        cardDigits: String,
        onOrderCreated: (String) -> Unit
    ) {
        val items = cartItems.value
        val summary = checkoutSummary.value
        if (items.isEmpty()) {
            showError("Sepetiniz boş.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val provider = PaymentGatewayRegistry.providerFor(paymentMethod)
            val paymentResult = provider.authorize(summary.total, cardHolder, cardDigits)
            if (!paymentResult.success) {
                _isBusy.value = false
                showError(paymentResult.errorMessage ?: "Ödeme doğrulanamadı.")
                return@launch
            }
            val addressText = "${address.title}: ${address.fullName}, ${address.addressLine}, ${address.district}/${address.city} (${address.phone})"
            val customerName = userProfile.value?.displayName?.ifBlank { address.fullName } ?: address.fullName
            val repo = repository
            if (repo == null) {
                val orderId = "ord_${UUID.randomUUID().toString().take(8)}"
                val trackingCode = "EZY-${(100000..999999).random()}"
                val order = Order(
                    id = orderId,
                    userId = currentUserId,
                    customerName = customerName,
                    sellerIds = items.map { it.sellerId }.filter { it.isNotBlank() }.distinct(),
                    items = items.map {
                        OrderItem(
                            productId = it.productId,
                            title = it.title,
                            sellerId = it.sellerId,
                            storeName = it.storeName,
                            quantity = it.quantity,
                            unitPrice = it.unitPrice,
                            imageKey = it.imageKey
                        )
                    },
                    subtotal = summary.subtotal,
                    shippingFee = summary.shippingFee,
                    discountAmount = summary.discountAmount,
                    couponCode = summary.appliedCouponCode,
                    totalAmount = summary.total,
                    paymentMethod = paymentMethod.name,
                    paymentRef = paymentResult.paymentRef,
                    cardLast4 = paymentResult.cardLast4,
                    shippingAddressText = addressText,
                    status = OrderStatus.PENDING.name,
                    trackingCode = trackingCode,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
                val qtyByProduct = items.associate { it.productId to it.quantity }
                _localProducts.update { list ->
                    list.map { p ->
                        val ordered = qtyByProduct[p.id] ?: 0L
                        if (ordered > 0L) p.copy(stock = (p.stock - ordered).coerceAtLeast(0L)) else p
                    }
                }
                _localOrders.update { list -> listOf(order) + list }
                _localCartItems.value = emptyList()
                _appliedCoupon.value = null
                pushLocalNotification(
                    title = "Siparişiniz Alındı ($trackingCode)",
                    message = "${items.size} ürünlük siparişiniz hazırlanmaya alınıyor.",
                    type = "ORDER"
                )
                showSuccess("Siparişiniz başarıyla oluşturuldu!")
                _isBusy.value = false
                onOrderCreated(orderId)
                return@launch
            }
            repo.placeOrder(
                customerName = customerName,
                cartItems = items,
                subtotal = summary.subtotal,
                shippingFee = summary.shippingFee,
                discountAmount = summary.discountAmount,
                couponCode = summary.appliedCouponCode,
                totalAmount = summary.total,
                paymentMethod = paymentMethod.name,
                paymentRef = paymentResult.paymentRef,
                cardLast4 = paymentResult.cardLast4,
                shippingAddressText = addressText
            ).onSuccess { orderId ->
                _appliedCoupon.value = null
                showSuccess("Siparişiniz başarıyla oluşturuldu!")
                onOrderCreated(orderId)
            }.onFailure { err ->
                showError(err.localizedMessage ?: "Sipariş oluşturulamadı.")
            }
            _isBusy.value = false
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String, trackingCode: String? = null) {
        val repo = repository
        if (repo == null) {
            var updatedCode = ""
            _localOrders.update { list ->
                list.map { order ->
                    if (order.id == orderId) {
                        val code = trackingCode?.takeIf { it.isNotBlank() } ?: order.trackingCode
                        updatedCode = code
                        order.copy(status = newStatus, trackingCode = code, updatedAt = Timestamp.now())
                    } else order
                }
            }
            val label = OrderStatus.entries.firstOrNull { it.name == newStatus }?.labelTr ?: newStatus
            pushLocalNotification(
                title = "Sipariş Durumu Güncellendi",
                message = "${updatedCode.ifBlank { orderId }} siparişi: $label",
                type = "ORDER"
            )
            showSuccess("Sipariş durumu güncellendi")
            return
        }
        viewModelScope.launch {
            repo.updateOrderStatus(orderId, newStatus, trackingCode)
                .onSuccess { showSuccess("Sipariş durumu güncellendi") }
                .onFailure { showError(it.localizedMessage ?: "Durum güncellenemedi") }
        }
    }

    // --- Seller Actions ---

    fun applyAsSeller(
        storeName: String,
        description: String,
        category: String,
        city: String,
        taxNumber: String
    ) {
        val repo = repository
        if (repo == null) {
            val newStore = Store(
                id = "store_${UUID.randomUUID().toString().take(8)}",
                ownerId = currentUserId,
                name = storeName.trim(),
                description = description.trim(),
                category = category.trim(),
                city = city.trim(),
                taxNumber = taxNumber.trim(),
                rating = 5.0,
                followerCount = 1L,
                commissionRate = _localSettings.value.defaultCommissionRate,
                status = StoreStatus.PENDING.name,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            _localStores.update { list ->
                listOf(newStore) + list.filterNot { it.ownerId == currentUserId }
            }
            _localUserProfile.update { it.copy(sellerStatus = StoreStatus.PENDING.name, updatedAt = Timestamp.now()) }
            pushLocalNotification(
                title = "Satıcı Başvurunuz Alındı",
                message = "${newStore.name} mağazanızı Yönetici Panelinden onaylayarak hemen ürün ekleyebilirsiniz.",
                type = "SYSTEM"
            )
            showSuccess("Satıcı başvurunuz alındı, yönetici onayı bekleniyor.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repo.submitSellerApplication(storeName, description, category, city, taxNumber)
                .onSuccess { showSuccess("Satıcı başvurunuz alındı, yönetici onayı bekleniyor.") }
                .onFailure { showError(it.localizedMessage ?: "Başvuru gönderilemedi") }
            _isBusy.value = false
        }
    }

    fun saveSellerProduct(
        existingId: String? = null,
        title: String,
        description: String,
        category: Category,
        price: Double,
        oldPrice: Double,
        stock: Long,
        imageKey: String,
        freeShipping: Boolean,
        onDone: () -> Unit = {}
    ) {
        val store = myStore.value ?: run {
            showError("Ürün eklemek için onaylı bir mağazanız olmalıdır.")
            return
        }
        val repo = repository
        if (repo == null) {
            val id = existingId ?: "prod_${UUID.randomUUID().toString().take(8)}"
            val prod = Product(
                id = id,
                sellerId = currentUserId,
                storeId = store.id,
                storeName = store.name,
                title = title.trim(),
                description = description.trim(),
                categoryId = category.id,
                categoryName = category.name,
                price = price,
                oldPrice = oldPrice,
                stock = stock.coerceAtLeast(0L),
                rating = 5.0,
                reviewCount = 0L,
                imageKey = imageKey,
                shippingInfo = if (freeShipping) "Bugün Kargoda · Ücretsiz" else "Standart Kargo",
                freeShipping = freeShipping,
                newArrival = existingId == null,
                status = "ACTIVE",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            _localProducts.update { list ->
                if (existingId != null && list.any { it.id == existingId }) {
                    list.map { if (it.id == existingId) prod.copy(rating = it.rating, reviewCount = it.reviewCount) else it }
                } else {
                    listOf(prod) + list
                }
            }
            showSuccess(if (existingId == null) "Ürün mağazanıza eklendi" else "Ürün güncellendi")
            onDone()
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repo.saveSellerProduct(
                existingId = existingId,
                store = store,
                title = title,
                description = description,
                categoryId = category.id,
                categoryName = category.name,
                price = price,
                oldPrice = oldPrice,
                stock = stock,
                imageKey = imageKey,
                shippingInfo = if (freeShipping) "Bugün Kargoda · Ücretsiz" else "Standart Kargo",
                freeShipping = freeShipping
            ).onSuccess {
                showSuccess(if (existingId == null) "Ürün mağazanıza eklendi" else "Ürün güncellendi")
                onDone()
            }.onFailure {
                showError(it.localizedMessage ?: "Ürün kaydedilemedi")
            }
            _isBusy.value = false
        }
    }

    fun deleteProduct(productId: String) {
        val repo = repository
        if (repo == null) {
            _localProducts.update { list -> list.filterNot { it.id == productId } }
            _localCartItems.update { list -> list.filterNot { it.productId == productId } }
            _localFavorites.update { list -> list.filterNot { it.productId == productId } }
            showSuccess("Ürün silindi")
            return
        }
        viewModelScope.launch {
            repo.deleteProduct(productId)
                .onSuccess { showSuccess("Ürün silindi") }
                .onFailure { showError(it.localizedMessage ?: "Ürün silinemedi") }
        }
    }

    // --- Admin Actions ---

    fun seedCatalogNow() {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            _localCategories.value = DefaultCatalog.categories.map { it.second }
            _localBanners.value = DefaultCatalog.banners.map { it.second }
            _localStores.value = DefaultCatalog.stores.map { it.second }
            _localProducts.value = DefaultCatalog.products.map { it.second }
            _localCoupons.value = DefaultCatalog.coupons.map { it.second }
            _localSettings.value = DefaultCatalog.defaultSettings
            showSuccess("Başlangıç kataloğu yenilendi")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repo.seedInitialCatalogIfEmpty()
                .onSuccess { showSuccess("Başlangıç kataloğu hazır") }
                .onFailure { showError(it.localizedMessage ?: "Katalog yüklenemedi") }
            _isBusy.value = false
        }
    }

    fun adminUpdateStoreStatus(store: Store, newStatus: String, commissionRate: Double = store.commissionRate) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            _localStores.update { list ->
                list.map {
                    if (it.id == store.id) it.copy(status = newStatus, commissionRate = commissionRate, updatedAt = Timestamp.now())
                    else it
                }
            }
            if (store.ownerId == currentUserId) {
                _localUserProfile.update {
                    it.copy(
                        sellerStatus = newStatus,
                        roleLabel = if (newStatus == StoreStatus.APPROVED.name) "SELLER" else it.roleLabel,
                        updatedAt = Timestamp.now()
                    )
                }
            }
            showSuccess("${store.name} durumu $newStatus olarak güncellendi")
            return
        }
        viewModelScope.launch {
            repo.updateStoreStatusAndCommission(store, newStatus, commissionRate)
                .onSuccess { showSuccess("${store.name} durumu $newStatus olarak güncellendi") }
                .onFailure { showError(it.localizedMessage ?: "Mağaza güncellenemedi") }
        }
    }

    fun adminSaveCategory(existingId: String? = null, name: String, iconKey: String, sortOrder: Long) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            val id = existingId ?: name.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "cat_${UUID.randomUUID().toString().take(6)}" }
            val cat = Category(id = id, name = name.trim(), iconKey = iconKey, sortOrder = sortOrder, active = true)
            _localCategories.update { list ->
                val updated = if (existingId != null && list.any { it.id == existingId }) {
                    list.map { if (it.id == existingId) cat else it }
                } else {
                    list + cat
                }
                updated.sortedBy { it.sortOrder }
            }
            showSuccess("Kategori kaydedildi")
            return
        }
        viewModelScope.launch {
            repo.saveCategory(existingId, name, iconKey, sortOrder)
                .onSuccess { showSuccess("Kategori kaydedildi") }
                .onFailure { showError(it.localizedMessage ?: "Kategori kaydedilemedi") }
        }
    }

    fun adminDeleteCategory(categoryId: String) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            _localCategories.update { list -> list.filterNot { it.id == categoryId } }
            showSuccess("Kategori silindi")
            return
        }
        viewModelScope.launch {
            repo.deleteCategory(categoryId)
                .onSuccess { showSuccess("Kategori silindi") }
                .onFailure { showError(it.localizedMessage ?: "Kategori silinemedi") }
        }
    }

    fun adminSaveCoupon(
        code: String,
        discountPercent: Long,
        minOrderAmount: Double,
        maxDiscountAmount: Double,
        expiresLabel: String
    ) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            val cleanCode = code.trim().uppercase()
            val coupon = Coupon(
                id = cleanCode,
                code = cleanCode,
                discountPercent = discountPercent.coerceIn(1L, 90L),
                minOrderAmount = minOrderAmount.coerceAtLeast(0.0),
                maxDiscountAmount = maxDiscountAmount.coerceAtLeast(0.0),
                expiresLabel = expiresLabel.trim(),
                active = true,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            _localCoupons.update { list ->
                listOf(coupon) + list.filterNot { it.code.equals(cleanCode, ignoreCase = true) }
            }
            showSuccess("Kupon oluşturuldu")
            return
        }
        viewModelScope.launch {
            repo.saveCoupon(code, discountPercent, minOrderAmount, maxDiscountAmount, expiresLabel)
                .onSuccess { showSuccess("Kupon oluşturuldu") }
                .onFailure { showError(it.localizedMessage ?: "Kupon oluşturulamadı") }
        }
    }

    fun adminToggleCoupon(coupon: Coupon) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            _localCoupons.update { list ->
                list.map { if (it.id == coupon.id) it.copy(active = !it.active) else it }
            }
            return
        }
        viewModelScope.launch {
            repo.toggleCouponActive(coupon)
                .onFailure { showError(it.localizedMessage ?: "Kupon güncellenemedi") }
        }
    }

    fun adminDeleteCoupon(couponId: String) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            _localCoupons.update { list -> list.filterNot { it.id == couponId } }
            showSuccess("Kupon silindi")
            return
        }
        viewModelScope.launch {
            repo.deleteCoupon(couponId)
                .onSuccess { showSuccess("Kupon silindi") }
                .onFailure { showError(it.localizedMessage ?: "Kupon silinemedi") }
        }
    }

    fun adminSaveBanner(title: String, subtitle: String, badge: String, imageKey: String, categoryId: String) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            val banner = Banner(
                id = "banner_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                subtitle = subtitle.trim(),
                badge = badge.trim(),
                imageKey = imageKey,
                categoryId = categoryId,
                sortOrder = _localBanners.value.size.toLong() + 1L,
                active = true
            )
            _localBanners.update { it + banner }
            showSuccess("Banner eklendi")
            return
        }
        viewModelScope.launch {
            repo.saveBanner(title, subtitle, badge, imageKey, categoryId, banners.value.size.toLong() + 1L)
                .onSuccess { showSuccess("Banner eklendi") }
                .onFailure { showError(it.localizedMessage ?: "Banner eklenemedi") }
        }
    }

    fun adminDeleteBanner(bannerId: String) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            _localBanners.update { list -> list.filterNot { it.id == bannerId } }
            showSuccess("Banner silindi")
            return
        }
        viewModelScope.launch {
            repo.deleteBanner(bannerId)
                .onSuccess { showSuccess("Banner silindi") }
                .onFailure { showError(it.localizedMessage ?: "Banner silinemedi") }
        }
    }

    fun adminSaveSettings(
        commissionRate: Double,
        freeShippingThreshold: Double,
        standardShippingFee: Double,
        announcementText: String,
        maintenanceMode: Boolean
    ) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            _localSettings.value = GlobalSettings(
                id = "global",
                defaultCommissionRate = commissionRate,
                freeShippingThreshold = freeShippingThreshold,
                standardShippingFee = standardShippingFee,
                announcementText = announcementText.trim(),
                maintenanceMode = maintenanceMode,
                updatedAt = Timestamp.now()
            )
            showSuccess("Sistem ayarları güncellendi")
            return
        }
        viewModelScope.launch {
            repo.updateGlobalSettings(
                commissionRate,
                freeShippingThreshold,
                standardShippingFee,
                announcementText,
                maintenanceMode
            ).onSuccess { showSuccess("Sistem ayarları güncellendi") }
                .onFailure { showError(it.localizedMessage ?: "Ayarlar kaydedilemedi") }
        }
    }

    fun adminBroadcastNotification(title: String, message: String) {
        if (!isAdmin) return
        val repo = repository
        if (repo == null) {
            pushLocalNotification(title.trim(), message.trim(), type = "CAMPAIGN")
            showSuccess("Bildirim yerel oturuma gönderildi")
            return
        }
        viewModelScope.launch {
            val uids = adminUsers.value.map { it.userId }.filter { it.isNotBlank() }
            repo.broadcastNotification(uids, title, message)
                .onSuccess { showSuccess("Bildirim ${uids.size.coerceAtLeast(1)} kullanıcıya gönderildi") }
                .onFailure { showError(it.localizedMessage ?: "Bildirim gönderilemedi") }
        }
    }

    private companion object {
        const val TAG = "MarketplaceVM"
    }
}
