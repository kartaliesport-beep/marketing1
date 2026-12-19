package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.OrderStatus
import com.example.ui.components.EzyYoMessageBanner
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AccountSettingsScreen
import com.example.ui.screens.AddressesScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyReviewsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SellerPanelScreen
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite
import com.example.ui.theme.EzyYoTheme
import com.example.ui.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.delay

object Routes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val EXPLORE = "explore"
    const val FAVORITES = "favorites"
    const val ACCOUNT = "account"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDERS = "orders"
    const val ADDRESSES = "addresses"
    const val NOTIFICATIONS = "notifications"
    const val REVIEWS = "reviews"
    const val SETTINGS = "settings"
    const val SELLER = "seller"
    const val ADMIN = "admin"

    fun productDetail(productId: String) = "product/$productId"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Ana Sayfa", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(Routes.CATEGORIES, "Kategoriler", Icons.Rounded.Category, Icons.Outlined.Category),
    BottomTab(Routes.EXPLORE, "Keşfet", Icons.Rounded.Explore, Icons.Outlined.Explore),
    BottomTab(Routes.FAVORITES, "Favoriler", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    BottomTab(Routes.ACCOUNT, "Hesabım", Icons.Rounded.Person, Icons.Outlined.PersonOutline)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EzyYoTheme {
                EzyYoRoot()
            }
        }
    }
}

@Composable
private fun EzyYoRoot() {
    EzyYoMarketplaceApp(
        currentUserId = "local_guest",
        currentUserEmail = "",
        isEmailVerified = false
    )
}

