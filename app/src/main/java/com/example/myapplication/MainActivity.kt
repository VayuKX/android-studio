package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CatchingPokemon
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.myapplication.ui.theme.MyApplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val context = LocalContext.current
                val orderViewModel: OrderViewModel = viewModel(factory = OrderViewModelFactory(context))
                val cartViewModel: CartViewModel = viewModel(factory = CartViewModelFactory(context))
                val orderHistoryViewModel: OrderHistoryViewModel = viewModel(factory = OrderHistoryViewModelFactory(context))

                val cartItems by cartViewModel.carts.collectAsState(initial = emptyList())

                Scaffold(
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF93532E),
                                titleContentColor = Color.White
                            ),
                            title = { Text("Shop App") },
                            actions = {
                                IconButton(onClick = { navController.navigate("cart") }) {
                                    Box {
                                        Icon(
                                            Icons.Default.ShoppingCart,
                                            contentDescription = null,
                                            tint = Color.White
                                        )

                                        if (cartItems.isNotEmpty()) {
                                            Text(
                                                text = "${cartItems.size}",
                                                color = Color.Red,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.TopEnd)
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = Color(0xFF93532E)) {
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                selected = true,
                                onClick = { navController.navigate("home") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF93532E),
                                    selectedTextColor = Color.White,
                                    indicatorColor = Color.White
                                )
                            )
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        Icons.Default.ShoppingCart,
                                        contentDescription = "Cart",
                                        tint = Color.Gray
                                    )
                                },
                                selected = false,
                                onClick = { navController.navigate("cart") }
                            )
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        Icons.Default.History,
                                        contentDescription = "History",
                                        tint = Color.Gray
                                    )
                                },
                                selected = false,
                                onClick = { navController.navigate("history") }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            AllProductsScreen(cartViewModel = cartViewModel)
                        }
                        composable("cart") {
                            CartScreen(
                                navController = navController,
                                cartViewModel = cartViewModel,
                                orderHistoryViewModel = orderHistoryViewModel
                            )
                        }
                        composable("history") {
                            OrderHistoryScreen(
                                navController = navController,
                                viewModel = orderHistoryViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Products, onAddToCart: (Products, Int) -> Unit = { _, _ -> }) {
    var showQuantityDialog by remember { mutableStateOf(false) }
    var quantity by remember { mutableStateOf(1) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = product.image,
                contentDescription = product.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = product.title,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "Price: $${product.price}",
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Category: ${product.category}",
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Rating: ${product.rating.rate} (${product.rating.count})",
                modifier = Modifier.padding(top = 4.dp)
            )

            Button(
                onClick = {
                    quantity = 1
                    showQuantityDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Add to cart"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("ใส่ตะกร้า")
            }
        }
    }

    if (showQuantityDialog) {
        AlertDialog(
            onDismissRequest = { showQuantityDialog = false },
            title = { Text("เลือกจำนวน") },
            text = {
                Column {
                    Text("${product.title}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ราคา: $${product.price}", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "ลด"
                            )
                        }

                        Text(
                            text = "$quantity",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        IconButton(
                            onClick = { quantity++ }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "เพิ่ม"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "รวม: $${String.format("%.2f", product.price * quantity)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF93532E),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddToCart(product, quantity)
                        showQuantityDialog = false
                    }
                ) {
                    Text("ตกลง")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showQuantityDialog = false }
                ) {
                    Text("ยกเลิก")
                }
            }
        )
    }
}

