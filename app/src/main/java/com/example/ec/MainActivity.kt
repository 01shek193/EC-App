package com.example.ec

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

/**
 * Punto de entrada principal de la aplicación Android.
 * Arranca la actividad y renderiza la interfaz gráfica usando Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Contenedor principal de la app con el fondo oscuro general
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF0A0712)
            ) {
                MainAppNavigation()
            }
        }
    }
}

// ==========================================
// CONTROLADOR DE NAVEGACIÓN
// ==========================================

/**
 * Esta función es el motor o enrutador de la aplicación.
 * Revisa constantemente el valor de la variable 'currentScreen' y cambia
 * la vista activa en pantalla sin necesidad de crear múltiples actividades.
 */
@Composable
fun MainAppNavigation() {
    // Estado que guarda el nombre de la pantalla actual (por defecto inicia en el login)
    var currentScreen by remember { mutableStateOf("login") }

    when (currentScreen) {
        "login"   -> LoginView(onNavigate = { currentScreen = "catalog" })
        "catalog" -> CatalogView(
            onNavigateDetail = { currentScreen = "detail" },
            onNavigateCart = { currentScreen = "cart" }
        )
        "detail"  -> DetailView(
            onBack = { currentScreen = "catalog" },
            onGoToCart = { currentScreen = "cart" }
        )
        "cart"    -> CartView(
            onBack = { currentScreen = "catalog" },
            onFinish = { currentScreen = "login" }
        )
    }
}

// ==========================================
// VISTA 1: LOGIN (CONEXIÓN SQL NATIVA)
// ==========================================

/**
 * Pantalla interactiva de Login y Registro.
 * Se conecta con 'AppDatabaseHelper' para guardar y validar los datos de manera real en SQL.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginView(onNavigate: () -> Unit) {
    val context = LocalContext.current

    // Instancia el ayudante nativo de la base de datos local
    val dbHelper = remember { AppDatabaseHelper(context) }

    // Permite lanzar hilos secundarios en segundo plano (Coroutines) para no congelar la pantalla al hacer consultas SQL
    val scope = rememberCoroutineScope()

    // Estados dinámicos para saber si estamos logueando o registrando, y para capturar los textos
    var isLoginTab by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Selector superior: cambia visualmente entre la pestaña "Log In" y "Sign Up"
        Row(
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .background(Color(0xFF130F22), RoundedCornerShape(24.dp))
                .padding(4.dp)
        ) {
            Button(
                onClick = { isLoginTab = true },
                colors = ButtonDefaults.buttonColors(containerColor = if (isLoginTab) Color(0xFF7C4DFF) else Color.Transparent),
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp)
            ) { Text("Log In", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }

            Button(
                onClick = { isLoginTab = false },
                colors = ButtonDefaults.buttonColors(containerColor = if (!isLoginTab) Color(0xFF7C4DFF) else Color.Transparent),
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp)
            ) { Text("Sign Up", color = if (!isLoginTab) Color.White else Color(0xFF635F80), fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Si la pestaña activa es Registro (Sign Up), añade los campos obligatorios de la tabla 'cliente'
        if (!isLoginTab) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Full Name", color = Color(0xFF535070)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF7C4DFF), unfocusedBorderColor = Color(0xFF1F1A36), focusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Campos fijos requeridos tanto para ingresar como para registrarse
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email", color = Color(0xFF535070)) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF7C4DFF), unfocusedBorderColor = Color(0xFF1F1A36), focusedTextColor = Color.White)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password", color = Color(0xFF535070)) },
            visualTransformation = PasswordVisualTransformation(), // Encripta visualmente el texto con puntos
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF7C4DFF), unfocusedBorderColor = Color(0xFF1F1A36), focusedTextColor = Color.White)
        )

        // Si es registro, pide también la dirección de envío para guardarla en la tabla 'cliente'
        if (!isLoginTab) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = address, onValueChange = { address = it },
                label = { Text("Address", color = Color(0xFF535070)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF7C4DFF), unfocusedBorderColor = Color(0xFF1F1A36), focusedTextColor = Color.White)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Botón de ejecución lógica: Valida campos y consulta la Base de Datos
        Button(
            onClick = {
                // Validación básica de campos vacíos en el formulario
                if (email.isEmpty() || password.isEmpty() || (!isLoginTab && (name.isEmpty() || address.isEmpty()))) {
                    Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    // Lanzamos la corrutina en segundo plano para interactuar con la BD de forma asíncrona
                    scope.launch {
                        if (isLoginTab) {
                            // --- FLUJO DE INICIO DE SESIÓN ---
                            val exitoLogin = dbHelper.validarLogin(email, password)
                            if (exitoLogin) {
                                Toast.makeText(context, "¡Acceso concedido!", Toast.LENGTH_SHORT).show()
                                onNavigate() // Conmuta la interfaz hacia el catálogo
                            } else {
                                Toast.makeText(context, "Error: Credenciales incorrectas", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            // --- FLUJO DE REGISTRO RELACIONAL (UNO-DOS) ---
                            val exitoRegistro = dbHelper.registrarUsuarioYCliente(name, address, email, password)
                            if (exitoRegistro) {
                                Toast.makeText(context, "Registrado en SQL. ¡Inicia sesión!", Toast.LENGTH_LONG).show()
                                isLoginTab = true // Conmuta automáticamente a la pestaña de Login
                            } else {
                                Toast.makeText(context, "Error al guardar en la base de datos", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(if (isLoginTab) "Log In" else "Sign Up", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// VISTA 2: CATÁLOGO DE PRODUCTOS
// ==========================================

/**
 * Pantalla del catálogo. Muestra una grilla interactiva con los productos.
 * Cuenta con un panel conmutable para activar o desactivar la vista de filtros de marca.
 */
