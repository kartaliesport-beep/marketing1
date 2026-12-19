package com.example.data.repository

import android.content.Context
import com.example.R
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
import com.example.data.model.Product
import com.example.data.model.RecentlyViewed
import com.example.data.model.Review
import com.example.data.model.Store
import com.example.data.model.UserProfile
import com.example.data.remote.DefaultCatalog
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Devam etmek için Google ile giriş yapmalısınız.")

    private fun isVerifiedAdminEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(DefaultCatalog.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String? = null): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: (error as? Exception)
            if (root != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(root, op, path)
            }
            throw error
        }

    // --- Real-time Streams ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.GET, "users/$userId", userId)

    fun observeCategories(): Flow<List<Category>> =
        db.collection("categories")
            .snapshots()
            .map { snap ->
                snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "categories")

    fun observeBanners(): Flow<List<Banner>> =
        db.collection("banners")
            .snapshots()
            .map { snap ->
                snap.toObjects(Banner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "banners")

    fun observeStores(): Flow<List<Store>> =
        db.collection("stores")
            .snapshots()
            .map { snap ->
                snap.toObjects(Store::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "stores")

    fun observeProducts(): Flow<List<Product>> =
        db.collection("products")
            .snapshots()
            .map { snap ->
                snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "products")

    fun observeReviews(productId: String): Flow<List<Review>> =
        db.collection("reviews")
            .whereEqualTo("productId", productId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "reviews")

    fun observeAllUserReviews(userId: String): Flow<List<Review>> =
        db.collection("reviews")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "reviews", userId)

    fun observeCart(userId: String): Flow<List<CartItem>> =
        db.collection("users").document(userId).collection("cart")
            .snapshots()
            .map { snap ->
                snap.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/cart", userId)

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> =
        db.collection("users").document(userId).collection("favorites")
            .snapshots()
            .map { snap ->
                snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/favorites", userId)

    fun observeRecentlyViewed(userId: String): Flow<List<RecentlyViewed>> =
        db.collection("users").document(userId).collection("recently_viewed")
            .snapshots()
            .map { snap ->
                snap.toObjects(RecentlyViewed::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.viewedAt?.seconds ?: 0L }
                    .take(10)
            }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/recently_viewed", userId)

    fun observeAddresses(userId: String): Flow<List<Address>> =
        db.collection("users").document(userId).collection("addresses")
            .snapshots()
            .map { snap ->
                snap.toObjects(Address::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/addresses", userId)

    fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        db.collection("users").document(userId).collection("notifications")
            .snapshots()
            .map { snap ->
                snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/notifications", userId)

    fun observeMyOrders(userId: String): Flow<List<Order>> =
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "orders", userId)

    fun observeSellerOrders(sellerId: String): Flow<List<Order>> =
        db.collection("orders")
            .whereArrayContains("sellerIds", sellerId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "orders", sellerId)

    fun observeAllOrdersForAdmin(): Flow<List<Order>> =
        db.collection("orders")
            .snapshots()
            .map { snap ->
                snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "orders")

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users")

    fun observeCoupons(): Flow<List<Coupon>> =
        db.collection("coupons")
            .snapshots()
            .map { snap ->
                snap.toObjects(Coupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "coupons")

    fun observeGlobalSettings(): Flow<GlobalSettings?> =
        db.collection("settings").document("global")
            .snapshots()
            .map { it.toObject(GlobalSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.GET, "settings/global")

    // --- Initialization & Seed ---

    suspend fun ensureUserProfileAndSeedIfAdmin(): Result<Boolean> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Oturum bulunamadı"))
        val uid = user.uid
        val admin = isVerifiedAdminEmail()
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val displayName = user.displayName?.takeIf { it.isNotBlank() }?.take(100)
                    ?: user.email?.substringBefore("@")?.take(100)
                    ?: "EzyYo Üyesi"
                val profileData = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to (user.email ?: "").take(160),
                    "phone" to (user.phoneNumber ?: "").take(30),
                    "photoUrl" to (user.photoUrl?.toString() ?: "").take(500),
                    "roleLabel" to if (admin) "ADMIN" else "USER",
                    "sellerStatus" to "NONE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(profileData).await()
                addNotification(
                    uid,
                    "EzyYo'ya Hoş Geldiniz!",
                    "İlk alışverişinizde %15 indirim için HOSGELDIN kuponunu sepette kullanabilirsiniz.",
                    "CAMPAIGN"
                )
            }

            if (admin) {
                seedInitialCatalogIfEmpty()
            }
            Result.success(admin)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun seedInitialCatalogIfEmpty(): Result<Unit> {
        return try {
            val existingCats = db.collection("categories").limit(1).get().await()
            if (!existingCats.isEmpty) return Result.success(Unit)

            val batch = db.batch()
            DefaultCatalog.categories.forEach { (id, cat) ->
                batch.set(
                    db.collection("categories").document(id),
                    mapOf(
                        "name" to cat.name,
                        "iconKey" to cat.iconKey,
                        "sortOrder" to cat.sortOrder,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DefaultCatalog.banners.forEach { (id, b) ->
                batch.set(
                    db.collection("banners").document(id),
                    mapOf(
                        "title" to b.title,
                        "subtitle" to b.subtitle,
                        "badge" to b.badge,
                        "imageKey" to b.imageKey,
                        "categoryId" to b.categoryId,
                        "sortOrder" to b.sortOrder,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DefaultCatalog.stores.forEach { (id, s) ->
                batch.set(
                    db.collection("stores").document(id),
                    mapOf(
                        "ownerId" to s.ownerId,
                        "name" to s.name,
                        "description" to s.description,
                        "category" to s.category,
                        "city" to s.city,
                        "rating" to s.rating,
                        "followerCount" to s.followerCount,
                        "commissionRate" to s.commissionRate,
                        "status" to s.status,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DefaultCatalog.products.forEach { (id, p) ->
                batch.set(
                    db.collection("products").document(id),
                    productToCreateMap(p)
                )
            }
            DefaultCatalog.coupons.forEach { (id, c) ->
                batch.set(
                    db.collection("coupons").document(id),
                    mapOf(
                        "code" to c.code,
                        "discountPercent" to c.discountPercent,
                        "minOrderAmount" to c.minOrderAmount,
                        "maxDiscountAmount" to c.maxDiscountAmount,
                        "expiresLabel" to c.expiresLabel,
                        "active" to c.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val gs = DefaultCatalog.defaultSettings
            batch.set(
                db.collection("settings").document("global"),
                mapOf(
                    "defaultCommissionRate" to gs.defaultCommissionRate,
                    "freeShippingThreshold" to gs.freeShippingThreshold,
                    "standardShippingFee" to gs.standardShippingFee,
                    "announcementText" to gs.announcementText,
                    "maintenanceMode" to gs.maintenanceMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_catalog")
            Result.failure(e)
        }
    }

    private fun productToCreateMap(p: Product): Map<String, Any> =
        mapOf(
            "sellerId" to p.sellerId,
            "storeId" to p.storeId,
            "storeName" to p.storeName,
            "title" to p.title.take(180),
            "description" to p.description.take(2000),
            "categoryId" to p.categoryId,
            "categoryName" to p.categoryName.take(80),
            "price" to p.price,
            "oldPrice" to p.oldPrice,
            "stock" to p.stock,
            "rating" to p.rating.coerceIn(0.0, 5.0),
            "reviewCount" to p.reviewCount.coerceAtLeast(0L),
            "imageKey" to p.imageKey.take(80),
            "imageUrl" to p.imageUrl.take(500),
            "shippingInfo" to p.shippingInfo.take(120),
            "freeShipping" to p.freeShipping,
            "bestSeller" to p.bestSeller,
            "newArrival" to p.newArrival,
            "flashDeal" to p.flashDeal,
            "status" to p.status,
            "tags" to p.tags.take(10),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    // --- Profile & Settings ---

    suspend fun updateProfile(displayName: String, phone: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        return try {
            val cleanName = displayName.trim().take(100)
            require(cleanName.isNotEmpty()) { "Ad soyad boş olamaz." }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "phone" to phone.trim().take(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- Cart Operations ---

    suspend fun addToCart(product: Product, qty: Long = 1L): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val safeProdId = sanitizeId(product.id)
        val path = "users/$uid/cart/$safeProdId"
        return try {
            val ref = db.collection("users").document(uid).collection("cart").document(safeProdId)
            val snap = ref.get().await()
            if (snap.exists()) {
                val currentQty = snap.getLong("quantity") ?: 1L
                val newQty = (currentQty + qty).coerceIn(1L, 99L)
                ref.update(
                    mapOf(
                        "quantity" to newQty,
                        "unitPrice" to product.price,
                        "oldPrice" to product.oldPrice,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "productId" to safeProdId,
                    "title" to product.title.take(180),
                    "sellerId" to product.sellerId.ifBlank { "seed_seller_tech" },
                    "storeName" to product.storeName.take(100),
                    "unitPrice" to product.price,
                    "oldPrice" to product.oldPrice,
                    "quantity" to qty.coerceIn(1L, 99L),
                    "imageKey" to product.imageKey.take(80),
                    "imageUrl" to product.imageUrl.take(500),
                    "freeShipping" to product.freeShipping,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(productId: String, newQuantity: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val safeId = sanitizeId(productId)
        val path = "users/$uid/cart/$safeId"
        return try {
            val ref = db.collection("users").document(uid).collection("cart").document(safeId)
            if (newQuantity <= 0L) {
                ref.delete().await()
            } else {
                ref.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1L, 99L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(productId: String): Result<Unit> = updateCartQuantity(productId, 0L)

    // --- Favorites & Recently Viewed ---

    suspend fun toggleFavorite(product: Product, currentlyFavorite: Boolean): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val safeId = sanitizeId(product.id)
        val path = "users/$uid/favorites/$safeId"
        return try {
            val ref = db.collection("users").document(uid).collection("favorites").document(safeId)
            if (currentlyFavorite) {
                ref.delete().await()
                Result.success(false)
            } else {
                ref.set(
                    mapOf(
                        "productId" to safeId,
                        "title" to product.title.take(180),
                        "price" to product.price,
                        "oldPrice" to product.oldPrice,
                        "imageKey" to product.imageKey.take(80),
                        "storeName" to product.storeName.take(100),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordRecentlyViewed(productId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val safeId = sanitizeId(productId)
        return try {
            db.collection("users").document(uid).collection("recently_viewed").document(safeId)
                .set(
                    mapOf(
                        "productId" to safeId,
                        "viewedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/recently_viewed/$safeId")
            Result.failure(e)
        }
    }

    // --- Addresses ---

    suspend fun saveAddress(
        existingId: String? = null,
        title: String,
        fullName: String,
        phone: String,
        city: String,
        district: String,
        addressLine: String,
        defaultAddress: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val docId = existingId?.takeIf { it.isNotBlank() }?.let { sanitizeId(it) } ?: "addr_${UUID.randomUUID().toString().take(8)}"
        val path = "users/$uid/addresses/$docId"
        return try {
            require(title.trim().length in 1..60) { "Adres başlığı geçersiz." }
            require(fullName.trim().length in 2..100) { "Ad soyad en az 2 karakter olmalıdır." }
            require(phone.trim().length in 7..30) { "Telefon numarası geçersiz." }
            require(city.trim().length in 2..60) { "İl bilgisi en az 2 karakter olmalıdır." }
            require(district.trim().length in 2..60) { "İlçe bilgisi en az 2 karakter olmalıdır." }
            require(addressLine.trim().length in 5..300) { "Açık adres en az 5 karakter olmalıdır." }

            val ref = db.collection("users").document(uid).collection("addresses").document(docId)
            if (existingId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "title" to title.trim(),
                        "fullName" to fullName.trim(),
                        "phone" to phone.trim(),
                        "city" to city.trim(),
                        "district" to district.trim(),
                        "addressLine" to addressLine.trim(),
                        "defaultAddress" to defaultAddress,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to title.trim(),
                        "fullName" to fullName.trim(),
                        "phone" to phone.trim(),
                        "city" to city.trim(),
                        "district" to district.trim(),
                        "addressLine" to addressLine.trim(),
                        "defaultAddress" to defaultAddress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val safeId = sanitizeId(addressId)
        return try {
            db.collection("users").document(uid).collection("addresses").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/addresses/$safeId")
            Result.failure(e)
        }
    }

    // --- Reviews ---

    suspend fun addReview(productId: String, rating: Int, comment: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val safeProdId = sanitizeId(productId)
        val reviewId = "rev_${UUID.randomUUID().toString().take(8)}"
        return try {
            val cleanComment = comment.trim()
            require(cleanComment.length in 3..800) { "Yorum en az 3 karakter olmalıdır." }
            val safeRating = rating.coerceIn(1, 5).toLong()
            db.collection("reviews").document(reviewId).set(
                mapOf(
                    "productId" to safeProdId,
                    "userId" to user.uid,
                    "userName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "EzyYo Üyesi").take(100),
                    "rating" to safeRating,
                    "comment" to cleanComment,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reviews/$reviewId")
            Result.failure(e)
        }
    }

    // --- Notifications ---

    suspend fun addNotification(targetUserId: String, title: String, message: String, type: String): Result<Unit> {
        val safeUid = sanitizeId(targetUserId)
        val notifId = "ntf_${UUID.randomUUID().toString().take(8)}"
        return try {
            db.collection("users").document(safeUid).collection("notifications").document(notifId)
                .set(
                    mapOf(
                        "title" to title.trim().take(120),
                        "message" to message.trim().take(400),
                        "type" to type.takeIf { it in listOf("ORDER", "CAMPAIGN", "SYSTEM") }.orEmpty().ifBlank { "SYSTEM" },
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$safeUid/notifications/$notifId")
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val safeId = sanitizeId(notificationId)
        return try {
            db.collection("users").document(uid).collection("notifications").document(safeId)
                .update("read", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications/$safeId")
            Result.failure(e)
        }
    }

    // --- Orders & Checkout ---

    suspend fun placeOrder(
        customerName: String,
        cartItems: List<CartItem>,
        subtotal: Double,
        shippingFee: Double,
        discountAmount: Double,
        couponCode: String,
        totalAmount: Double,
        paymentMethod: String,
        paymentRef: String,
        cardLast4: String,
        shippingAddressText: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val orderId = "ord_${UUID.randomUUID().toString().take(8)}"
        val tracking = "EZY${(100000..999999).random()}"
        return try {
            require(cartItems.isNotEmpty()) { "Sepetiniz boş." }
            require(shippingAddressText.trim().length >= 5) { "Lütfen geçerli bir teslimat adresi seçin." }
            val sellerIds = cartItems.map { it.sellerId.ifBlank { "seed_seller_tech" } }.distinct().take(20)
            val itemsPayload = cartItems.take(30).map { item ->
                mapOf(
                    "productId" to item.productId,
                    "title" to item.title.take(180),
                    "sellerId" to item.sellerId.ifBlank { "seed_seller_tech" },
                    "storeName" to item.storeName.take(100),
                    "quantity" to item.quantity,
                    "unitPrice" to item.unitPrice,
                    "imageKey" to item.imageKey.take(80)
                )
            }
            val payload = mapOf(
                "userId" to uid,
                "customerName" to customerName.ifBlank { "EzyYo Üyesi" }.take(120),
                "sellerIds" to sellerIds,
                "items" to itemsPayload,
                "subtotal" to subtotal.coerceAtLeast(0.0),
                "shippingFee" to shippingFee.coerceAtLeast(0.0),
                "discountAmount" to discountAmount.coerceAtLeast(0.0),
                "couponCode" to couponCode.take(40),
                "totalAmount" to totalAmount.coerceAtLeast(0.0),
                "paymentMethod" to paymentMethod,
                "paymentRef" to paymentRef.take(100),
                "cardLast4" to cardLast4.take(4),
                "shippingAddressText" to shippingAddressText.trim().take(400),
                "status" to "PENDING",
                "trackingCode" to tracking,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("orders").document(orderId).set(payload).await()

            // Clear user's cart after successful order creation
            val batch = db.batch()
            cartItems.forEach { item ->
                val ref = db.collection("users").document(uid).collection("cart").document(sanitizeId(item.productId))
                batch.delete(ref)
            }
            batch.commit().await()

            addNotification(
                uid,
                "Siparişiniz Alındı!",
                "Takip No: $tracking — Siparişiniz hazırlanmak üzere satıcıya iletildi.",
                "ORDER"
            )
            Result.success(orderId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "orders/$orderId")
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String, trackingCode: String? = null): Result<Unit> {
        val safeId = sanitizeId(orderId)
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (trackingCode != null) {
                updates["trackingCode"] = trackingCode.trim().take(60)
            }
            db.collection("orders").document(safeId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/$safeId")
            Result.failure(e)
        }
    }

    // --- Seller Panel ---

    suspend fun submitSellerApplication(
        storeName: String,
        description: String,
        category: String,
        city: String,
        taxNumber: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val storeId = "store_${uid.take(12)}_${UUID.randomUUID().toString().take(4)}"
        return try {
            require(storeName.trim().length in 2..100) { "Mağaza adı en az 2 karakter olmalıdır." }
            require(description.trim().length in 5..500) { "Mağaza açıklaması en az 5 karakter olmalıdır." }
            require(city.trim().length in 2..60) { "Şehir bilgisi geçersiz." }
            val safeStoreId = sanitizeId(storeId)
            db.collection("stores").document(safeStoreId).set(
                mapOf(
                    "ownerId" to uid,
                    "name" to storeName.trim(),
                    "description" to description.trim(),
                    "category" to category.trim().ifBlank { "Elektronik" }.take(60),
                    "city" to city.trim(),
                    "taxNumber" to taxNumber.trim().take(40),
                    "rating" to 5.0,
                    "followerCount" to 0L,
                    "commissionRate" to 12.0,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf(
                    "sellerStatus" to "PENDING",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "stores/$storeId")
            Result.failure(e)
        }
    }

    suspend fun saveSellerProduct(
        existingId: String? = null,
        store: Store,
        title: String,
        description: String,
        categoryId: String,
        categoryName: String,
        price: Double,
        oldPrice: Double,
        stock: Long,
        imageKey: String,
        shippingInfo: String,
        freeShipping: Boolean,
        status: String = "ACTIVE"
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Giriş gerekli"))
        val prodId = existingId?.takeIf { it.isNotBlank() }?.let { sanitizeId(it) }
            ?: "prod_${UUID.randomUUID().toString().take(8)}"
        return try {
            require(title.trim().length in 3..180) { "Ürün adı en az 3 karakter olmalıdır." }
            require(description.trim().length in 5..2000) { "Ürün açıklaması en az 5 karakter olmalıdır." }
            require(price > 0.0) { "Fiyat 0'dan büyük olmalıdır." }
            val safeOldPrice = if (oldPrice > price) oldPrice else price
            val ref = db.collection("products").document(prodId)
            if (existingId.isNullOrBlank()) {
                val product = Product(
                    id = prodId,
                    sellerId = uid,
                    storeId = store.id,
                    storeName = store.name,
                    title = title.trim(),
                    description = description.trim(),
                    categoryId = categoryId,
                    categoryName = categoryName,
                    price = price,
                    oldPrice = safeOldPrice,
                    stock = stock.coerceAtLeast(0L),
                    rating = 5.0,
                    reviewCount = 0L,
                    imageKey = imageKey.ifBlank { "img_banner_deals" },
                    shippingInfo = shippingInfo.ifBlank { if (freeShipping) "Ücretsiz Kargo" else "Standart Kargo" },
                    freeShipping = freeShipping,
                    newArrival = true,
                    status = status,
                    tags = title.lowercase().split(" ").filter { it.length > 2 }.take(5)
                )
                ref.set(productToCreateMap(product)).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to title.trim().take(180),
                        "description" to description.trim().take(2000),
                        "categoryId" to categoryId,
                        "categoryName" to categoryName.take(80),
                        "price" to price,
                        "oldPrice" to safeOldPrice,
                        "stock" to stock.coerceAtLeast(0L),
                        "imageKey" to imageKey.take(80),
                        "shippingInfo" to shippingInfo.take(120),
                        "freeShipping" to freeShipping,
                        "status" to status,
                        "tags" to title.lowercase().split(" ").filter { it.length > 2 }.take(5),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products/$prodId")
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val safeId = sanitizeId(productId)
        return try {
            db.collection("products").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "products/$safeId")
            Result.failure(e)
        }
    }

    // --- Admin Panel ---

    suspend fun updateStoreStatusAndCommission(
        store: Store,
        newStatus: String,
        commissionRate: Double = store.commissionRate
    ): Result<Unit> {
        val safeId = sanitizeId(store.id)
        return try {
            db.collection("stores").document(safeId).update(
                mapOf(
                    "status" to newStatus,
                    "commissionRate" to commissionRate.coerceIn(0.0, 50.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (store.ownerId.isNotBlank() && !store.ownerId.startsWith("seed_")) {
                val userRole = if (newStatus == "APPROVED") "SELLER" else "USER"
                val sellerStatus = when (newStatus) {
                    "APPROVED" -> "APPROVED"
                    "REJECTED" -> "REJECTED"
                    "PENDING" -> "PENDING"
                    else -> "NONE"
                }
                db.collection("users").document(sanitizeId(store.ownerId)).update(
                    mapOf(
                        "roleLabel" to userRole,
                        "sellerStatus" to sellerStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                addNotification(
                    store.ownerId,
                    "Mağaza Başvurusu Güncellendi",
                    "${store.name} mağazanızın yeni durumu: $newStatus",
                    "SYSTEM"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "stores/$safeId")
            Result.failure(e)
        }
    }

    suspend fun saveCategory(
        existingId: String? = null,
        name: String,
        iconKey: String,
        sortOrder: Long,
        active: Boolean = true
    ): Result<Unit> {
        val safeId = existingId?.takeIf { it.isNotBlank() }?.let { sanitizeId(it) }
            ?: "cat_${UUID.randomUUID().toString().take(8)}"
        return try {
            require(name.trim().length in 2..60) { "Kategori adı 2-60 karakter olmalıdır." }
            val ref = db.collection("categories").document(safeId)
            if (existingId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "name" to name.trim(),
                        "iconKey" to iconKey.ifBlank { "category" },
                        "sortOrder" to sortOrder,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to name.trim(),
                        "iconKey" to iconKey.ifBlank { "category" },
                        "sortOrder" to sortOrder,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "categories/$safeId")
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val safeId = sanitizeId(categoryId)
        return try {
            db.collection("categories").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "categories/$safeId")
            Result.failure(e)
        }
    }

    suspend fun saveCoupon(
        code: String,
        discountPercent: Long,
        minOrderAmount: Double,
        maxDiscountAmount: Double,
        expiresLabel: String,
        active: Boolean = true
    ): Result<Unit> {
        val cleanCode = code.trim().uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(30)
        return try {
            require(cleanCode.length >= 3) { "Kupon kodu en az 3 karakter olmalıdır." }
            db.collection("coupons").document(cleanCode).set(
                mapOf(
                    "code" to cleanCode,
                    "discountPercent" to discountPercent.coerceIn(1L, 90L),
                    "minOrderAmount" to minOrderAmount.coerceAtLeast(0.0),
                    "maxDiscountAmount" to maxDiscountAmount.coerceAtLeast(0.0),
                    "expiresLabel" to expiresLabel.trim().take(60),
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "coupons/$cleanCode")
            Result.failure(e)
        }
    }

    suspend fun toggleCouponActive(coupon: Coupon): Result<Unit> {
        val safeId = sanitizeId(coupon.id)
        return try {
            db.collection("coupons").document(safeId).update(
                mapOf(
                    "active" to !coupon.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "coupons/$safeId")
            Result.failure(e)
        }
    }

    suspend fun deleteCoupon(couponId: String): Result<Unit> {
        val safeId = sanitizeId(couponId)
        return try {
            db.collection("coupons").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "coupons/$safeId")
            Result.failure(e)
        }
    }

    suspend fun saveBanner(
        title: String,
        subtitle: String,
        badge: String,
        imageKey: String,
        categoryId: String,
        sortOrder: Long
    ): Result<Unit> {
        val id = "banner_${UUID.randomUUID().toString().take(8)}"
        return try {
            require(title.trim().length in 2..100) { "Banner başlığı geçersiz." }
            db.collection("banners").document(id).set(
                mapOf(
                    "title" to title.trim(),
                    "subtitle" to subtitle.trim().ifBlank { "Özel fırsatları keşfedin" }.take(180),
                    "badge" to badge.trim().take(40),
                    "imageKey" to imageKey.ifBlank { "img_banner_deals" },
                    "categoryId" to categoryId,
                    "sortOrder" to sortOrder.coerceIn(0L, 100L),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "banners/$id")
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val safeId = sanitizeId(bannerId)
        return try {
            db.collection("banners").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "banners/$safeId")
            Result.failure(e)
        }
    }

    suspend fun updateGlobalSettings(
        commissionRate: Double,
        freeShippingThreshold: Double,
        standardShippingFee: Double,
        announcementText: String,
        maintenanceMode: Boolean
    ): Result<Unit> {
        return try {
            db.collection("settings").document("global").set(
                mapOf(
                    "defaultCommissionRate" to commissionRate.coerceIn(0.0, 50.0),
                    "freeShippingThreshold" to freeShippingThreshold.coerceAtLeast(0.0),
                    "standardShippingFee" to standardShippingFee.coerceAtLeast(0.0),
                    "announcementText" to announcementText.trim().take(200),
                    "maintenanceMode" to maintenanceMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "settings/global")
            Result.failure(e)
        }
    }

    suspend fun broadcastNotification(userIds: List<String>, title: String, message: String): Result<Unit> {
        return try {
            val cleanTitle = title.trim().take(120)
            val cleanMsg = message.trim().take(400)
            require(cleanTitle.isNotEmpty() && cleanMsg.isNotEmpty()) { "Başlık ve mesaj zorunludur." }
            val targets = userIds.ifEmpty { listOfNotNull(auth.currentUser?.uid) }
            targets.take(50).forEach { targetUid ->
                addNotification(targetUid, cleanTitle, cleanMsg, "CAMPAIGN")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "broadcast_notification")
            Result.failure(e)
        }
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.ifBlank { "item_${UUID.randomUUID().toString().take(8)}" }.take(120)
    }
}
