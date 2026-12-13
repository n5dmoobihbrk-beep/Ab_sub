package com.example.ui.navigation

object NavRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_PRODUCT_DETAIL = "product_detail"
    const val ARG_PRODUCT_ID = "productId"
    const val ROUTE_PRODUCT_DETAIL_PATTERN = "$ROUTE_PRODUCT_DETAIL/{$ARG_PRODUCT_ID}"
    const val ROUTE_CART = "cart"
    const val ROUTE_ORDERS = "orders"
    const val ROUTE_SUPPORT = "support"

    fun productDetailRoute(productId: String): String = "$ROUTE_PRODUCT_DETAIL/$productId"
}