@Composable
fun CatalogView(onNavigateDetail: () -> Unit, onNavigateCart: () -> Unit) {
    var showFilters by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Cabecera del catálogo: Título y botones de control
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Products", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { showFilters = !showFilters }, // Conmuta el estado de visibilidad del panel de filtros
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF161223))
                ) { Text(if (showFilters) "Ocultar Filtros" else "Filtros ⚙️", color = Color.White, fontSize = 13.sp) }

                IconButton(onClick = onNavigateCart) {
                    Text("🛒", fontSize = 22.sp)
                }
            }
        }

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // Panel dinámico de filtros (Se muestra solo si showFilters es verdadero)
            if (showFilters) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF110D1F), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text("MARCA ACTIVE", color = Color(0xFF8B88A5), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("• Logitech (Azul)", color = Color(0xFF00D2FF), fontSize = 12.sp)
                        Text("• Razer (Verde)", color = Color(0xFF00FF66), fontSize = 12.sp)
                        Text("• Redragon (Rojo)", color = Color(0xFFFF3366), fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Despliegue en filas y columnas imitando una cuadrícula (Grid) de productos
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductGridCard(
                    name = "G203 Prodigy", brand = "Logitech", price = "$120,000 COP",
                    imageRes = R.drawable.g203_negro, brandColor = Color(0xFF00D2FF),
                    isSelected = false, onClick = onNavigateDetail
                )
                ProductGridCard(
                    name = "Viper V3 Pro", brand = "Razer", price = "$320,000 COP",
                    imageRes = R.drawable.viper_v3, brandColor = Color(0xFF00FF66),
                    isSelected = false, onClick = onNavigateDetail
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductGridCard(
                    name = "G502 Hero", brand = "Logitech", price = "$249,900 COP",
                    imageRes = R.drawable.g502_hero, brandColor = Color(0xFF00D2FF),
                    isSelected = false, onClick = onNavigateDetail
                )
                ProductGridCard(
                    name = "Cobra Chroma M711", brand = "Redragon", price = "$249,900 COP",
                    imageRes = R.drawable.cobra_m711, brandColor = Color(0xFFFF3366),
                    isSelected = true, onClick = onNavigateDetail
                )
            }
        }
    }
}

/**
 * Componente reutilizable para las tarjetas de la cuadrícula de productos.
 */
