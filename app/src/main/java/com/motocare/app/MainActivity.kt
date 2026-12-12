package com.motocare.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.motocare.app.model.HistoryItem
import com.motocare.app.model.ReminderItem
import com.motocare.app.model.ServiceCategories
import com.motocare.app.model.Vehicle
import com.motocare.app.viewmodel.MotoCareViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MotoCareApp() }
    }
}

@Composable
fun MotoCareApp(viewModel: MotoCareViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in listOf("beranda", "kendaraan", "riwayat", "pengingat", "laporan", "profil")

    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Orange, background = BgLight)) {
        Scaffold(
            containerColor = BgLight,
            bottomBar = { if (showBottomBar) MotoBottomBar(navController, currentRoute) }
        ) { padding ->
            NavHost(navController = navController, startDestination = "splash", modifier = Modifier.padding(padding)) {
                composable("splash") { SplashScreen(onStart = { navController.navigate("login") }) }
                composable("login") { LoginScreen(navController, viewModel) }
                composable("register") { RegisterScreen(navController, viewModel) }
                composable("beranda") { BerandaScreen(navController, viewModel) }
                composable("kendaraan") { KendaraanScreen(navController, viewModel) }
                composable("tambah") { TambahKendaraanScreen(navController, viewModel) }
                composable("riwayat") { RiwayatScreen(viewModel) }
                composable("pengingat") { PengingatScreen(navController, viewModel) }
                composable("laporan") { LaporanScreen(navController, viewModel) }
                composable("profil") { ProfilScreen(navController, viewModel) }
            }
        }
    }
}

// ============ BOTTOM NAV ============
@Composable
fun MotoBottomBar(navController: NavHostController, currentRoute: String?) {
    val items = listOf(
        Triple("beranda", "Beranda", Icons.Filled.Home),
        Triple("kendaraan", "Kendaraan", Icons.Filled.DirectionsCar),
        Triple("riwayat", "Riwayat", Icons.Filled.Description),
        Triple("pengingat", "Pengingat", Icons.Filled.Notifications),
        Triple("profil", "Profil", Icons.Filled.Person)
    )
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route || (route == "riwayat" && currentRoute == "laporan")
            NavigationBarItem(
                selected = selected,
                onClick = { if (currentRoute != route) navController.navigate(route) { popUpTo("beranda") { saveState = true }; launchSingleTop = true } },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = Orange, selectedTextColor = Orange, unselectedIconColor = TextGrey, unselectedTextColor = TextGrey, indicatorColor = Color.Transparent)
            )
        }
    }
}

