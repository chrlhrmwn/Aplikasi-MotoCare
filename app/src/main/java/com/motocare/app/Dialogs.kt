package com.motocare.app

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motocare.app.model.ServiceCategories
import java.util.Locale

val AvatarIcons = listOf(
    Icons.Filled.Person to Color(0xFF2196F3),
    Icons.Filled.DirectionsCar to Color(0xFFFF8A00),
    Icons.Filled.TwoWheeler to Color(0xFF4CAF50),
    Icons.Filled.Build to Color(0xFF9C27B0),
    Icons.Filled.Face to Color(0xFFE91E63)
)

@Composable
fun TambahRiwayatDialog(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        date: String,
        odometer: String,
        biayaJasa: Long,
        biayaPart: Long,
        biayaAdmin: Long,
        category: String,
        provider: String,
        description: String,
        photoBitmap: ImageBitmap?,
        hasProofPhoto: Boolean,
        proofPhotoNote: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var odometer by remember { mutableStateOf("") }
    var biayaJasaText by remember { mutableStateOf("") }
    var biayaPartText by remember { mutableStateOf("") }
    var biayaAdminText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ServiceCategories.ALL[0]) }
    var description by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf(false) }

    var attachPhoto by remember { mutableStateOf(true) }
    var photoNote by remember { mutableStateOf("Foto Nota & Kwitansi Servis.jpg") }
    var capturedBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    // Launcher Kamera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap.asImageBitmap()
            attachPhoto = true
            photoNote = "Foto_Kamera_Nota_Servis.jpg"
        }
    }

    val jasaVal = biayaJasaText.toLongOrNull() ?: 0L
    val partVal = biayaPartText.toLongOrNull() ?: 0L
    val adminVal = biayaAdminText.toLongOrNull() ?: 0L
    val totalBiayaVal = jasaVal + partVal + adminVal

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        date,
                        odometer,
                        jasaVal,
                        partVal,
                        adminVal,
                        category,
                        provider,
                        description,
                        capturedBitmap,
                        attachPhoto,
                        if (attachPhoto) photoNote else ""
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Riwayat Perawatan", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Batal", color = Navy)
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tambah Catatan Perawatan", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = Color.Gray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Jenis / Nama Perawatan") },
                    placeholder = { Text("Contoh: Ganti Oli Mesin & Busi") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = provider,
                    onValueChange = { provider = it },
                    label = { Text("Nama Bengkel / Penyedia Jasa") },
                    placeholder = { Text("Contoh: Bengkel AHASS Motor") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Tanggal") },
                        placeholder = { Text("12 Des 2026") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = odometer,
                        onValueChange = { odometer = it },
                        label = { Text("Odometer (KM)") },
                        placeholder = { Text("12.500") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Kategori Perawatan", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.Gray, RoundedCornerShape(10.dp))
                        .clickable { expandedCategory = true }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(category, fontWeight = FontWeight.Medium)
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        ServiceCategories.ALL.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }

                // Rincian Biaya Transparan
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BgLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Rincian Biaya Perawatan:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Navy)
                        OutlinedTextField(
                            value = biayaJasaText,
                            onValueChange = { biayaJasaText = it },
                            label = { Text("Biaya Jasa Mekanik / Servis (Rp)") },
                            placeholder = { Text("Contoh: 15000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = biayaPartText,
                            onValueChange = { biayaPartText = it },
                            label = { Text("Biaya Suku Cadang & Oli (Rp)") },
                            placeholder = { Text("Contoh: 65000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = biayaAdminText,
                            onValueChange = { biayaAdminText = it },
                            label = { Text("Biaya Administrasi (Opsional) (Rp)") },
                            placeholder = { Text("Contoh: 5000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Divider()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Biaya Perawatan:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Rp ${String.format(Locale.GERMAN, "%,d", totalBiayaVal)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Orange)
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi / Catatan Perawatan") },
                    placeholder = { Text("Contoh: Penggantian oli mesin & filter oli baru.") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Dokumentasi Foto Bukti / Nota
                Text("Bukti Dokumentasi (Foto Nota / Komponen)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Navy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Buka Kamera", fontSize = 11.sp)
                    }
                }

                if (capturedBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, GreenBadge, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = capturedBitmap!!,
                            contentDescription = "Hasil Foto Kamera",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .background(GreenBadge, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("✓ Foto Nota Kamera Terlampir", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = photoNote,
                        onValueChange = { photoNote = it },
                        label = { Text("Nama/Catatan Berkas Nota") },
                        leadingIcon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = Orange) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun TambahPengingatDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, dateText: String, daysRemainingText: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    var daysRemainingText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ServiceCategories.ALL[0]) }
    var expandedCategory by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSave(title, dateText, daysRemainingText, category)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Pengingat", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Batal", color = Navy)
            }
        },
        title = {
            Text("Tambah Pengingat Perawatan", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Pengingat") },
                    placeholder = { Text("Contoh: Cek V-Belt / Pajak STNK") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Tanggal Target") },
                    placeholder = { Text("Contoh: 10 Ags 2025") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = daysRemainingText,
                    onValueChange = { daysRemainingText = it },
                    label = { Text("Estimasi Waktu") },
                    placeholder = { Text("Contoh: dalam 60 hari") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kategori Perawatan", fontSize = 12.sp, color = Color.Gray)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.Gray, RoundedCornerShape(10.dp))
                        .clickable { expandedCategory = true }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(category, fontWeight = FontWeight.Medium)
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        ServiceCategories.ALL.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    initialAvatarIndex: Int,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, phone: String, avatarIndex: Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf(initialPhone) }
    var selectedAvatar by remember { mutableStateOf(initialAvatarIndex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onSave(name, email, phone, selectedAvatar) },
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Perubahan", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Batal", color = Navy)
            }
        },
        title = {
            Text("Edit Profil & Foto", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pilih Avatar Foto Profil:", fontSize = 12.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AvatarIcons.forEachIndexed { index, (icon, color) ->
                        val isSelected = selectedAvatar == index
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Orange else color.copy(alpha = 0.2f))
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) Orange else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedAvatar = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else color,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor HP") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}