@Composable
fun RowScope.ProductGridCard(name: String, brand: String, price: String, imageRes: Int, brandColor: Color, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) Color(0xFF7C4DFF) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .background(Color(0xFF130F22), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("...", color = Color(0xFF3E3A59), fontSize = 16.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
        Text(brand, color = brandColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(price, color = Color(0xFF8B88A5), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

// ==========================================
// VISTA 3: DETALLE DEL PRODUCTO
// ==========================================

/**
 * Vista detallada del producto seleccionado.
 * Permite conmutar dinámicamente las imágenes locales del mouse según la selección de color del usuario.
 */
@Composable
fun DetailView(onBack: () -> Unit, onGoToCart: () -> Unit) {
    // Estado dinámico que guarda y conmuta el color de presentación del mouse
    var selectedColor by remember { mutableStateOf("Negro") }

    // Mapeo dinámico de imágenes: dependiendo del estado, se cambia el recurso drawable en pantalla
    val imageToDisplay = when (selectedColor) {
        "Blanco" -> R.drawable.g203_blanco
        "Azul"   -> R.drawable.g203_azul
        else     -> R.drawable.g203_negro
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(text = "⬅ Volver al catálogo", color = Color(0xFF635F80), modifier = Modifier.clickable { onBack() }, fontSize = 14.sp)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Despierta tu precisión\nCon\nG203 Prodigy", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
            Text(text = "Con una velocidad de transmisión de 1 ms, el G203 es 8 veces más rápido que el mouse estándar...", color = Color(0xFF8B88A5), fontSize = 13.sp)
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("$120,000 COP", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)

            // Selector interactivo de nodos de color (Cambian el estado selectedColor al recibir clics)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ColorDotNode(Color(0xFF1A1A1A), active = selectedColor == "Negro") { selectedColor = "Negro" }
                ColorDotNode(Color.White, active = selectedColor == "Blanco") { selectedColor = "Blanco" }
                ColorDotNode(Color(0xFF00D2FF), active = selectedColor == "Azul") { selectedColor = "Azul" }
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(180.dp).background(Color(0xFF130F22), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = imageToDisplay),
                    contentDescription = "Logitech G203",
                    modifier = Modifier.size(130.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Modelo: $selectedColor", color = Color.White, fontSize = 13.sp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onGoToCart, modifier = Modifier.weight(1.5f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)), shape = RoundedCornerShape(10.dp)
            ) { Text("Añadir al carrito", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }

            Box(modifier = Modifier.size(48.dp).background(Color(0xFF1D1933), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) { Text("♡", color = Color.White, fontSize = 18.sp) }
            Box(modifier = Modifier.background(Color(0xFF0B241B), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 6.dp)) { Text("✓ En stock", color = Color(0xFF00FF66), fontSize = 11.sp, fontWeight = FontWeight.Medium) }
        }

        HorizontalDivider(color = Color(0xFF1F1A36), thickness = 1.dp)

        // Sección informativa de especificaciones del dispositivo
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "Especificaciones", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SpecCard(title = "SENSOR", value = "HERO", desc = "Óptico de alta precisión")
                SpecCard(title = "DPI", value = "200 – 8,000", desc = "Ajustable en 5 niveles")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SpecCard(title = "BOTONES", value = "6", desc = "Programables con G HUB")
                SpecCard(title = "CONEXIÓN", value = "USB", desc = "Cable no trenzado 2.1m")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SpecCard(title = "RGB", value = "LIGHTSYNC", desc = "16.8M colores")
                SpecCard(title = "PESO", value = "85g", desc = "Diseño ultraligero")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "También te puede interesar", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RecommendationRowItem("Cobra Pro", "Razer", "$450,000 COP", Color(0xFF00FF66), R.drawable.razer_cobra)
                RecommendationRowItem("G502 Hero", "Logitech", "$249,900 COP", Color(0xFF00D2FF), R.drawable.g502_hero)
            }
        }
    }
}

@Composable
fun RowScope.SpecCard(title: String, value: String, desc: String) {
    Column(modifier = Modifier.weight(1f).background(Color(0xFF130F22), RoundedCornerShape(12.dp)).padding(14.dp)) {
        Text(title, color = Color(0xFF535070), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(desc, color = Color(0xFF8B88A5), fontSize = 11.sp)
    }
}

@Composable
fun RecommendationRowItem(name: String, brand: String, price: String, brandColor: Color, imageRes: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF130F22), RoundedCornerShape(14.dp)).padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(brand, color = brandColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(price, color = Color(0xFF8B88A5), fontSize = 12.sp)
        }
        Image(painter = painterResource(id = imageRes), contentDescription = name, modifier = Modifier.size(50.dp), contentScale = ContentScale.Fit)
    }
}

// ==========================================
// VISTA 4: CARRITO DE COMPRAS
// ==========================================

/**
 * Interfaz de Carrito de Compras.
 * Realiza cálculos matemáticos aritméticos simples para conmutar y actualizar el total a pagar
 * multiplicando de forma directa el precio unitario estático por la cantidad de unidades.
 */
@Composable
fun CartView(onBack: () -> Unit, onFinish: () -> Unit) {
    // Variable de estado reactiva que rastrea la cantidad de ítems añadidos
    var quantity by remember { mutableStateOf(1) }

    // Operación matemática en tiempo real ligada al estado del contador
    val totalAmount = 120000 * quantity

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("⬅ Seguir comprando", color = Color(0xFF635F80), modifier = Modifier.clickable { onBack() })
            Spacer(modifier = Modifier.height(16.dp))
            Text("Shopping Cart", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF130F22), RoundedCornerShape(16.dp)).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.g203_negro),
                    contentDescription = "G203",
                    modifier = Modifier.size(60.dp),
                    contentScale = ContentScale.Fit
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text("Logitech G203 Prodigy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Color: Azul • In stock", color = Color(0xFF8B88A5), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$120,000 COP", color = Color.White, fontSize = 14.sp)
                }

                // Controladores de cantidad: Conmutan sumando o restando al presionar los recuadros
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(28.dp).background(Color(0xFF7C4DFF), RoundedCornerShape(6.dp)).clickable { if (quantity > 1) quantity-- }, contentAlignment = Alignment.Center) { Text("-", color = Color.White) }
                    Text("$quantity", color = Color.White, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.size(28.dp).background(Color(0xFF7C4DFF), RoundedCornerShape(6.dp)).clickable { quantity++ }, contentAlignment = Alignment.Center) { Text("+", color = Color.White) }
                }
            }
        }

        // Bloque inferior: Despliega el total calculado y procesa el Checkout
        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF130F22), RoundedCornerShape(16.dp)).padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Total", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text("$$totalAmount COP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)), shape = RoundedCornerShape(10.dp)) {
                Text("Checkout", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Círculo indicador de color.
 * Cambia su grosor de borde exterior dependiendo de si su estado está activo.
 */
@Composable
fun ColorDotNode(color: Color, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .size(26.dp)
            .background(color, CircleShape)
            .border(width = if (active) 2.dp else 1.dp, color = if (active) Color(0xFF7C4DFF) else Color(0xFF3E3A59), shape = CircleShape)
            .clickable { onClick() }
    )
}