@Composable
private fun EzyYoMarketplaceApp(
    currentUserId: String,
    currentUserEmail: String,
    isEmailVerified: Boolean
) {
    val vm: MarketplaceViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                MarketplaceViewModel(
                    repository = null,
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    isEmailVerified = isEmailVerified
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val banners by vm.banners.collectAsStateWithLifecycle()
    val stores by vm.stores.collectAsStateWithLifecycle()
    val products by vm.products.collectAsStateWithLifecycle()
    val coupons by vm.coupons.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val cartItems by vm.cartItems.collectAsStateWithLifecycle()
    val cartCount by vm.cartItemCount.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteProductIds.collectAsStateWithLifecycle()
    val recentlyViewed by vm.recentlyViewedIds.collectAsStateWithLifecycle()
    val addresses by vm.addresses.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val unreadNotifs by vm.unreadNotificationCount.collectAsStateWithLifecycle()
    val myOrders by vm.myOrders.collectAsStateWithLifecycle()
    val myReviews by vm.myReviews.collectAsStateWithLifecycle()
    val sellerOrders by vm.sellerOrders.collectAsStateWithLifecycle()
    val adminOrders by vm.adminOrders.collectAsStateWithLifecycle()
    val adminUsers by vm.adminUsers.collectAsStateWithLifecycle()
    val checkoutSummary by vm.checkoutSummary.collectAsStateWithLifecycle()
    val myStore by vm.myStore.collectAsStateWithLifecycle()
    val feedback by vm.feedback.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryId by vm.selectedCategoryId.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(3200L)
            vm.clearFeedback()
        }
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = EzyWhite,
                    tonalElevation = 3.dp
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EzyOrange,
                                selectedTextColor = EzyOrange,
                                indicatorColor = EzyOrangeSoft,
                                unselectedIconColor = EzyTextSecondary,
                                unselectedTextColor = EzyTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(
                visible = feedback != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                feedback?.let { fb ->
                    EzyYoMessageBanner(
                        message = fb.message,
                        isError = fb.isError,
                        onDismiss = { vm.clearFeedback() }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            banners = banners,
                            categories = categories,
                            products = products,
                            stores = stores,
                            recentlyViewedIds = recentlyViewed.map { it.productId },
                            favoriteIds = favoriteIds,
                            settings = settings,
                            cartCount = cartCount,
                            unreadNotifications = unreadNotifs,
                            onSearchClick = { navigateTopTab(Routes.CATEGORIES) },
                            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                            onCartClick = { navController.navigate(Routes.CART) },
                            onCategoryClick = { catId ->
                                vm.selectCategory(catId)
                                navigateTopTab(Routes.CATEGORIES)
                            },
                            onProductClick = { prodId -> navController.navigate(Routes.productDetail(prodId)) },
                            onFavoriteToggle = { vm.toggleFavorite(it) },
                            onAddToCart = { vm.addToCart(it) },
                            onSeeAllCategories = {
                                vm.selectCategory(null)
                                navigateTopTab(Routes.CATEGORIES)
                            },
                            onSeeAllExplore = { navigateTopTab(Routes.EXPLORE) }
                        )
                    }

                    composable(Routes.CATEGORIES) {
                        CategoriesScreen(
                            categories = categories,
                            products = products,
                            selectedCategoryId = selectedCategoryId,
                            searchQuery = searchQuery,
                            favoriteIds = favoriteIds,
                            cartCount = cartCount,
                            unreadNotifications = unreadNotifs,
                            onSelectCategory = { vm.selectCategory(it) },
                            onSearchQueryChange = { vm.setSearchQuery(it) },
                            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                            onCartClick = { navController.navigate(Routes.CART) },
                            onProductClick = { navController.navigate(Routes.productDetail(it)) },
                            onFavoriteToggle = { vm.toggleFavorite(it) },
                            onAddToCart = { vm.addToCart(it) }
                        )
                    }

                    composable(Routes.EXPLORE) {
                        ExploreScreen(
                            products = products,
                            stores = stores,
                            coupons = coupons,
                            favoriteIds = favoriteIds,
                            cartCount = cartCount,
                            unreadNotifications = unreadNotifs,
                            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                            onCartClick = { navController.navigate(Routes.CART) },
                            onProductClick = { navController.navigate(Routes.productDetail(it)) },
                            onFavoriteToggle = { vm.toggleFavorite(it) },
                            onAddToCart = { vm.addToCart(it) },
                            onApplyCouponQuick = { code ->
                                vm.applyCoupon(code)
                                navController.navigate(Routes.CART)
                            }
                        )
                    }

                    composable(Routes.FAVORITES) {
                        FavoritesScreen(
                            favorites = favorites,
                            products = products,
                            cartCount = cartCount,
                            unreadNotifications = unreadNotifs,
                            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                            onCartClick = { navController.navigate(Routes.CART) },
                            onProductClick = { navController.navigate(Routes.productDetail(it)) },
                            onRemoveFavorite = { vm.toggleFavorite(it) },
                            onAddToCart = { vm.addToCart(it) },
                            onBrowseClick = { navigateTopTab(Routes.HOME) }
                        )
                    }

                    composable(Routes.ACCOUNT) {
                        AccountScreen(
                            userProfile = userProfile,
                            fallbackEmail = currentUserEmail,
                            isAdmin = vm.isAdmin,
                            orderCount = myOrders.size,
                            favoriteCount = favorites.size,
                            reviewCount = myReviews.size,
                            cartCount = cartCount,
                            unreadNotifications = unreadNotifs,
                            onCartClick = { navController.navigate(Routes.CART) },
                            onOrdersClick = { navController.navigate(Routes.ORDERS) },
                            onAddressesClick = { navController.navigate(Routes.ADDRESSES) },
                            onFavoritesClick = { navigateTopTab(Routes.FAVORITES) },
                            onReviewsClick = { navController.navigate(Routes.REVIEWS) },
                            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                            onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                            onSellerPanelClick = { navController.navigate(Routes.SELLER) },
                            onAdminPanelClick = { navController.navigate(Routes.ADMIN) },
                            showSignOut = false,
                            isLocalMode = vm.isLocalMode,
                            onSignOutClick = {}
                        )
                    }

                    composable(
                        route = Routes.PRODUCT_DETAIL,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val productId = entry.arguments?.getString("productId") ?: ""
                        val product = products.firstOrNull { it.id == productId }
                        if (product != null) {
                            val reviews by vm.observeReviewsForProduct(productId)
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            val similar = remember(products, product) {
                                products.filter { it.categoryId == product.categoryId && it.id != product.id }.take(6)
                            }
                            ProductDetailScreen(
                                product = product,
                                similarProducts = similar,
                                reviews = reviews,
                                isFavorite = favoriteIds.contains(product.id),
                                favoriteIds = favoriteIds,
                                cartCount = cartCount,
                                onBack = { navController.popBackStack() },
                                onCartClick = { navController.navigate(Routes.CART) },
                                onToggleFavorite = { vm.toggleFavorite(it) },
                                onAddToCart = { vm.addToCart(it) },
                                onBuyNow = {
                                    vm.addToCart(it)
                                    navController.navigate(Routes.CART)
                                },
                                onSubmitReview = { rating, comment -> vm.submitReview(product.id, rating, comment) },
                                onProductClick = { navController.navigate(Routes.productDetail(it)) },
                                onViewed = { vm.recordViewed(product.id) }
                            )
                        }
                    }

                    composable(Routes.CART) {
                        CartScreen(
                            cartItems = cartItems,
                            summary = checkoutSummary,
                            onBack = { navController.popBackStack() },
                            onUpdateQuantity = { id, qty -> vm.updateCartQuantity(id, qty) },
                            onRemoveItem = { vm.removeFromCart(it) },
                            onApplyCoupon = { vm.applyCoupon(it) },
                            onRemoveCoupon = { vm.removeCoupon() },
                            onProceedToCheckout = { navController.navigate(Routes.CHECKOUT) },
                            onBrowseClick = { navigateTopTab(Routes.HOME) }
                        )
                    }

                    composable(Routes.CHECKOUT) {
                        CheckoutScreen(
                            addresses = addresses,
                            summary = checkoutSummary,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onAddAddressClick = { navController.navigate(Routes.ADDRESSES) },
                            onConfirmOrder = { addr, method, holder, digits ->
                                vm.placeOrder(addr, method, holder, digits) {
                                    navController.navigate(Routes.ORDERS) {
                                        popUpTo(Routes.HOME)
                                    }
                                }
                            }
                        )
                    }

                    composable(Routes.ORDERS) {
                        OrdersScreen(
                            orders = myOrders,
                            onBack = { navController.popBackStack() },
                            onCancelOrder = { vm.updateOrderStatus(it, OrderStatus.CANCELLED.name) },
                            onRequestReturn = { vm.updateOrderStatus(it, OrderStatus.RETURN_REQUESTED.name) }
                        )
                    }

                    composable(Routes.ADDRESSES) {
                        AddressesScreen(
                            addresses = addresses,
                            onBack = { navController.popBackStack() },
                            onSaveAddress = { id, t, n, p, c, d, l, def ->
                                vm.saveAddress(id, t, n, p, c, d, l, def)
                            },
                            onDeleteAddress = { vm.deleteAddress(it) }
                        )
                    }

                    composable(Routes.NOTIFICATIONS) {
                        NotificationsScreen(
                            notifications = notifications,
                            onBack = { navController.popBackStack() },
                            onMarkRead = { vm.markNotificationRead(it) }
                        )
                    }

                    composable(Routes.REVIEWS) {
                        MyReviewsScreen(
                            reviews = myReviews,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.SETTINGS) {
                        AccountSettingsScreen(
                            userProfile = userProfile,
                            isLocalMode = vm.isLocalMode,
                            onBack = { navController.popBackStack() },
                            onSaveProfile = { name, phone -> vm.updateProfile(name, phone) }
                        )
                    }

                    composable(Routes.SELLER) {
                        SellerPanelScreen(
                            currentUserId = currentUserId,
                            myStore = myStore,
                            categories = categories,
                            allProducts = products,
                            sellerOrders = sellerOrders,
                            onBack = { navController.popBackStack() },
                            onApplySeller = { n, d, c, city, tax -> vm.applyAsSeller(n, d, c, city, tax) },
                            onSaveProduct = { id, t, d, cat, p, op, st, img, fs ->
                                vm.saveSellerProduct(id, t, d, cat, p, op, st, img, fs)
                            },
                            onDeleteProduct = { vm.deleteProduct(it) },
                            onUpdateOrderStatus = { id, st -> vm.updateOrderStatus(id, st) }
                        )
                    }

                    composable(Routes.ADMIN) {
                        AdminPanelScreen(
                            isAdmin = vm.isAdmin,
                            users = adminUsers,
                            stores = stores,
                            categories = categories,
                            products = products,
                            orders = adminOrders,
                            coupons = coupons,
                            banners = banners,
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onSeedCatalog = { vm.seedCatalogNow() },
                            onUpdateStoreStatus = { store, st, rate -> vm.adminUpdateStoreStatus(store, st, rate) },
                            onSaveCategory = { id, n, icon, order -> vm.adminSaveCategory(id, n, icon, order) },
                            onDeleteCategory = { vm.adminDeleteCategory(it) },
                            onDeleteProduct = { vm.deleteProduct(it) },
                            onUpdateOrderStatus = { id, st -> vm.updateOrderStatus(id, st) },
                            onSaveCoupon = { code, pct, min, max, exp -> vm.adminSaveCoupon(code, pct, min, max, exp) },
                            onToggleCoupon = { vm.adminToggleCoupon(it) },
                            onDeleteCoupon = { vm.adminDeleteCoupon(it) },
                            onSaveBanner = { t, sub, b, img, cat -> vm.adminSaveBanner(t, sub, b, img, cat) },
                            onDeleteBanner = { vm.adminDeleteBanner(it) },
                            onSaveSettings = { com, thr, fee, ann, maint -> vm.adminSaveSettings(com, thr, fee, ann, maint) },
                            onBroadcastNotification = { t, m -> vm.adminBroadcastNotification(t, m) }
                        )
                    }
                }
            }
        }
    }
}
