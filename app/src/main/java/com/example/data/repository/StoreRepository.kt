package com.example.data.repository

import com.example.data.local.AbSubDao
import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.OrderEntity
import com.example.data.model.DigitalProduct
import com.example.data.model.PlanOption
import com.example.data.model.ProductCatalog
import kotlinx.coroutines.flow.Flow

class StoreRepository(private val dao: AbSubDao) {
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val favoriteIds: Flow<List<String>> = dao.observeFavoriteIds()

    fun getProducts(): List<DigitalProduct> = ProductCatalog.products

    fun getProductById(productId: String): DigitalProduct? = ProductCatalog.findProduct(productId)

    suspend fun addToCart(product: DigitalProduct, plan: PlanOption) {
        val existing = dao.findCartItem(product.id, plan.id)
        if (existing != null) {
            dao.updateCartItemQuantity(existing.id, existing.quantity + 1)
        } else {
            dao.insertCartItem(
                CartItemEntity(
                    productId = product.id,
                    productName = product.name,
                    planId = plan.id,
                    planLabel = plan.durationLabelAr,
                    priceDzd = plan.priceDzd,
                    priceUsd = plan.priceUsd,
                    quantity = 1
                )
            )
        }
    }

    suspend fun updateQuantity(itemId: Int, newQuantity: Int) {
        if (newQuantity <= 0) {
            dao.deleteCartItemById(itemId)
        } else {
            dao.updateCartItemQuantity(itemId, newQuantity)
        }
    }

    suspend fun removeFromCart(itemId: Int) {
        dao.deleteCartItemById(itemId)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun placeOrder(order: OrderEntity) {
        dao.insertOrder(order)
        dao.clearCart()
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        dao.updateOrderStatus(orderId, status)
    }

    suspend fun toggleFavorite(productId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.deleteFavorite(productId)
        } else {
            dao.insertFavorite(FavoriteEntity(productId = productId))
        }
    }
}
