package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.NirobRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(
    val repository: NirobRepository
) : ViewModel() {

    // Repository Flows
    val games: StateFlow<List<Game>> = repository.games
    val categories: StateFlow<List<GameCategory>> = repository.categories
    val packages: StateFlow<List<TopupPackage>> = repository.packages
    val paymentMethods: StateFlow<List<PaymentMethod>> = repository.paymentMethods
    val orders: StateFlow<List<Order>> = repository.orders
    val banners: StateFlow<List<Banner>> = repository.banners
    val notices: StateFlow<List<Notice>> = repository.notices
    val announcements: StateFlow<List<Announcement>> = repository.announcements
    val users: StateFlow<List<User>> = repository.users
    val appSettings: StateFlow<AppSettings> = repository.appSettings

    // UI Search & Filter States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>("all")
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    // Selected Game for detail view
    private val _selectedGame = MutableStateFlow<Game?>(null)
    val selectedGame: StateFlow<Game?> = _selectedGame.asStateFlow()

    // Selected Package for checkout
    private val _selectedPackage = MutableStateFlow<TopupPackage?>(null)
    val selectedPackage: StateFlow<TopupPackage?> = _selectedPackage.asStateFlow()

    // Checkout Form State
    var playerIdInput = MutableStateFlow("")
    var serverIdInput = MutableStateFlow("")
    var selectedPaymentMethod = MutableStateFlow<PaymentMethod?>(null)
    var trxIdInput = MutableStateFlow("")
    var screenshotUri = MutableStateFlow<Uri?>(null)

    // Notification / Toast Message
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Filtered Games Flow
    val filteredGames: StateFlow<List<Game>> = combine(
        games,
        searchQuery,
        selectedCategoryId
    ) { gameList, query, categoryId ->
        gameList.filter { game ->
            val matchesQuery = query.isBlank() || 
                game.title.contains(query, ignoreCase = true) ||
                game.description.contains(query, ignoreCase = true)
            val matchesCategory = categoryId == null || categoryId == "all" || game.categoryId == categoryId
            matchesQuery && matchesCategory && game.active
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Packages for Selected Game
    val selectedGamePackages: StateFlow<List<TopupPackage>> = combine(
        packages,
        selectedGame
    ) { pkgList, game ->
        if (game == null) emptyList()
        else pkgList.filter { it.gameId == game.id && it.active }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryId(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun selectGame(game: Game?) {
        _selectedGame.value = game
        _selectedPackage.value = null
        playerIdInput.value = ""
        serverIdInput.value = ""
    }

    fun selectPackage(pkg: TopupPackage?) {
        _selectedPackage.value = pkg
    }

    fun setPaymentMethod(method: PaymentMethod?) {
        selectedPaymentMethod.value = method
    }

    fun submitOrder(currentUser: User?): Boolean {
        val game = _selectedGame.value
        val pkg = _selectedPackage.value
        val payment = selectedPaymentMethod.value
        val pid = playerIdInput.value.trim()
        val sid = serverIdInput.value.trim()
        val trx = trxIdInput.value.trim()

        if (game == null || pkg == null) {
            _toastMessage.value = "Please select a game and top-up package."
            return false
        }
        if (game.requiresPlayerId && pid.isBlank()) {
            _toastMessage.value = "Player ID / UID is required!"
            return false
        }
        if (game.requiresServerId && sid.isBlank()) {
            _toastMessage.value = "${game.serverIdLabel} is required!"
            return false
        }
        if (payment == null) {
            _toastMessage.value = "Please select a payment method."
            return false
        }
        if (trx.isBlank()) {
            _toastMessage.value = "Please enter your Transaction ID (TrxID)!"
            return false
        }

        val order = Order(
            userId = currentUser?.uid ?: "guest_user",
            userName = currentUser?.displayName ?: "Gamer",
            userEmail = currentUser?.email ?: "gamer@gmail.com",
            gameId = game.id,
            gameTitle = game.title,
            packageId = pkg.id,
            packageTitle = pkg.title,
            amountBdt = pkg.priceBdt,
            playerId = pid,
            serverId = sid,
            paymentMethodId = payment.id,
            paymentMethodName = payment.name,
            trxId = trx,
            screenshotUrl = screenshotUri.value?.toString() ?: "",
            orderStatus = OrderStatus.PENDING,
            paymentStatus = PaymentStatus.PENDING_VERIFICATION,
            isAvailable = true,
            isSold = false
        )

        val orderId = repository.createOrder(order)
        _toastMessage.value = "🎉 Order Submitted Successfully! Order ID: $orderId"
        
        // Reset form
        trxIdInput.value = ""
        screenshotUri.value = null
        return true
    }

    // Admin Operations
    fun saveGame(game: Game) {
        repository.saveGame(game)
        _toastMessage.value = "Game saved successfully!"
    }

    fun deleteGame(gameId: String) {
        repository.deleteGame(gameId)
        _toastMessage.value = "Game deleted!"
    }

    fun saveCategory(category: GameCategory) {
        repository.saveCategory(category)
        _toastMessage.value = "Category saved!"
    }

    fun deleteCategory(categoryId: String) {
        repository.deleteCategory(categoryId)
        _toastMessage.value = "Category deleted!"
    }

    fun savePackage(pkg: TopupPackage) {
        repository.savePackage(pkg)
        _toastMessage.value = "Package saved!"
    }

    fun deletePackage(packageId: String) {
        repository.deletePackage(packageId)
        _toastMessage.value = "Package deleted!"
    }

    fun updateOrderStatus(
        orderId: String,
        orderStatus: OrderStatus,
        paymentStatus: PaymentStatus = PaymentStatus.VERIFIED,
        rejectionReason: String = ""
    ) {
        repository.updateOrderStatus(orderId, orderStatus, paymentStatus, rejectionReason)
        _toastMessage.value = "Order $orderId updated to ${orderStatus.name}!"
    }

    fun updateOrderAvailability(orderId: String, isAvailable: Boolean, isSold: Boolean) {
        repository.updateOrderAvailability(orderId, isAvailable, isSold)
        _toastMessage.value = "Order availability updated!"
    }

    fun deleteOrder(orderId: String) {
        repository.deleteOrder(orderId)
        _toastMessage.value = "Order deleted!"
    }

    fun savePaymentMethod(method: PaymentMethod) {
        repository.savePaymentMethod(method)
        _toastMessage.value = "Payment method saved!"
    }

    fun togglePaymentMethodEnabled(id: String, enabled: Boolean) {
        repository.togglePaymentMethodEnabled(id, enabled)
        _toastMessage.value = if (enabled) "Payment method enabled!" else "Payment method disabled!"
    }

    fun deletePaymentMethod(id: String) {
        repository.deletePaymentMethod(id)
        _toastMessage.value = "Payment method deleted!"
    }

    fun toggleUserDisabled(uid: String, isDisabled: Boolean) {
        repository.toggleUserDisabled(uid, isDisabled)
        _toastMessage.value = if (isDisabled) "User disabled!" else "User enabled!"
    }

    fun saveBanner(banner: Banner) {
        repository.saveBanner(banner)
        _toastMessage.value = "Banner saved!"
    }

    fun deleteBanner(id: String) {
        repository.deleteBanner(id)
        _toastMessage.value = "Banner deleted!"
    }

    fun saveNotice(notice: Notice) {
        repository.saveNotice(notice)
        _toastMessage.value = "Notice saved!"
    }

    fun deleteNotice(id: String) {
        repository.deleteNotice(id)
        _toastMessage.value = "Notice deleted!"
    }

    fun sendAnnouncement(title: String, message: String) {
        repository.sendAnnouncement(title, message)
        _toastMessage.value = "Announcement sent to all users!"
    }

    fun changeAdminPassword(newPassword: String) {
        if (newPassword.isBlank()) {
            _toastMessage.value = "Password cannot be empty!"
            return
        }
        repository.changeAdminPassword(newPassword)
        _toastMessage.value = "Admin Password Changed Successfully!"
    }

    fun updateAppSettings(settings: AppSettings) {
        repository.updateAppSettings(settings)
        _toastMessage.value = "App Settings Updated!"
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
