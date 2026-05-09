package com.sistemagestion.productapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ProductApp()
        }
    }
}

data class Product(
    val id: Int,
    var name: String,
    var sku: String,
    var category: String,
    var price: Double,
    var stock: Int,
    var minStock: Int,
    var imageRes: Int
)

val PinkPastel = Color(0xFFF8BBD0)

@Composable
fun ProductApp() {

    val productList = remember {

        mutableStateListOf(

            Product(
                1,
                "Perfume Vanilla",
                "PER001",
                "Perfumería",
                350.0,
                3,
                5,
                R.drawable.perfume
            ),

            Product(
                2,
                "Audífonos Bluetooth",
                "AUD002",
                "Tecnología",
                275.0,
                12,
                4,
                R.drawable.audifonos
            ),

            Product(
                3,
                "Kit de Uñas",
                "UNA003",
                "Belleza",
                180.0,
                6,
                3,
                R.drawable.nails
            ),

            Product(
                4,
                "Botella Deportiva",
                "BOT004",
                "Fitness",
                120.0,
                2,
                5,
                R.drawable.botella
            ),

            Product(
                5,
                "Teclado Compacto",
                "TEC005",
                "Accesorios",
                450.0,
                8,
                2,
                R.drawable.teclado
            )
        )
    }

    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    var showAddScreen by remember { mutableStateOf(false) }

    var editingProduct by remember { mutableStateOf<Product?>(null) }

    when {

        showAddScreen -> {

            ProductFormScreen(
                title = "Nuevo Producto",

                productToEdit = null,

                onSave = {

                    productList.add(it)

                    showAddScreen = false
                },

                onBack = {
                    showAddScreen = false
                }
            )
        }

        editingProduct != null -> {

            ProductFormScreen(
                title = "Editar Producto",

                productToEdit = editingProduct,

                onSave = { updatedProduct ->

                    val index =
                        productList.indexOfFirst { it.id == updatedProduct.id }

                    if (index != -1) {

                        productList[index] = updatedProduct
                    }

                    selectedProduct = updatedProduct

                    editingProduct = null
                },

                onBack = {
                    editingProduct = null
                }
            )
        }

        selectedProduct != null -> {

            DetailScreen(
                product = selectedProduct!!,

                onBack = {
                    selectedProduct = null
                },

                onEdit = {
                    editingProduct = selectedProduct
                },

                onDelete = {

                    productList.remove(selectedProduct!!)

                    selectedProduct = null
                }
            )
        }

        else -> {

            HomeScreen(
                products = productList,

                onProductClick = {
                    selectedProduct = it
                },

                onAddClick = {
                    showAddScreen = true
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    products: List<Product>,
    onProductClick: (Product) -> Unit,
    onAddClick: () -> Unit
) {

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Inventory Stock")
                }
            )
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .padding(padding)
                .padding(16.dp)

        ) {

            Text(
                text = "Productos registrados: ${products.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(products) { product ->

                    Card(

                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 5.dp
                        ),

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clickable {
                                onProductClick(product)
                            }

                    ) {

                        Row(
                            modifier = Modifier.padding(12.dp)
                        ) {

                            Image(
                                painter = painterResource(id = product.imageRes),

                                contentDescription = product.name,

                                modifier = Modifier.size(90.dp),

                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {

                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text("Categoría: ${product.category}")

                                Text("Precio: Q.${product.price}")

                                Text("Stock: ${product.stock}")

                                if (product.stock <= product.minStock) {

                                    Spacer(modifier = Modifier.height(6.dp))

                                    AssistChip(
                                        onClick = { },

                                        label = {
                                            Text("Stock Bajo")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(

                onClick = onAddClick,

                colors = ButtonDefaults.buttonColors(
                    containerColor = PinkPastel
                ),

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Agregar Producto")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    title: String,
    productToEdit: Product?,
    onSave: (Product) -> Unit,
    onBack: () -> Unit
) {

    var name by remember {
        mutableStateOf(productToEdit?.name ?: "")
    }

    var sku by remember {
        mutableStateOf(productToEdit?.sku ?: "")
    }

    var category by remember {
        mutableStateOf(productToEdit?.category ?: "")
    }

    var price by remember {
        mutableStateOf(productToEdit?.price?.toString() ?: "")
    }

    var stock by remember {
        mutableStateOf(productToEdit?.stock?.toString() ?: "")
    }

    var minStock by remember {
        mutableStateOf(productToEdit?.minStock?.toString() ?: "")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text(title)
                }
            )
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .padding(padding)
                .padding(16.dp)

        ) {

            OutlinedTextField(
                value = name,

                onValueChange = {
                    name = it
                },

                label = {
                    Text("Nombre")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = sku,

                onValueChange = {
                    sku = it
                },

                label = {
                    Text("SKU")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = category,

                onValueChange = {
                    category = it
                },

                label = {
                    Text("Categoría")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = price,

                onValueChange = {
                    price = it
                },

                label = {
                    Text("Precio")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = stock,

                onValueChange = {
                    stock = it
                },

                label = {
                    Text("Stock")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = minStock,

                onValueChange = {
                    minStock = it
                },

                label = {
                    Text("Stock mínimo")
                },

                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage.isNotBlank()) {

                Spacer(modifier = Modifier.height(8.dp))

                Text(errorMessage)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(

                onClick = {

                    if (
                        name.isBlank() ||
                        sku.isBlank() ||
                        category.isBlank() ||
                        price.isBlank() ||
                        stock.isBlank() ||
                        minStock.isBlank()
                    ) {

                        errorMessage =
                            "Debe llenar todos los campos"

                        return@Button
                    }

                    val priceValue =
                        price.toDoubleOrNull()

                    val stockValue =
                        stock.toIntOrNull()

                    val minStockValue =
                        minStock.toIntOrNull()

                    if (
                        priceValue == null ||
                        stockValue == null ||
                        minStockValue == null
                    ) {

                        errorMessage =
                            "Ingrese números válidos"

                        return@Button
                    }

                    val product = Product(

                        id =
                            productToEdit?.id
                                ?: (1..1000).random(),

                        name = name,

                        sku = sku,

                        category = category,

                        price = priceValue,

                        stock = stockValue,

                        minStock = minStockValue,

                        imageRes =
                            productToEdit?.imageRes
                                ?: R.drawable.producto_default
                    )

                    onSave(product)
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = PinkPastel
                ),

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Guardar")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(

                onClick = onBack,

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Regresar")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    product: Product,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    var showDialog by remember {
        mutableStateOf(false)
    }

    if (showDialog) {

        AlertDialog(

            onDismissRequest = {
                showDialog = false
            },

            title = {
                Text("Eliminar producto")
            },

            text = {
                Text("¿Seguro que deseas eliminar este producto?")
            },

            confirmButton = {

                Button(

                    onClick = {

                        showDialog = false

                        onDelete()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = PinkPastel
                    )

                ) {

                    Text("Eliminar")
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = {
                        showDialog = false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Detalle del Producto")
                }
            )
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .padding(padding)
                .padding(16.dp)

        ) {

            Card(

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 5.dp
                ),

                modifier = Modifier.fillMaxWidth()

            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Image(

                        painter =
                            painterResource(id = product.imageRes),

                        contentDescription = product.name,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),

                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("SKU: ${product.sku}")

                    Text("Categoría: ${product.category}")

                    Text("Precio: Q.${product.price}")

                    Text("Stock actual: ${product.stock}")

                    Text("Stock mínimo: ${product.minStock}")

                    if (product.stock <= product.minStock) {

                        Spacer(modifier = Modifier.height(8.dp))

                        AssistChip(
                            onClick = { },

                            label = {
                                Text("Stock Bajo")
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(

                onClick = onEdit,

                colors = ButtonDefaults.buttonColors(
                    containerColor = PinkPastel
                ),

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Editar")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(

                onClick = {
                    showDialog = true
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = PinkPastel
                ),

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Eliminar")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(

                onClick = onBack,

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Regresar")
            }
        }
    }
}