// ============ 1. SPLASH / ONBOARDING ============
@Composable
fun SplashScreen(onStart: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(NavyDark, Navy, Color(0xFF0E3A66))))) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(24.dp))
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = Color.White, modifier = Modifier.size(110.dp))
                Icon(Icons.Filled.Settings, contentDescription = null, tint = Orange, modifier = Modifier.size(78.dp).offset(x = 42.dp, y = 18.dp))
            }
            Row {
                Text("Moto", color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.ExtraBold)
                Text("Care", color = Orange, fontSize = 46.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("Manajemen & Perawatan\nKendaraan Motor & Mobil", color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center, lineHeight = 24.sp, modifier = Modifier.padding(top = 10.dp))
            Spacer(modifier = Modifier.height(28.dp))
            VehiclePhotoPlaceholder(isMotor = false, height = 170.dp, label = "MotoCare • Aplikasi Pemeliharaan Kendaraan Amandemen")
            Spacer(modifier = Modifier.height(18.dp))
            Text("“Rawat Kendaraan,\nPerjalanan Lebih Aman”", color = Color.White, fontSize = 16.sp, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center, lineHeight = 22.sp)
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange)) {
                Text("Mulai Sekarang  →", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============ 1B. LOGIN SCREEN ============
@Composable
fun LoginScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(BgLight)) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(30.dp))
            Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(Navy), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = Orange, modifier = Modifier.size(46.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Masuk Akun MotoCare", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text("Gunakan akun terdaftar untuk keamanan data Anda", fontSize = 13.sp, color = TextGrey, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(28.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Terdaftar") },
                placeholder = { Text("Contoh: budi@email.com") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Kata Sandi") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Mohon isi Email & Kata Sandi", Toast.LENGTH_SHORT).show()
                    } else {
                        val result = viewModel.authenticateUser(email, password)
                        result.onSuccess {
                            Toast.makeText(context, "Login Berhasil! Selamat Datang, ${it.name}", Toast.LENGTH_SHORT).show()
                            nav.navigate("beranda") { popUpTo("login") { inclusive = true } }
                        }.onFailure { ex ->
                            Toast.makeText(context, ex.message ?: "Login gagal", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text("Masuk Sekarang", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { nav.navigate("register") },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, Navy)
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = Navy, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Daftar Akun Baru", color = Navy, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))
            // Hint Card Akun Demo
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BlueBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("💡 Akun Demo Terdaftar:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Navy)
                    Text("Email: budi@email.com", fontSize = 12.sp, color = TextDark)
                    Text("Kata Sandi: 123456", fontSize = 12.sp, color = TextDark)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Text("Proteksi Keamanan Data Terenkripsi © MotoCare", fontSize = 11.sp, color = TextGrey)
        }
    }
}

// ============ 1C. REGISTER SCREEN ============
@Composable
fun RegisterScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(BgLight)) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Pendaftaran Akun Baru", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text("Lengkapi data Anda untuk mendaftar secara aman", fontSize = 13.sp, color = TextGrey, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Lengkap") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Aktif") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Nomor HP / WhatsApp") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Buat Kata Sandi") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if (nama.isBlank() || email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Mohon lengkapi seluruh data pendaftaran", Toast.LENGTH_SHORT).show()
                    } else {
                        val result = viewModel.registerUser(nama, email, phone, password)
                        result.onSuccess {
                            Toast.makeText(context, "Pendaftaran Berhasil! Selamat Datang, $nama", Toast.LENGTH_SHORT).show()
                            nav.navigate("beranda") { popUpTo("register") { inclusive = true } }
                        }.onFailure { ex ->
                            Toast.makeText(context, ex.message ?: "Pendaftaran gagal", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text("Daftar Sekarang", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sudah punya akun terdaftar?", fontSize = 13.sp, color = TextGrey)
                TextButton(onClick = { nav.popBackStack() }) {
                    Text("Masuk", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Orange)
                }
            }
        }
    }
}

@Composable
fun VehiclePhotoPlaceholder(isMotor: Boolean, height: androidx.compose.ui.unit.Dp, label: String) {
    Box(modifier = Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF2A4A6B), Color(0xFF1A2F4A)))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(if (isMotor) Icons.Filled.TwoWheeler else Icons.Filled.DirectionsCar, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(72.dp))
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// ============ 2. BERANDA ============
@Composable
fun BerandaScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    val activeVehicle = viewModel.selectedVehicle
    val reminders by viewModel.reminders.collectAsState()
    val totalExpense = viewModel.getTotalExpenses()
    val closestReminder = reminders.firstOrNull { !it.isCompleted }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Beranda", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Pemantauan Kondisi & Servis Kendaraan", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                }
                Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp).clickable { nav.navigate("pengingat") })
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                if (activeVehicle != null) {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = LightBlueCard), modifier = Modifier.fillMaxWidth().clickable { nav.navigate("kendaraan") }) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(activeVehicle.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                    Text(activeVehicle.plat, fontSize = 15.sp, color = TextDark)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(modifier = Modifier.background(GreenBadge, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                                        Text("✓  ${activeVehicle.status}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                                Icon(if (activeVehicle.isMotor) Icons.Filled.TwoWheeler else Icons.Filled.DirectionsCar, contentDescription = null, tint = Navy, modifier = Modifier.size(90.dp))
                            }
                        }
                    }
                } else {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().clickable { nav.navigate("tambah") }) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = Orange, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Belum Ada Kendaraan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Klik untuk menambah kendaraan pertama Anda", fontSize = 12.sp, color = TextGrey)
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallInfoCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Build,
                        iconColor = Color(0xFF2196F3),
                        iconBg = Color(0xFFE0F0FF),
                        title = "Servis Terakhir",
                        value = activeVehicle?.lastServiceDate ?: "-",
                        sub = activeVehicle?.km ?: ""
                    )
                    SmallInfoCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.CalendarMonth,
                        iconColor = Color(0xFFE53935),
                        iconBg = Color(0xFFFFE8E8),
                        title = "Servis Berikutnya",
                        value = activeVehicle?.nextServiceDate ?: "-",
                        sub = "(jadwal rutin)"
                    )
                }
            }

            // Status Pajak STNK
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(GreenBg), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = GreenBadge)
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("Pajak & STNK Kendaraan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Jatuh Tempo: ${activeVehicle?.taxDueDate ?: "-"}", fontSize = 12.sp, color = TextGrey)
                            Text(activeVehicle?.taxStatus ?: "Pajak Terjadwal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GreenBadge)
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().clickable { nav.navigate("laporan") }) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Total Biaya Perawatan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextGrey)
                            Text("Rp ${String.format("%,d", totalExpense).replace(',', '.')}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                        }
                        MiniBarChart(values = listOf(20f, 35f, 28f, 50f, 75f, 90f))
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().clickable { nav.navigate("pengingat") }) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Pengingat Terdekat", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Lihat Semua", fontSize = 12.sp, color = Orange, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (closestReminder != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFFFE8D6)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.OilBarrel, contentDescription = null, tint = Orange)
                                }
                                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(closestReminder.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${closestReminder.dateText} (${closestReminder.daysRemainingText})", color = TextGrey, fontSize = 12.sp)
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextGrey)
                            }
                        } else {
                            Text("Semua pengingat telah selesai ✓", fontSize = 13.sp, color = GreenBadge, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmallInfoCard(modifier: Modifier, icon: ImageVector, iconColor: Color, iconBg: Color, title: String, value: String, sub: String) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(iconBg), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, color = TextGrey)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            if (sub.isNotEmpty()) Text(sub, fontSize = 11.sp, color = TextGrey)
        }
    }
}