@Composable
fun AllProductsScreen(
    modifier: Modifier = Modifier,
    viewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory(ProductRepository())
    ),
    cartViewModel: CartViewModel
) {
    val state = viewModel.allProduct.observeAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadAllProduct()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (val result = state.value) {
            is Resource.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is Resource.Success -> {
                LazyColumn {
                    items(result.data ?: emptyList()) { product ->
                        ProductItem(
                            product = product,
                            onAddToCart = { selectedProduct, quantity ->
                                cartViewModel.addToCart(selectedProduct, quantity)
                                Toast.makeText(
                                    context,
                                    "เพิ่ม ${selectedProduct.title} จำนวน $quantity ชิ้น ลงตะกร้าแล้ว",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }
            is Resource.Error -> {
                Text(text = result.message ?: "Error")
            }
            null -> Unit
        }
    }
}

@Composable
fun CartScreen(
    navController: NavHostController,
    cartViewModel: CartViewModel,
    orderHistoryViewModel: OrderHistoryViewModel,
    modifier: Modifier = Modifier
) {
    val carts by cartViewModel.carts.collectAsState(initial = emptyList())
    var showDeleteDialog by remember { mutableStateOf<CartEntity?>(null) }
    var showOrderConfirmDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(modifier = modifier.fillMaxSize()) {
        if (carts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(100.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("ตะกร้าว่าง", fontSize = 20.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(carts) { cart ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = cart.image,
                                contentDescription = cart.title,
                                modifier = Modifier.size(80.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cart.title,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$${cart.price}",
                                    fontSize = 16.sp,
                                    color = Color(0xFF93532E),
                                    fontWeight = FontWeight.Bold
                                )
                                Text("จำนวน: ${cart.quantity}")
                                Text(
                                    text = "รวม: $${String.format("%.2f", cart.price * cart.quantity)}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { showDeleteDialog = cart }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }


            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("จำนวนสินค้า:", fontSize = 16.sp)
                        Text("${carts.sumOf { it.quantity }} ชิ้น", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "ยอดรวมทั้งหมด:",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "$${String.format("%.2f", carts.sumOf { it.price * it.quantity })}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF93532E)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showOrderConfirmDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("สั่งซื้อ", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { navController.navigateUp() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Gray
                        )
                    ) {
                        Text("เลือกซื้อสินค้าต่อ")
                    }
                }
            }
        }
    }

    showDeleteDialog?.let { cart ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("ยืนยันการลบ") },
            text = { Text("แน่ใจว่าต้องการลบ ${cart.title} ออกจากตะกร้า?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        cartViewModel.deleteCart(cart)
                        showDeleteDialog = null
                    }
                ) {
                    Text("ลบ", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("ยกเลิก")
                }
            }
        )
    }


    if (showOrderConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showOrderConfirmDialog = false },
            title = { Text("ยืนยันการสั่งซื้อ") },
            text = {
                Text("คุณต้องการสั่งซื้อสินค้า ${carts.size} รายการ\nยอดรวม $${String.format("%.2f", carts.sumOf { it.price * it.quantity })} ใช่หรือไม่?")
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        orderHistoryViewModel.createOrder(carts)

                        cartViewModel.clearCart()
                        showOrderConfirmDialog = false

                        Toast.makeText(context, "สั่งซื้อสำเร็จ!", Toast.LENGTH_SHORT).show()

                        navController.navigate("history") {
                            popUpTo("home")
                        }
                    }
                ) {
                    Text("ยืนยัน")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOrderConfirmDialog = false }) {
                    Text("ยกเลิก")
                }
            }
        )
    }
}

@Composable
fun OrderHistoryScreen(
    navController: NavHostController,
    viewModel: OrderHistoryViewModel,
    modifier: Modifier = Modifier
) {
    val orderHistories by viewModel.orderHistories.collectAsState(initial = emptyList())
    var showDeleteDialog by remember { mutableStateOf<OrderHistoryEntity?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        if (orderHistories.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(100.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("ยังไม่มีประวัติการสั่งซื้อ", fontSize = 20.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(orderHistories) { order ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "คำสั่งซื้อ #${order.id}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = order.orderDate,
                                        fontSize = 14.sp,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "สถานะ: ${order.status}",
                                        fontSize = 14.sp,
                                        color = Color(0xFF93532E)
                                    )
                                }
                                IconButton(onClick = { showDeleteDialog = order }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color.Red
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "ยอดรวม: $${String.format("%.2f", order.totalAmount)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93532E)
                            )
                        }
                    }
                }
            }
        }
    }

    showDeleteDialog?.let { order ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("ยืนยันการลบ") },
            text = { Text("แน่ใจว่าต้องการลบคำสั่งซื้อ #${order.id}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteOrder(order)
                        showDeleteDialog = null
                    }
                ) {
                    Text("ลบ", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("ยกเลิก")
                }
            }
        )
    }
}