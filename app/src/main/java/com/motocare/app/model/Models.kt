package com.motocare.app.model

import androidx.compose.ui.graphics.ImageBitmap
import java.util.Locale
import java.util.UUID

object ServiceCategories {
    val ALL = listOf(
        "Oli & Pelumas",
        "Mesin & Tune Up",
        "Rem & Kaki-kaki",
        "Kelistrikan & Aki",
        "Transmisi & V-Belt/Rantai",
        "Pendingin & AC",
        "Pajak & STNK",
        "Lainnya"
    )
}

data class UserAccount(
    val name: String,
    val email: String,
    val phone: String,
    val password: String
)

data class Vehicle(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val plat: String,
    val km: String,
    val isMotor: Boolean,
    val year: String,
    val status: String = "Dalam Kondisi Baik",
    val lastServiceDate: String = "12 Jan 2025",
    val nextServiceDate: String = "12 Jul 2025",
    val taxDueDate: String = "15 Nov 2025",
    val taxStatus: String = "Pajak STNK Aktif"
)

data class HistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val vehicleId: String = "",
    val title: String,
    val date: String,
    val odometer: String,
    val biayaJasa: Long = 0L,         // Biaya Jasa Mekanik / Bengkel
    val biayaPart: Long = 0L,         // Biaya Suku Cadang & Oli
    val biayaAdmin: Long = 0L,        // Biaya Administrasi (Opsional)
    val category: String = "Servis",
    val provider: String = "Bengkel Resmi", // Nama Bengkel / Penyedia Jasa
    val description: String = "",     // Catatan / Deskripsi Perawatan
    val photoBitmap: ImageBitmap? = null, // Foto Asli dari Kamera/Galeri
    val photoUriString: String? = null,
    val hasProofPhoto: Boolean = true,
    val proofPhotoNote: String = "Foto Nota & Bukti Servis Terlampir"
) {
    val totalBiaya: Long
        get() = if (biayaJasa == 0L && biayaPart == 0L && biayaAdmin == 0L) 85000L else (biayaJasa + biayaPart + biayaAdmin)

    val biayaFormatted: String
        get() = "Rp ${String.format(Locale.GERMAN, "%,d", totalBiaya)}"
    val biayaJasaFormatted: String
        get() = "Rp ${String.format(Locale.GERMAN, "%,d", biayaJasa)}"
    val biayaPartFormatted: String
        get() = "Rp ${String.format(Locale.GERMAN, "%,d", biayaPart)}"
    val biayaAdminFormatted: String
        get() = "Rp ${String.format(Locale.GERMAN, "%,d", biayaAdmin)}"
}

data class ReminderItem(
    val id: String = UUID.randomUUID().toString(),
    val vehicleId: String = "",
    val title: String,
    val dateText: String,
    val daysRemainingText: String,
    val category: String = "Oli & Pelumas",
    val isCompleted: Boolean = false
)

data class UserProfile(
    val name: String = "Budi Santoso",
    val email: String = "budi@email.com",
    val phone: String = "0812-3456-7890",
    val avatarIndex: Int = 0,
    val isLoggedIn: Boolean = false,
    val isNotificationEnabled: Boolean = true
)
