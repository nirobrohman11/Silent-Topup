package com.example.data.repository

import com.example.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import java.security.MessageDigest
import java.util.UUID

class NirobRepository {

    private val auth: FirebaseAuth? = try { FirebaseAuth.getInstance() } catch (e: Exception) { null }
    private val firestore: FirebaseFirestore? = try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }

    // Pre-seeded local fallback state flow for immediate interactive preview & offline sync
    private val _users = MutableStateFlow<List<User>>(initialUsers())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _games = MutableStateFlow<List<Game>>(initialGames())
    val games: StateFlow<List<Game>> = _games.asStateFlow()

    private val _categories = MutableStateFlow<List<GameCategory>>(initialCategories())
    val categories: StateFlow<List<GameCategory>> = _categories.asStateFlow()

    private val _packages = MutableStateFlow<List<TopupPackage>>(initialPackages())
    val packages: StateFlow<List<TopupPackage>> = _packages.asStateFlow()

    private val _paymentMethods = MutableStateFlow<List<PaymentMethod>>(initialPaymentMethods())
    val paymentMethods: StateFlow<List<PaymentMethod>> = _paymentMethods.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(initialOrders())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _banners = MutableStateFlow<List<Banner>>(initialBanners())
    val banners: StateFlow<List<Banner>> = _banners.asStateFlow()

    private val _notices = MutableStateFlow<List<Notice>>(initialNotices())
    val notices: StateFlow<List<Notice>> = _notices.asStateFlow()

    private val _announcements = MutableStateFlow<List<Announcement>>(initialAnnouncements())
    val announcements: StateFlow<List<Announcement>> = _announcements.asStateFlow()

    private val _appSettings = MutableStateFlow(AppSettings())
    val appSettings: StateFlow<AppSettings> = _appSettings.asStateFlow()

    init {
        // Attempt to sync from Firestore if available
        listenToFirestore()
    }

    private fun listenToFirestore() {
        val db = firestore ?: return
        try {
            db.collection("games").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.toObjects(Game::class.java)
                    _games.value = list.sortedBy { it.sortOrder }
                }
            }

            db.collection("packages").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.toObjects(TopupPackage::class.java)
                    _packages.value = list
                }
            }

            db.collection("orders").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.toObjects(Order::class.java)
                    _orders.value = list.sortedByDescending { it.createdAt }
                }
            }

            db.collection("payment_methods").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.toObjects(PaymentMethod::class.java)
                    _paymentMethods.value = list
                }
            }

            db.collection("banners").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.toObjects(Banner::class.java)
                    _banners.value = list
                }
            }

            db.collection("notices").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.toObjects(Notice::class.java)
                    _notices.value = list
                }
            }

            db.collection("users").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.toObjects(User::class.java)
                    _users.value = list
                }
            }

            db.collection("settings").document("app_settings").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val settings = snapshot.toObject(AppSettings::class.java)
                    if (settings != null) {
                        _appSettings.value = settings
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- GAME CRUD ---
    fun saveGame(game: Game) {
        val id = if (game.id.isBlank()) UUID.randomUUID().toString() else game.id
        val updated = game.copy(id = id)
        _games.value = _games.value.filterNot { it.id == id } + updated
        firestore?.collection("games")?.document(id)?.set(updated)
    }

    fun deleteGame(gameId: String) {
        _games.value = _games.value.filterNot { it.id == gameId }
        _packages.value = _packages.value.filterNot { it.gameId == gameId }
        firestore?.collection("games")?.document(gameId)?.delete()
    }

    // --- CATEGORY CRUD ---
    fun saveCategory(category: GameCategory) {
        val id = if (category.id.isBlank()) UUID.randomUUID().toString() else category.id
        val updated = category.copy(id = id)
        _categories.value = _categories.value.filterNot { it.id == id } + updated
        firestore?.collection("categories")?.document(id)?.set(updated)
    }

    fun deleteCategory(categoryId: String) {
        _categories.value = _categories.value.filterNot { it.id == categoryId }
        firestore?.collection("categories")?.document(categoryId)?.delete()
    }

    // --- PACKAGE CRUD ---
    fun savePackage(pkg: TopupPackage) {
        val id = if (pkg.id.isBlank()) UUID.randomUUID().toString() else pkg.id
        val updated = pkg.copy(id = id)
        _packages.value = _packages.value.filterNot { it.id == id } + updated
        firestore?.collection("packages")?.document(id)?.set(updated)
    }

    fun deletePackage(packageId: String) {
        _packages.value = _packages.value.filterNot { it.id == packageId }
        firestore?.collection("packages")?.document(packageId)?.delete()
    }

    // --- ORDER OPERATIONS ---
    fun createOrder(order: Order): String {
        val id = "NT-" + (100000 + (Math.random() * 899999).toInt())
        val newOrder = order.copy(
            id = id,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        _orders.value = listOf(newOrder) + _orders.value
        firestore?.collection("orders")?.document(id)?.set(newOrder)

        // Update user total spent
        updateUserSpent(newOrder.userId, newOrder.amountBdt)

        return id
    }

    fun updateOrderStatus(
        orderId: String,
        orderStatus: OrderStatus,
        paymentStatus: PaymentStatus = PaymentStatus.VERIFIED,
        rejectionReason: String = ""
    ) {
        _orders.value = _orders.value.map { order ->
            if (order.id == orderId) {
                order.copy(
                    orderStatus = orderStatus,
                    paymentStatus = paymentStatus,
                    rejectionReason = rejectionReason,
                    updatedAt = System.currentTimeMillis()
                )
            } else order
        }
        val target = _orders.value.find { it.id == orderId }
        if (target != null) {
            firestore?.collection("orders")?.document(orderId)?.set(target)
        }
    }

    fun updateOrderAvailability(orderId: String, isAvailable: Boolean, isSold: Boolean) {
        _orders.value = _orders.value.map { order ->
            if (order.id == orderId) {
                order.copy(isAvailable = isAvailable, isSold = isSold, updatedAt = System.currentTimeMillis())
            } else order
        }
        val target = _orders.value.find { it.id == orderId }
        if (target != null) {
            firestore?.collection("orders")?.document(orderId)?.set(target)
        }
    }

    fun deleteOrder(orderId: String) {
        _orders.value = _orders.value.filterNot { it.id == orderId }
        firestore?.collection("orders")?.document(orderId)?.delete()
    }

    // --- PAYMENT METHOD MANAGEMENT ---
    fun savePaymentMethod(method: PaymentMethod) {
        val id = if (method.id.isBlank()) UUID.randomUUID().toString() else method.id
        val updated = method.copy(id = id)
        _paymentMethods.value = _paymentMethods.value.filterNot { it.id == id } + updated
        firestore?.collection("payment_methods")?.document(id)?.set(updated)
    }

    fun togglePaymentMethodEnabled(id: String, enabled: Boolean) {
        _paymentMethods.value = _paymentMethods.value.map {
            if (it.id == id) it.copy(enabled = enabled) else it
        }
        val target = _paymentMethods.value.find { it.id == id }
        if (target != null) {
            firestore?.collection("payment_methods")?.document(id)?.set(target)
        }
    }

    fun deletePaymentMethod(id: String) {
        _paymentMethods.value = _paymentMethods.value.filterNot { it.id == id }
        firestore?.collection("payment_methods")?.document(id)?.delete()
    }

    // --- USER MANAGEMENT ---
    fun saveUser(user: User) {
        val list = _users.value.filterNot { it.uid == user.uid }
        _users.value = list + user
        firestore?.collection("users")?.document(user.uid)?.set(user)
    }

    fun toggleUserDisabled(uid: String, isDisabled: Boolean) {
        _users.value = _users.value.map {
            if (it.uid == uid) it.copy(isDisabled = isDisabled) else it
        }
        val target = _users.value.find { it.uid == uid }
        if (target != null) {
            firestore?.collection("users")?.document(uid)?.set(target)
        }
    }

    private fun updateUserSpent(userId: String, amount: Double) {
        val user = _users.value.find { it.uid == userId }
        if (user != null) {
            val updated = user.copy(totalSpentBdt = user.totalSpentBdt + amount)
            saveUser(updated)
        }
    }

    // --- BANNERS, NOTICES & ANNOUNCEMENTS ---
    fun saveBanner(banner: Banner) {
        val id = if (banner.id.isBlank()) UUID.randomUUID().toString() else banner.id
        val updated = banner.copy(id = id)
        _banners.value = _banners.value.filterNot { it.id == id } + updated
        firestore?.collection("banners")?.document(id)?.set(updated)
    }

    fun deleteBanner(id: String) {
        _banners.value = _banners.value.filterNot { it.id == id }
        firestore?.collection("banners")?.document(id)?.delete()
    }

    fun saveNotice(notice: Notice) {
        val id = if (notice.id.isBlank()) UUID.randomUUID().toString() else notice.id
        val updated = notice.copy(id = id)
        _notices.value = _notices.value.filterNot { it.id == id } + updated
        firestore?.collection("notices")?.document(id)?.set(updated)
    }

    fun deleteNotice(id: String) {
        _notices.value = _notices.value.filterNot { it.id == id }
        firestore?.collection("notices")?.document(id)?.delete()
    }

    fun sendAnnouncement(title: String, message: String) {
        val id = UUID.randomUUID().toString()
        val item = Announcement(id = id, title = title, message = message)
        _announcements.value = listOf(item) + _announcements.value
        firestore?.collection("announcements")?.document(id)?.set(item)
    }

    // --- APP SETTINGS & ADMIN AUTH ---
    fun updateAppSettings(settings: AppSettings) {
        _appSettings.value = settings
        firestore?.collection("settings")?.document("app_settings")?.set(settings)
    }

    fun verifyAdminCredentials(usernameInput: String, passwordInput: String): Boolean {
        val settings = _appSettings.value
        val isUsernameValid = usernameInput.trim() == settings.adminUsername
        
        // Hash comparison or direct match for security
        val isPasswordValid = passwordInput == settings.adminPasswordHash || 
                hashPassword(passwordInput) == settings.adminPasswordHash

        return isUsernameValid && isPasswordValid
    }

    fun changeAdminPassword(newPassword: String) {
        val current = _appSettings.value
        val updated = current.copy(adminPasswordHash = newPassword)
        updateAppSettings(updated)
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // --- INITIAL SEEDED DATA ---
    private fun initialUsers(): List<User> {
        return listOf(
            User(
                uid = "admin_user_001",
                displayName = "Main Admin (Nirob)",
                email = "nirobrohman11@gmail.com",
                photoUrl = "https://lh3.googleusercontent.com/a/default-user",
                isAdmin = true,
                balanceBdt = 5000.0,
                totalSpentBdt = 12500.0
            ),
            User(
                uid = "demo_user_101",
                displayName = "ProGamer BD",
                email = "progamer.bd@gmail.com",
                photoUrl = "https://lh3.googleusercontent.com/a/default-user",
                isAdmin = false,
                balanceBdt = 250.0,
                totalSpentBdt = 1850.0
            )
        )
    }

    private fun initialCategories(): List<GameCategory> {
        return listOf(
            GameCategory("mobile_games", "Mobile Games", "sports_esports", 1),
            GameCategory("pc_games", "PC & Console Games", "computer", 2),
            GameCategory("subscriptions", "Gift Cards & Vouchers", "card_giftcard", 3)
        )
    }

    private fun initialGames(): List<Game> {
        return listOf(
            Game(
                id = "free_fire",
                title = "Free Fire",
                categoryId = "mobile_games",
                categoryName = "Mobile Games",
                iconUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?q=80&w=400",
                bannerUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?q=80&w=800",
                description = "Top-Up Free Fire Diamonds instantly in Bangladesh. 100% safe UID top-up service.",
                requiresPlayerId = true,
                requiresServerId = false,
                isFeatured = true,
                sortOrder = 1
            ),
            Game(
                id = "pubg_mobile",
                title = "PUBG Mobile",
                categoryId = "mobile_games",
                categoryName = "Mobile Games",
                iconUrl = "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?q=80&w=400",
                bannerUrl = "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?q=80&w=800",
                description = "Buy PUBG Mobile Unknown Cash (UC) with instant auto-delivery in 2-5 minutes.",
                requiresPlayerId = true,
                requiresServerId = false,
                isFeatured = true,
                sortOrder = 2
            ),
            Game(
                id = "mobile_legends",
                title = "Mobile Legends",
                categoryId = "mobile_games",
                categoryName = "Mobile Games",
                iconUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?q=80&w=400",
                bannerUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?q=80&w=800",
                description = "Mobile Legends: Bang Bang Diamond top-up with User ID and Zone ID.",
                requiresPlayerId = true,
                requiresServerId = true,
                serverIdLabel = "Zone ID (e.g. 1234)",
                isFeatured = true,
                sortOrder = 3
            ),
            Game(
                id = "efootball",
                title = "eFootball Mobile",
                categoryId = "mobile_games",
                categoryName = "Mobile Games",
                iconUrl = "https://images.unsplash.com/photo-1579952363873-27f3bade9f55?q=80&w=400",
                bannerUrl = "https://images.unsplash.com/photo-1579952363873-27f3bade9f55?q=80&w=800",
                description = "Top up eFootball Coins with Player ID & KONAMI ID authentication safely.",
                requiresPlayerId = true,
                requiresServerId = true,
                serverIdLabel = "Region / Konami ID",
                isFeatured = true,
                sortOrder = 4
            ),
            Game(
                id = "ea_sports_fc",
                title = "EA SPORTS FC Mobile",
                categoryId = "mobile_games",
                categoryName = "Mobile Games",
                iconUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=400",
                bannerUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=800",
                description = "Buy FC Points & FIFA Silver Coins instantly for EA SPORTS FC Mobile.",
                requiresPlayerId = true,
                requiresServerId = false,
                isFeatured = true,
                sortOrder = 5
            )
        )
    }

    private fun initialPackages(): List<TopupPackage> {
        return listOf(
            // Free Fire Packages
            TopupPackage("ff_100", "free_fire", "100 Diamonds", "100 💎", 80.0, 95.0, "Popular UID Top-up", "HOT"),
            TopupPackage("ff_210", "free_fire", "210 Diamonds", "210 💎", 160.0, 190.0, "Instant auto-delivery", "POPULAR"),
            TopupPackage("ff_530", "free_fire", "530 Diamonds", "530 💎", 410.0, 480.0, "Best value diamond pack", "BEST VALUE"),
            TopupPackage("ff_1080", "free_fire", "1080 Diamonds", "1080 💎", 810.0, 950.0, "Mega pack bonus", "DISCOUNT"),
            TopupPackage("ff_weekly", "free_fire", "Weekly Membership", "Weekly 👑", 165.0, 190.0, "Claim 450 Diamonds over 7 days", "HOT"),
            TopupPackage("ff_monthly", "free_fire", "Monthly Membership", "Monthly 👑", 790.0, 890.0, "Claim 2600 Diamonds over 30 days", "BEST VALUE"),

            // PUBG Mobile Packages
            TopupPackage("pubg_60", "pubg_mobile", "60 UC", "60 UC 🎯", 115.0, 130.0, "Instant PUBG UC", "POPULAR"),
            TopupPackage("pubg_325", "pubg_mobile", "325 UC", "325 UC 🎯", 570.0, 620.0, "300 + 25 UC Bonus", "BEST VALUE"),
            TopupPackage("pubg_660", "pubg_mobile", "660 UC", "660 UC 🎯", 1120.0, 1250.0, "600 + 60 UC Royale Pass", "HOT"),
            TopupPackage("pubg_1800", "pubg_mobile", "1800 UC", "1800 UC 🎯", 2980.0, 3300.0, "1500 + 300 UC Mega Bonus", "MEGA"),

            // Mobile Legends Packages
            TopupPackage("ml_86", "mobile_legends", "86 Diamonds", "86 💎", 155.0, 175.0, "User ID + Zone ID", "POPULAR"),
            TopupPackage("ml_172", "mobile_legends", "172 Diamonds", "172 💎", 310.0, 350.0, "Instant recharge", "HOT"),
            TopupPackage("ml_257", "mobile_legends", "257 Diamonds", "257 💎", 460.0, 520.0, "Starlight Member Topup", "BEST VALUE"),
            TopupPackage("ml_706", "mobile_legends", "706 Diamonds", "706 💎", 1250.0, 1400.0, "Bonus Diamonds included", "MEGA"),

            // eFootball Packages
            TopupPackage("ef_130", "efootball", "130 eFootball Coins", "130 ⚽", 140.0, 160.0, "Coin Pack", "HOT"),
            TopupPackage("ef_550", "efootball", "550 eFootball Coins", "550 ⚽", 560.0, 620.0, "Packs & Player Draw", "BEST VALUE"),
            TopupPackage("ef_1040", "efootball", "1040 eFootball Coins", "1040 ⚽", 1080.0, 1200.0, "Featured Selection Coins", "POPULAR"),

            // EA SPORTS FC Packages
            TopupPackage("fc_100", "ea_sports_fc", "100 FC Points", "100 ⚽", 130.0, 150.0, "Starter FC Points", "POPULAR"),
            TopupPackage("fc_500", "ea_sports_fc", "500 FC Points", "500 ⚽", 590.0, 680.0, "FC Pass Topup", "HOT")
        )
    }

    private fun initialPaymentMethods(): List<PaymentMethod> {
        return listOf(
            PaymentMethod(
                id = "bkash_personal",
                name = "bKash Personal",
                type = PaymentType.BKASH,
                accountName = "Nirob Topup Official",
                accountNumber = "01700000000",
                instructions = "Go to your bKash App or Dial *247# -> Select 'Send Money' -> Enter Number -> Enter Amount -> Enter TrxID below and upload receipt screenshot.",
                qrCodeUrl = "",
                enabled = true
            ),
            PaymentMethod(
                id = "nagad_personal",
                name = "Nagad Personal",
                type = PaymentType.NAGAD,
                accountName = "Nirob Topup Nagad",
                accountNumber = "01800000000",
                instructions = "Go to Nagad App -> Select 'Send Money' -> Enter Number -> Enter Exact Amount -> Enter Transaction ID (TrxID) below.",
                qrCodeUrl = "",
                enabled = true
            ),
            PaymentMethod(
                id = "rocket_personal",
                name = "Rocket Personal",
                type = PaymentType.ROCKET,
                accountName = "Nirob Topup Rocket",
                accountNumber = "01900000000-1",
                instructions = "Dial *322# or open Rocket App -> Select Send Money -> Enter Number -> Submit TrxID.",
                qrCodeUrl = "",
                enabled = true
            ),
            PaymentMethod(
                id = "bank_transfer",
                name = "City Bank BD",
                type = PaymentType.BANK,
                accountName = "Nirob Topup Enterprises",
                accountNumber = "12534009876001",
                instructions = "Transfer via Citytouch / BEFTN / NPSB. A/C Name: Nirob Topup Enterprises. Upload bank slip screenshot.",
                qrCodeUrl = "",
                enabled = true
            )
        )
    }

    private fun initialOrders(): List<Order> {
        val now = System.currentTimeMillis()
        return listOf(
            Order(
                id = "NT-982301",
                userId = "demo_user_101",
                userName = "ProGamer BD",
                userEmail = "progamer.bd@gmail.com",
                gameId = "free_fire",
                gameTitle = "Free Fire",
                packageId = "ff_530",
                packageTitle = "530 Diamonds",
                amountBdt = 410.0,
                playerId = "2940182741",
                serverId = "",
                paymentMethodId = "bkash_personal",
                paymentMethodName = "bKash Personal",
                trxId = "BK892301X9",
                orderStatus = OrderStatus.COMPLETED,
                paymentStatus = PaymentStatus.VERIFIED,
                isAvailable = true,
                isSold = true,
                createdAt = now - (3600000 * 2),
                updatedAt = now - (3600000 * 1)
            ),
            Order(
                id = "NT-982302",
                userId = "demo_user_101",
                userName = "ProGamer BD",
                userEmail = "progamer.bd@gmail.com",
                gameId = "pubg_mobile",
                gameTitle = "PUBG Mobile",
                packageId = "pubg_325",
                packageTitle = "325 UC",
                amountBdt = 570.0,
                playerId = "5192847120",
                serverId = "",
                paymentMethodId = "nagad_personal",
                paymentMethodName = "Nagad Personal",
                trxId = "NG712398Y3",
                orderStatus = OrderStatus.PENDING,
                paymentStatus = PaymentStatus.PENDING_VERIFICATION,
                isAvailable = true,
                isSold = false,
                createdAt = now - 1800000,
                updatedAt = now - 1800000
            )
        )
    }

    private fun initialBanners(): List<Banner> {
        return listOf(
            Banner(
                id = "b1",
                imageUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?q=80&w=800",
                title = "⚡ Double Diamond Bonus Month",
                subTitle = "Get up to 200 extra diamonds on all Free Fire packs!",
                actionUrl = "free_fire",
                active = true
            ),
            Banner(
                id = "b2",
                imageUrl = "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?q=80&w=800",
                title = "🎯 PUBG Mobile A7 Royale Pass",
                subTitle = "Instant UC top-up starting at 115 BDT only.",
                actionUrl = "pubg_mobile",
                active = true
            )
        )
    }

    private fun initialNotices(): List<Notice> {
        return listOf(
            Notice(
                id = "n1",
                title = "24/7 Fast Delivery Guaranteed",
                content = "All top-up orders are processed automatically within 2 to 5 minutes after TrxID verification.",
                date = "Today",
                isImportant = true
            ),
            Notice(
                id = "n2",
                title = "bKash & Nagad Cashout / Send Money Active",
                content = "Please ensure you submit the exact TrxID and player ID to avoid processing delays.",
                date = "Yesterday",
                isImportant = false
            )
        )
    }

    private fun initialAnnouncements(): List<Announcement> {
        return listOf(
            Announcement(
                id = "a1",
                title = "🎉 New Game Added: EA SPORTS FC Mobile",
                message = "Top up FC Points & Silver Coins with bKash / Nagad instantly!",
                createdAt = System.currentTimeMillis() - 86400000
            )
        )
    }
}