@Composable
fun MiniBarChart(values: List<Float>) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.height(44.dp)) {
        values.forEach { v ->
            Box(modifier = Modifier.width(8.dp).height((v * 0.5f).dp).clip(RoundedCornerShape(2.dp)).background(BlueLight))
        }
    }
}

// ============ 3. KENDARAAN ============
@Composable
fun KendaraanScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    val vehicles by viewModel.vehicles.collectAsState()
    val selectedId by viewModel.selectedVehicleId.collectAsState()
    var vehicleToDelete by remember { mutableStateOf<Vehicle?>(null) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Daftar Kendaraan Saya", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { nav.navigate("tambah") }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Kendaraan", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
        if (vehicles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = TextGrey, modifier = Modifier.size(64.dp))
                    Text("Belum ada kendaraan terdaftar", color = TextGrey, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { nav.navigate("tambah") }, colors = ButtonDefaults.buttonColors(containerColor = Orange)) {
                        Text("Tambah Sekarang", color = Color.White)
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(vehicles, key = { it.id }) { v ->
                    val isSelected = v.id == selectedId
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) LightBlueCard else Color.White),
                        border = if (isSelected) BorderStroke(2.dp, Navy) else null,
                        modifier = Modifier.fillMaxWidth().clickable { viewModel.selectVehicle(v.id) }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).background(BgLight), contentAlignment = Alignment.Center) {
                                Icon(if (v.isMotor) Icons.Filled.TwoWheeler else Icons.Filled.DirectionsCar, contentDescription = null, tint = Navy, modifier = Modifier.size(48.dp))
                            }
                            Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(v.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("(Utama)", fontSize = 11.sp, color = Navy, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(v.plat, fontSize = 13.sp, color = TextGrey)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = YellowIcon, modifier = Modifier.size(14.dp))
                                    Text(v.km, fontSize = 13.sp, color = TextDark, modifier = Modifier.padding(start = 4.dp))
                                }
                            }
                            IconButton(onClick = { vehicleToDelete = v }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = Color.Red.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }

    vehicleToDelete?.let { v ->
        AlertDialog(
            onDismissRequest = { vehicleToDelete = null },
            title = { Text("Hapus Kendaraan?") },
            text = { Text("Apakah Anda yakin ingin menghapus '${v.name}' (${v.plat})?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteVehicle(v.id)
                    vehicleToDelete = null
                    Toast.makeText(context, "Kendaraan berhasil dihapus", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Hapus", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { vehicleToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

// ============ 4. TAMBAH KENDARAAN ============
@Composable
fun TambahKendaraanScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    var nama by remember { mutableStateOf("") }
    var plat by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("Motor") }
    var tahun by remember { mutableStateOf("") }
    var km by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                }
                Text("Tambah Kendaraan Baru", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            }
        }
        LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp)).background(BgLight), contentAlignment = Alignment.Center) {
                    Icon(if (jenis == "Motor") Icons.Filled.TwoWheeler else Icons.Filled.DirectionsCar, contentDescription = null, tint = Navy, modifier = Modifier.size(90.dp))
                }
            }
            item { FieldLabel("Nama Kendaraan"); OutlinedTextField(value = nama, onValueChange = { nama = it }, placeholder = { Text("Contoh: Honda Beat 2022") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) }
            item { FieldLabel("Plat Nomor"); OutlinedTextField(value = plat, onValueChange = { plat = it }, placeholder = { Text("Contoh: B 1234 XYZ") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) }
            item {
                FieldLabel("Jenis Kendaraan")
                Box(modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFB0B0B0), RoundedCornerShape(10.dp)).clickable { expanded = true }.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(jenis); Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Motor") }, onClick = { jenis = "Motor"; expanded = false })
                        DropdownMenuItem(text = { Text("Mobil") }, onClick = { jenis = "Mobil"; expanded = false })
                    }
                }
            }
            item { FieldLabel("Tahun Produksi"); OutlinedTextField(value = tahun, onValueChange = { tahun = it }, placeholder = { Text("Contoh: 2022") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) }
            item { FieldLabel("Odometer Saat Ini (KM)"); OutlinedTextField(value = km, onValueChange = { km = it }, placeholder = { Text("Contoh: 12500") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) }
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (nama.isBlank() || plat.isBlank()) {
                            Toast.makeText(context, "Mohon isi Nama Kendaraan & Plat Nomor", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.addVehicle(nama, plat, jenis == "Motor", tahun, km)
                            Toast.makeText(context, "Kendaraan '$nama' Berhasil Ditambahkan!", Toast.LENGTH_SHORT).show()
                            nav.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange)
                ) {
                    Text("Simpan Kendaraan", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable fun FieldLabel(t: String) { Text(t, fontSize = 13.sp, color = TextDark, modifier = Modifier.padding(bottom = 4.dp)) }

fun getCategoryIconAndColor(category: String): Triple<ImageVector, Color, Color> {
    return when {
        category.contains("Oli", ignoreCase = true) -> Triple(Icons.Filled.OilBarrel, Color(0xFFFFE8D6), Orange)
        category.contains("Mesin", ignoreCase = true) -> Triple(Icons.Filled.Build, Color(0xFFE0F0FF), Color(0xFF2196F3))
        category.contains("Rem", ignoreCase = true) -> Triple(Icons.Filled.DirectionsCar, Color(0xFFFFE8E8), Color(0xFFE53935))
        category.contains("Kelistrikan", ignoreCase = true) -> Triple(Icons.Filled.Bolt, Color(0xFFFFF8E1), YellowIcon)
        category.contains("Transmisi", ignoreCase = true) -> Triple(Icons.Filled.Settings, Color(0xFFF3E5F5), Color(0xFF9C27B0))
        category.contains("Pendingin", ignoreCase = true) -> Triple(Icons.Filled.AcUnit, Color(0xFFE0F7FA), Color(0xFF00ACC1))
        category.contains("Pajak", ignoreCase = true) -> Triple(Icons.Filled.Description, Color(0xFFE8F8EE), GreenBadge)
        else -> Triple(Icons.Filled.MoreHoriz, Color(0xFFECEFF1), TextGrey)
    }
}

// ============ 5. RIWAYAT SERVIS & BUKTI FOTO DOKUMENTASI ============
@Composable
fun RiwayatScreen(viewModel: MotoCareViewModel) {
    val activeVehicle = viewModel.selectedVehicle
    val historyList by viewModel.history.collectAsState()
    var selectedCategory by remember { mutableStateOf("Semua") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProofHistory by remember { mutableStateOf<HistoryItem?>(null) }
    val categories = remember { listOf("Semua") + ServiceCategories.ALL }

    val filteredList = remember(historyList, selectedCategory) {
        if (selectedCategory == "Semua") historyList else historyList.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Riwayat Servis & Dokumentasi", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    if (activeVehicle != null) {
                        Text("${activeVehicle.name} • ${activeVehicle.plat}", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Riwayat", tint = Color.White)
                }
            }
        }

        LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Orange,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = TextDark
                    )
                )
            }
        }

        if (filteredList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada catatan riwayat untuk kategori ini", color = TextGrey, fontSize = 14.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredList, key = { it.id }) { h ->
                    val (icon, bg, color) = getCategoryIconAndColor(h.category)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth().clickable { selectedProofHistory = h }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            // Left Photo Thumbnail or Icon
                            if (h.photoBitmap != null) {
                                Image(
                                    bitmap = h.photoBitmap,
                                    contentDescription = "Thumbnail Nota",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Box(modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)).background(bg), contentAlignment = Alignment.Center) {
                                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
                                }
                            }

                            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(h.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${h.date} • ${h.odometer}", fontSize = 12.sp, color = TextGrey)
                                Text(h.provider, fontSize = 11.sp, color = Navy, fontWeight = FontWeight.Medium)
                                Text("Total: ${h.biayaFormatted}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Orange)

                                if (h.hasProofPhoto) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = GreenBadge, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Ada Foto Bukti Nota 📷", fontSize = 11.sp, color = GreenBadge, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            IconButton(onClick = { viewModel.deleteHistory(h.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = Color.Red.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        TambahRiwayatDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, date, odometer, biayaJasa, biayaPart, biayaAdmin, category, provider, description, photoBitmap, hasProofPhoto, proofPhotoNote ->
                viewModel.addHistory("", title, date, odometer, biayaJasa, biayaPart, biayaAdmin, category, provider, description, photoBitmap, hasProofPhoto, proofPhotoNote)
                showAddDialog = false
            }
        )
    }

    // Modal Detail Item & Foto Dokumentasi Sesuai Gambar Mockup User
    selectedProofHistory?.let { h ->
        AlertDialog(
            onDismissRequest = { selectedProofHistory = null },
            title = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("DETAIL RIWAYAT SERVIS", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Navy)
                    Box(modifier = Modifier.background(GreenBg, RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("Selesai ✓", color = GreenBadge, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header Vehicle Info
                    Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = LightBlueCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(activeVehicle?.name ?: "Honda Beat", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Navy)
                            Text("${activeVehicle?.plat ?: "B 1234 XYZ"} • Tahun ${activeVehicle?.year ?: "2022"}", fontSize = 12.sp, color = TextDark)
                        }
                    }

                    // Properties
                    DetailRowLabel("Jenis Servis", h.title)
                    DetailRowLabel("Tanggal", h.date)
                    DetailRowLabel("Kilometer", h.odometer)
                    DetailRowLabel("Bengkel / Provider", h.provider)
                    if (h.description.isNotEmpty()) DetailRowLabel("Catatan Perawatan", h.description)

                    Divider()

                    // Rincian Biaya Servis (Table)
                    Text("RINCIAN BIAYA PERAWATAN", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Navy)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Biaya Jasa Mekanik", fontSize = 12.sp, color = TextGrey)
                        Text(h.biayaJasaFormatted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Biaya Suku Cadang & Oli", fontSize = 12.sp, color = TextGrey)
                        Text(h.biayaPartFormatted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    if (h.biayaAdmin > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Biaya Administrasi (Opsional)", fontSize = 12.sp, color = TextGrey)
                            Text(h.biayaAdminFormatted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("TOTAL BIAYA:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Navy)
                        Text(h.biayaFormatted, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Orange)
                    }

                    Divider()

                    // RECEIPT PHOTOS (Foto Dokumentasi)
                    Text("BUKTI DOKUMENTASI NOTA & FOTO", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Navy)
                    if (h.photoBitmap != null) {
                        Image(
                            bitmap = h.photoBitmap,
                            contentDescription = "Foto Bukti Servis",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, GreenBadge, RoundedCornerShape(10.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF37474F), Color(0xFF263238)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(if (h.hasProofPhoto) h.proofPhotoNote else "Foto Nota Servis", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("✓ Dokumen Bukti Pembayaran Sah", color = GreenBadge, fontSize = 10.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedProofHistory = null }, colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
                    Text("Tutup", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun DetailRowLabel(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, fontSize = 11.sp, color = TextGrey)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
    }
}

// ============ 6. PENGINGAT ============
@Composable
fun PengingatScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    val reminders by viewModel.reminders.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = Color.White)
                    Text("Pengingat Servis", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Pengingat", tint = Color.White)
                }
            }
        }
        LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(reminders, key = { it.id }) { item ->
                val (icon, bg, color) = getCategoryIconAndColor(item.category)
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = item.isCompleted,
                            onCheckedChange = { viewModel.toggleReminder(item.id) },
                            colors = CheckboxDefaults.colors(checkedColor = GreenBadge)
                        )
                        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(bg), contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(
                                item.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (item.isCompleted) TextGrey else TextDark
                            )
                            Text("${item.dateText} (${item.daysRemainingText})", fontSize = 12.sp, color = TextGrey)
                            Text(item.category, fontSize = 11.sp, color = color)
                        }
                        IconButton(onClick = { viewModel.deleteReminder(item.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = Color.Red.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BlueBg), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = BlueLight, modifier = Modifier.size(36.dp))
                            Column(modifier = Modifier.padding(start = 10.dp)) {
                                Text("Pengaturan Notifikasi", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    if (profile.isNotificationEnabled) "Notifikasi otomatis aktif" else "Notifikasi dimatikan",
                                    fontSize = 12.sp,
                                    color = TextGrey
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.toggleNotifications(!profile.isNotificationEnabled) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (profile.isNotificationEnabled) GreenBadge else Orange)
                        ) {
                            Text(
                                if (profile.isNotificationEnabled) "Notifikasi Aktif ✓" else "Aktifkan Notifikasi",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        TambahPengingatDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, dateText, daysRemainingText, category ->
                viewModel.addReminder(title, dateText, daysRemainingText, category)
                showAddDialog = false
            }
        )
    }
}

// ============ 7. LAPORAN BIAYA PENGELUARAN ============
@Composable
fun LaporanScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    var showDetailDialog by remember { mutableStateOf(false) }
    val tabs = listOf("6 Bulan", "1 Tahun", "Semua")

    val totalExpense = viewModel.getTotalExpenses()
    val totalJasa = viewModel.getTotalJasaExpenses()
    val totalPart = viewModel.getTotalPartExpenses()
    val totalAdmin = viewModel.getTotalAdminExpenses()

    val bars = listOf(1.2f, 2.6f, 2.2f, 1.4f, 1.8f, 2.3f)
    val months = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun")

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                }
                Text("Laporan Biaya Perawatan", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            }
        }
        LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().background(BgLight, RoundedCornerShape(10.dp)).padding(4.dp)) {
                            tabs.forEachIndexed { i, t ->
                                Box(
                                    modifier = Modifier.weight(1f).background(if (selectedTab == i) Color.White else Color.Transparent, RoundedCornerShape(8.dp)).clickable { selectedTab = i }.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(t, fontSize = 13.sp, fontWeight = if (selectedTab == i) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                            Column(modifier = Modifier.padding(end = 8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Text("3JT", fontSize = 10.sp, color = TextGrey)
                                Text("2JT", fontSize = 10.sp, color = TextGrey)
                                Text("1JT", fontSize = 10.sp, color = TextGrey)
                                Text("0JT", fontSize = 10.sp, color = TextGrey)
                            }
                            Row(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                                bars.forEach { v ->
                                    Box(modifier = Modifier.width(28.dp).height((v / 3f * 120f).dp).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(BlueLight))
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(start = 28.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            months.forEach { Text(it, fontSize = 11.sp, color = TextGrey) }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Total Seluruh Pengeluaran", fontSize = 13.sp, color = TextGrey, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        Text("Rp ${String.format("%,d", totalExpense).replace(',', '.')}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Ringkasan Tipe Biaya (Jasa vs Part vs Admin)
                        BreakdownRow(Color(0xFF2196F3), "Biaya Jasa Mekanik", "Rp ${String.format("%,d", totalJasa).replace(',', '.')}")
                        BreakdownRow(Orange, "Biaya Suku Cadang & Oli", "Rp ${String.format("%,d", totalPart).replace(',', '.')}")
                        BreakdownRow(Color(0xFF9E9E9E), "Biaya Admin / Lainnya", "Rp ${String.format("%,d", totalAdmin).replace(',', '.')}")

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(onClick = { showDetailDialog = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                            Text("Lihat Rincian Selengkapnya", color = Navy)
                        }
                    }
                }
            }
        }
    }

    if (showDetailDialog) {
        AlertDialog(
            onDismissRequest = { showDetailDialog = false },
            title = { Text("Detail Laporan Pengeluaran", fontWeight = FontWeight.Bold, color = Navy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Rincian Biaya per Kategori Perawatan:")
                    Divider()
                    ServiceCategories.ALL.forEach { cat ->
                        val amount = viewModel.getCategoryExpenses(cat)
                        if (amount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text("Rp ${String.format("%,d", amount).replace(',', '.')}", fontSize = 13.sp)
                            }
                        }
                    }
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Keseluruhan:", fontWeight = FontWeight.Bold)
                        Text("Rp ${String.format("%,d", totalExpense).replace(',', '.')}", fontWeight = FontWeight.Bold, color = Orange)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showDetailDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
                    Text("Tutup", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun BreakdownRow(dot: Color, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dot))
            Text(label, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
        }
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// ============ 8. PROFIL ============
@Composable
fun ProfilScreen(nav: NavHostController, viewModel: MotoCareViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val avatarPair = AvatarIcons.getOrElse(profile.avatarIndex) { AvatarIcons[0] }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Profil Saya", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { showEditProfileDialog = true }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit Profil", tint = Color.White)
                }
            }
        }
        LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(avatarPair.second.copy(alpha = 0.2f))
                            .border(3.dp, avatarPair.second, CircleShape)
                            .clickable { showEditProfileDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(avatarPair.first, contentDescription = null, tint = avatarPair.second, modifier = Modifier.size(56.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Orange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(profile.name, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(profile.email, fontSize = 13.sp, color = TextGrey)
                    Text(profile.phone, fontSize = 12.sp, color = TextGrey)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.background(if (profile.isLoggedIn) GreenBg else Color(0xFFFFF3E0), RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                        Text(
                            if (profile.isLoggedIn) "✓ Akun Terverifikasi" else "Mode Tamu",
                            color = if (profile.isLoggedIn) GreenBadge else Orange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
            item { ProfileMenu(Icons.Filled.DirectionsCar, "Data Kendaraan Saya") { nav.navigate("kendaraan") } }
            item { ProfileMenu(Icons.Filled.Notifications, "Pengaturan Notifikasi") { nav.navigate("pengingat") } }
            item { ProfileMenu(Icons.Filled.Info, "Tentang MotoCare") { showAboutDialog = true } }
            item { ProfileMenu(Icons.Filled.Help, "Bantuan & Layanan CS") { showHelpDialog = true } }
            item {
                ProfileMenu(Icons.Filled.Logout, if (profile.isLoggedIn) "Keluar / Logout" else "Masuk Ke Akun") {
                    viewModel.logout()
                    Toast.makeText(context, "Berhasil Keluar", Toast.LENGTH_SHORT).show()
                    nav.navigate("login") { popUpTo(0) }
                }
            }
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(listOf(Navy, Color(0xFF1E4A7A)))), contentAlignment = Alignment.CenterStart) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(70.dp))
                        Column {
                            Text("MotoCare v1.0", color = Orange, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Selalu Bersama Dalam Perjalanan Anda", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            initialName = profile.name,
            initialEmail = profile.email,
            initialPhone = profile.phone,
            initialAvatarIndex = profile.avatarIndex,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, email, phone, avatarIndex ->
                viewModel.updateProfile(name, email, phone, avatarIndex)
                showEditProfileDialog = false
                Toast.makeText(context, "Profil & Foto Berhasil Diperbarui!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Tentang MotoCare", fontWeight = FontWeight.Bold, color = Navy) },
            text = {
                Text("MotoCare adalah aplikasi manajemen pemeliharaan kendaraan terlengkap untuk Motor & Mobil.\n\nMendukung pengingat otomatis untuk Oli & Pelumas, Tune Up Mesin, Rem & Kaki-kaki, Kelistrikan/Aki, Transmisi, Cooling System, dan Pajak STNK.\n\nVersi 1.0.0")
            },
            confirmButton = {
                Button(onClick = { showAboutDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
                    Text("Tutup", color = Color.White)
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Bantuan & Layanan CS", fontWeight = FontWeight.Bold, color = Navy) },
            text = {
                Text("Butuh bantuan seputar perawatan kendaraan Anda?\n\nHubungi Tim CS MotoCare:\nEmail: support@motocare.app\nWhatsApp: +62 812-3456-7890\nJam Operasional: 08:00 - 20:00 WIB")
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
                    Text("Tutup", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun ProfileMenu(icon: ImageVector, title: String, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = BlueLight, modifier = Modifier.size(24.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f).padding(start = 14.dp))
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextGrey)
        }
    }
}
