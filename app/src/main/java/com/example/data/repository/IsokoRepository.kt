package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.CartLine
import com.example.data.model.DeliveryAddress
import com.example.data.model.DeliveryQuote
import com.example.data.model.GroceryOrder
import com.example.data.model.LocalStore
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class IsokoRepository(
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
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeAddresses(userId: String): Flow<List<DeliveryAddress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DeliveryAddress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<DeliveryAddress> { it.primaryAddress }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeOrders(userId: String): Flow<List<GroceryOrder>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GroceryOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveAddress(
        userId: String,
        existingId: String?,
        label: String,
        city: String,
        sector: String,
        streetLandmark: String,
        phoneNumber: String,
        deliveryNote: String,
        primaryAddress: Boolean,
        currentAddresses: List<DeliveryAddress>
    ): Result<Unit> {
        var docPath = "users/$userId/addresses"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }

            val cleanLabel = label.trim()
            val cleanCity = city.trim()
            val cleanSector = sector.trim()
            val cleanLandmark = streetLandmark.trim()
            val cleanPhone = phoneNumber.trim()
            val cleanNote = deliveryNote.trim()

            require(cleanLabel.length in 1..40) { "Address label must be 1 to 40 characters." }
            require(cleanCity.length in 2..40) { "City name must be 2 to 40 characters." }
            require(cleanSector.length in 2..60) { "Sector must be 2 to 60 characters." }
            require(cleanLandmark.length in 3..140) { "Street or landmark must be 3 to 140 characters." }
            require(cleanPhone.length in 8..20) { "Enter a valid phone number (8–20 characters)." }
            require(cleanNote.length <= 160) { "Delivery note must be 160 characters or fewer." }

            val colRef = db.collection("users").document(uid).collection("addresses")
            val docRef = if (existingId.isNullOrBlank()) colRef.document() else colRef.document(existingId)
            docPath = docRef.path

            val shouldBePrimary = primaryAddress || currentAddresses.isEmpty()
            val batch = db.batch()

            if (shouldBePrimary) {
                currentAddresses
                    .filter { it.primaryAddress && it.id != docRef.id && it.id.isNotBlank() }
                    .forEach { other ->
                        batch.update(
                            colRef.document(other.id),
                            mapOf(
                                "primaryAddress" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
            }

            if (existingId.isNullOrBlank()) {
                val model = DeliveryAddress(
                    userId = uid,
                    label = cleanLabel,
                    city = cleanCity,
                    sector = cleanSector,
                    streetLandmark = cleanLandmark,
                    phoneNumber = cleanPhone,
                    deliveryNote = cleanNote.takeIf { it.isNotEmpty() },
                    primaryAddress = shouldBePrimary
                )
                batch.set(docRef, model.toCreateMap(uid))
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "label" to cleanLabel,
                        "city" to cleanCity,
                        "sector" to cleanSector,
                        "streetLandmark" to cleanLandmark,
                        "phoneNumber" to cleanPhone,
                        "deliveryNote" to cleanNote,
                        "primaryAddress" to shouldBePrimary,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val op = if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun setPrimaryAddress(
        userId: String,
        targetAddressId: String,
        allAddresses: List<DeliveryAddress>
    ): Result<Unit> {
        var docPath = "users/$userId/addresses/$targetAddressId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(targetAddressId.isNotBlank()) { "Address ID must not be blank." }

            val colRef = db.collection("users").document(uid).collection("addresses")
            val batch = db.batch()
            allAddresses
                .filter { it.primaryAddress && it.id != targetAddressId && it.id.isNotBlank() }
                .forEach { other ->
                    batch.update(
                        colRef.document(other.id),
                        mapOf(
                            "primaryAddress" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

            val targetRef = colRef.document(targetAddressId)
            docPath = targetRef.path
            batch.update(
                targetRef,
                mapOf(
                    "primaryAddress" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(
        userId: String,
        addressId: String,
        currentAddresses: List<DeliveryAddress> = emptyList()
    ): Result<Unit> {
        var docPath = "users/$userId/addresses/$addressId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(addressId.isNotBlank()) { "Address ID must not be blank." }
            val colRef = db.collection("users").document(uid).collection("addresses")
            val docRef = colRef.document(addressId)
            docPath = docRef.path

            val target = currentAddresses.firstOrNull { it.id == addressId }
            val remaining = currentAddresses.filter { it.id != addressId && it.id.isNotBlank() }
            if (target?.primaryAddress == true && remaining.isNotEmpty() && remaining.none { it.primaryAddress }) {
                val batch = db.batch()
                batch.delete(docRef)
                batch.update(
                    colRef.document(remaining.first().id),
                    mapOf(
                        "primaryAddress" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        userId: String,
        store: LocalStore,
        cartLines: List<CartLine>,
        deliveryAddressText: String,
        recipientPhone: String,
        paymentMethod: PaymentMethod,
        deliveryQuote: DeliveryQuote,
        deliveryNote: String,
        productNameResolver: (com.example.data.model.GroceryProduct) -> String = { it.name },
        unitResolver: (com.example.data.model.GroceryProduct) -> String = { it.unit }
    ): Result<String> {
        var docPath = "users/$userId/orders"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(cartLines.isNotEmpty()) { "Your basket is empty." }

            val cleanAddress = deliveryAddressText.trim().take(200)
            val cleanPhone = recipientPhone.trim()
            val cleanNote = deliveryNote.trim().take(160)

            require(cleanAddress.length in 5..200) { "Delivery address must be 5 to 200 characters." }
            require(cleanPhone.length in 8..20) { "Phone number must be 8 to 20 characters." }
            require(cleanNote.length <= 160) { "Delivery note must be 160 characters or fewer." }

            val subtotal = cartLines.sumOf { it.lineTotalRwf }
            val totalQty = cartLines.sumOf { it.quantity }.toLong().coerceIn(1L, 200L)
            val summaryLines = cartLines.take(30).map { line ->
                "${line.quantity}x ${productNameResolver(line.product)} (${unitResolver(line.product)}) — ${RwandaGroceryCatalog.formatRwf(line.lineTotalRwf)}"
            }
            val orderCode = "ISK-${(1000..9999).random()}"
            val rider = RwandaGroceryCatalog.riderPool.random()

            val docRef = db.collection("users").document(uid).collection("orders").document()
            docPath = docRef.path

            val order = GroceryOrder(
                userId = uid,
                orderNumber = orderCode,
                storeId = store.id,
                storeName = store.name,
                city = store.cityName,
                deliveryAddressText = cleanAddress,
                recipientPhone = cleanPhone,
                paymentMethod = paymentMethod.name,
                deliveryMode = deliveryQuote.mode.name,
                status = OrderStatus.PLACED.name,
                subtotalRwf = subtotal,
                deliveryFeeRwf = deliveryQuote.netFeeRwf,
                deliveryDiscountRwf = deliveryQuote.discountRwf,
                totalRwf = subtotal + deliveryQuote.netFeeRwf,
                itemCount = totalQty,
                itemsSummary = summaryLines,
                riderName = rider,
                etaMinutes = deliveryQuote.etaMinutes.toLong(),
                deliveryNote = cleanNote.takeIf { it.isNotEmpty() }
            )

            docRef.set(order.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun advanceOrderStatus(userId: String, order: GroceryOrder): Result<Unit> {
        var docPath = "users/$userId/orders/${order.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(order.id.isNotBlank()) { "Order ID must not be blank." }

            val (nextStatus, nextEta) = when (order.parsedStatus) {
                OrderStatus.PLACED -> OrderStatus.PACKING to 22L
                OrderStatus.PACKING -> OrderStatus.ON_THE_WAY to 11L
                OrderStatus.ON_THE_WAY -> OrderStatus.DELIVERED to 0L
                OrderStatus.DELIVERED, OrderStatus.CANCELLED ->
                    return Result.failure(IllegalStateException("Order is already finalized."))
            }

            val docRef = db.collection("users").document(uid).collection("orders").document(order.id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to nextStatus.name,
                    "etaMinutes" to nextEta,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(userId: String, order: GroceryOrder): Result<Unit> {
        var docPath = "users/$userId/orders/${order.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(order.id.isNotBlank()) { "Order ID must not be blank." }
            require(order.parsedStatus == OrderStatus.PLACED || order.parsedStatus == OrderStatus.PACKING) {
                "Only orders still at the store can be cancelled."
            }

            val docRef = db.collection("users").document(uid).collection("orders").document(order.id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun rateDeliveredOrder(
        userId: String,
        order: GroceryOrder,
        stars: Int,
        comment: String
    ): Result<Unit> {
        var docPath = "users/$userId/orders/${order.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(order.id.isNotBlank()) { "Order ID must not be blank." }
            require(order.parsedStatus == OrderStatus.DELIVERED) { "Only delivered orders can be rated." }
            require(order.ratingStars == null) { "This order has already been rated." }
            require(stars in 1..5) { "Rating must be between 1 and 5 stars." }

            val cleanComment = comment.trim()
            require(cleanComment.length <= 200) { "Review comment must be 200 characters or fewer." }

            val payload = mutableMapOf<String, Any>(
                "ratingStars" to stars.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanComment.isNotEmpty()) {
                payload["reviewComment"] = cleanComment
            }

            val docRef = db.collection("users").document(uid).collection("orders").document(order.id)
            docPath = docRef.path
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
