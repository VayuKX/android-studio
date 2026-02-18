package com.example.myapplication


import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch


@Entity(tableName = "order")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val size: String,
    val num: Int,
    val note: String?
)


@Entity(tableName = "cart")
data class CartEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productId: Int,
    val title: String,
    val price: Double,
    val image: String,
    val quantity: Int = 1
)


@Entity(tableName = "order_history")
data class OrderHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val orderDate: String,
    val totalAmount: Double,
    val items: String,
    val status: String = "สั่งซื้อแล้ว"
)

@Dao
interface OrderDao {
    @Insert
    suspend fun insert(order: OrderEntity)

    @Query(value = "SELECT * FROM `order`")
    fun getAll(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM `order` where id = :id")
    fun getByID(id: Int): Flow<OrderEntity>

    @Update
    suspend fun update(order: OrderEntity)

    @Delete
    suspend fun delete(order: OrderEntity)
}

@Dao
interface CartDao {
    @Insert
    suspend fun insert(cart: CartEntity)

    @Query("SELECT * FROM cart")
    fun getAll(): Flow<List<CartEntity>>

    @Query("SELECT * FROM cart WHERE productId = :productId")
    suspend fun getByProductId(productId: Int): CartEntity?

    @Update
    suspend fun update(cart: CartEntity)

    @Delete
    suspend fun delete(cart: CartEntity)

    @Query("DELETE FROM cart")
    suspend fun deleteAll()
}


@Dao
interface OrderHistoryDao {
    @Insert
    suspend fun insert(orderHistory: OrderHistoryEntity)

    @Query("SELECT * FROM order_history ORDER BY id DESC")
    fun getAll(): Flow<List<OrderHistoryEntity>>

    @Query("SELECT * FROM order_history WHERE id = :id")
    fun getById(id: Int): Flow<OrderHistoryEntity>

    @Delete
    suspend fun delete(orderHistory: OrderHistoryEntity)
}

@Database(
    entities = [OrderEntity::class, CartEntity::class, OrderHistoryEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
    abstract fun cartDao(): CartDao
    abstract fun orderHistoryDao(): OrderHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java, "order_db"
                )
                    .fallbackToDestructiveMigration()
                    .build().also {
                        INSTANCE = it
                    }
            }
        }
    }
}

class OrderRepository(private val dao: OrderDao) {
    suspend fun insert(order: OrderEntity) {
        dao.insert(order)
    }

    val drinks = dao.getAll()

    fun getDrinkById(id: Int): Flow<OrderEntity> {
        return dao.getByID(id)
    }

    suspend fun update(order: OrderEntity) {
        dao.update(order)
    }

    suspend fun delete(order: OrderEntity) {
        dao.delete(order)
    }
}


class CartRepository(private val dao: CartDao) {
    suspend fun insert(cart: CartEntity) {

        val existingCart = dao.getByProductId(cart.productId)
        if (existingCart != null) {
            dao.update(existingCart.copy(quantity = existingCart.quantity + cart.quantity))
        } else {

            dao.insert(cart)
        }
    }

    val carts = dao.getAll()

    suspend fun update(cart: CartEntity) {
        dao.update(cart)
    }

    suspend fun delete(cart: CartEntity) {
        dao.delete(cart)
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }
}

class OrderHistoryRepository(private val dao: OrderHistoryDao) {
    suspend fun insert(orderHistory: OrderHistoryEntity) {
        dao.insert(orderHistory)
    }

    val orderHistories = dao.getAll()

    fun getById(id: Int): Flow<OrderHistoryEntity> {
        return dao.getById(id)
    }

    suspend fun delete(orderHistory: OrderHistoryEntity) {
        dao.delete(orderHistory)
    }
}

class OrderViewModel(private val repository: OrderRepository) : ViewModel() {
    fun insertOrder(size: String, num: Int, note: String?) {
        viewModelScope.launch {
            repository.insert(
                OrderEntity(
                    size = size,
                    num = num,
                    note = note
                )
            )
        }
    }

    val drinks = repository.drinks

    fun getDrinkID(id: Int): Flow<OrderEntity> {
        return repository.getDrinkById(id)
    }

    fun updateDrink(
        id: Int, size: String, num: Int, moreDetail: String?
    ) {
        viewModelScope.launch {
            repository.update(
                OrderEntity(
                    id = id,
                    size = size,
                    num = num,
                    note = moreDetail
                )
            )
        }
    }

    fun deleteDrink(order: OrderEntity) {
        viewModelScope.launch {
            repository.delete(order)
        }
    }
}

class CartViewModel(private val repository: CartRepository) : ViewModel() {

    val carts = repository.carts

    fun addToCart(product: Products, quantity: Int = 1) {
        viewModelScope.launch {
            repository.insert(
                CartEntity(
                    productId = product.id,
                    title = product.title,
                    price = product.price,
                    image = product.image,
                    quantity = quantity
                )
            )
        }
    }

    fun updateCart(cart: CartEntity) {
        viewModelScope.launch {
            repository.update(cart)
        }
    }

    fun deleteCart(cart: CartEntity) {
        viewModelScope.launch {
            repository.delete(cart)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}


class OrderHistoryViewModel(private val repository: OrderHistoryRepository) : ViewModel() {

    val orderHistories = repository.orderHistories

    fun createOrder(carts: List<CartEntity>) {
        viewModelScope.launch {
            val currentDate = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date())

            val totalAmount = carts.sumOf { it.price * it.quantity }

            val itemsJson = carts.joinToString(",") { cart ->
                "{\"title\":\"${cart.title}\",\"price\":${cart.price},\"quantity\":${cart.quantity}}"
            }

            repository.insert(
                OrderHistoryEntity(
                    orderDate = currentDate,
                    totalAmount = totalAmount,
                    items = "[$itemsJson]"
                )
            )
        }
    }

    fun deleteOrder(orderHistory: OrderHistoryEntity) {
        viewModelScope.launch {
            repository.delete(orderHistory)
        }
    }
}

class OrderViewModelFactory(context: Context) : ViewModelProvider.Factory {

    private val dao = AppDatabase.getDatabase(context).orderDao()
    private val repository = OrderRepository(dao)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderViewModel::class.java)) {
            return OrderViewModel(repository) as T
        }
        throw IllegalArgumentException("ไม่รู้จัก Viewmodel class ที่ใช้งาน")
    }
}

class CartViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val dao = AppDatabase.getDatabase(context).cartDao()
    private val repository = CartRepository(dao)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CartViewModel::class.java)) {
            return CartViewModel(repository) as T
        }
        throw IllegalArgumentException("ไม่รู้จัก ViewModel class ที่ใช้งาน")
    }
}

class OrderHistoryViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val dao = AppDatabase.getDatabase(context).orderHistoryDao()
    private val repository = OrderHistoryRepository(dao)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderHistoryViewModel::class.java)) {
            return OrderHistoryViewModel(repository) as T
        }
        throw IllegalArgumentException("ไม่รู้จัก ViewModel class ที่ใช้งาน")
    }
}