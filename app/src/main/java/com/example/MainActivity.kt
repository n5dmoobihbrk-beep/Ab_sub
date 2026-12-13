package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AbSubDatabase
import com.example.data.model.ProductCatalog
import com.example.data.repository.StoreRepository
import com.example.ui.navigation.NavRoutes
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.AbSubTheme
import com.example.ui.viewmodel.StoreViewModel
import kotlinx.coroutines.launch

private data class BottomNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AbSubDatabase.getInstance(applicationContext)
        val repository = StoreRepository(database.abSubDao())

        setContent {
            val viewModel: StoreViewModel = viewModel(
                factory = StoreViewModel.factory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

            AbSubTheme(darkTheme = uiState.darkTheme) {
                AbSubApp(
                    viewModel = viewModel,
                    snackbarMessage = snackbarMessage
                )
            }
        }
    }
}

@Composable
private fun AbSubApp(
    viewModel: StoreViewModel,
    snackbarMessage: String?
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.consumeSnackbar()
        }
    }

    val destinations = remember {
        listOf(
            BottomNavDestination(
                route = NavRoutes.ROUTE_HOME,
                labelRes = R.string.nav_store,
                selectedIcon = Icons.Filled.Storefront,
                unselectedIcon = Icons.Outlined.Storefront,
                tag = "nav_home"
            ),
            BottomNavDestination(
                route = NavRoutes.ROUTE_CART,
                labelRes = R.string.nav_cart,
                selectedIcon = Icons.Filled.ShoppingCart,
                unselectedIcon = Icons.Outlined.ShoppingCart,
                tag = "nav_cart"
            ),
            BottomNavDestination(
                route = NavRoutes.ROUTE_ORDERS,
                labelRes = R.string.nav_orders,
                selectedIcon = Icons.Filled.ReceiptLong,
                unselectedIcon = Icons.Outlined.ReceiptLong,
                tag = "nav_orders"
            ),
            BottomNavDestination(
                route = NavRoutes.ROUTE_SUPPORT,
                labelRes = R.string.nav_support,
                selectedIcon = Icons.Filled.SupportAgent,
                unselectedIcon = Icons.Outlined.SupportAgent,
                tag = "nav_support"
            )
        )
    }

    val showChromeNavigation = currentRoute != NavRoutes.ROUTE_PRODUCT_DETAIL_PATTERN

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChromeNavigation && !useNavigationRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == NavRoutes.ROUTE_CART && uiState.cartItemCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text(uiState.cartItemCount.toString()) }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChromeNavigation && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == NavRoutes.ROUTE_CART && uiState.cartItemCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text(uiState.cartItemCount.toString()) }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(NavRoutes.ROUTE_HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onToggleCurrency = viewModel::toggleCurrency,
                            onToggleTheme = viewModel::toggleTheme,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchChange = viewModel::updateSearchQuery,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onProductClick = { productId ->
                                navController.navigate(NavRoutes.productDetailRoute(productId))
                            },
                            onCartClick = { navigateTopLevel(NavRoutes.ROUTE_CART) }
                        )
                    }

                    composable(
                        route = NavRoutes.ROUTE_PRODUCT_DETAIL_PATTERN,
                        arguments = listOf(navArgument(NavRoutes.ARG_PRODUCT_ID) { type = NavType.StringType })
                    ) { backStackEntry ->
                        val productId = backStackEntry.arguments?.getString(NavRoutes.ARG_PRODUCT_ID).orEmpty()
                        val product = ProductCatalog.findProduct(productId) ?: ProductCatalog.products.first()
                        ProductDetailScreen(
                            product = product,
                            currencyMode = uiState.currencyMode,
                            isFavorite = uiState.favoriteIds.contains(product.id),
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                            onAddToCart = { plan -> viewModel.addToCart(product, plan) },
                            onBuyNow = { plan ->
                                viewModel.addToCart(product, plan, showMessage = false)
                                navigateTopLevel(NavRoutes.ROUTE_CART)
                            }
                        )
                    }

                    composable(NavRoutes.ROUTE_CART) {
                        CartCheckoutScreen(
                            uiState = uiState,
                            onUpdateQuantity = viewModel::updateCartQuantity,
                            onRemoveItem = viewModel::removeFromCart,
                            onCustomerNameChange = viewModel::updateCustomerName,
                            onActivationEmailChange = viewModel::updateActivationEmail,
                            onWhatsappChange = viewModel::updateWhatsappNumber,
                            onSelectPayment = viewModel::selectPaymentMethod,
                            onPromoInputChange = viewModel::updatePromoInput,
                            onApplyPromo = viewModel::applyPromoCode,
                            onSubmitOrder = {
                                viewModel.submitOrder {
                                    navigateTopLevel(NavRoutes.ROUTE_ORDERS)
                                }
                            },
                            onBrowseProducts = { navigateTopLevel(NavRoutes.ROUTE_HOME) }
                        )
                    }

                    composable(NavRoutes.ROUTE_ORDERS) {
                        OrdersScreen(
                            orders = uiState.orders,
                            lastPlacedOrderCode = uiState.lastPlacedOrderCode,
                            onDismissBanner = viewModel::clearLastPlacedOrder,
                            onAdvanceStatus = viewModel::advanceOrderStatus,
                            onBrowseStore = { navigateTopLevel(NavRoutes.ROUTE_HOME) },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }

                    composable(NavRoutes.ROUTE_SUPPORT) {
                        val favoriteProducts = uiState.products.filter {
                            uiState.favoriteIds.contains(it.id)
                        }
                        SupportScreen(
                            favoriteProducts = favoriteProducts,
                            currencyMode = uiState.currencyMode,
                            onOpenProduct = { productId ->
                                navController.navigate(NavRoutes.productDetailRoute(productId))
                            },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                }
            }
        }
    }
}
