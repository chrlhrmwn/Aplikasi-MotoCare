package com.motocare.app.viewmodel

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import com.motocare.app.model.HistoryItem
import com.motocare.app.model.ReminderItem
import com.motocare.app.model.UserAccount
import com.motocare.app.model.UserProfile
import com.motocare.app.model.Vehicle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MotoCareViewModel : ViewModel() {

    private val registeredUsers = mutableListOf(
        UserAccount("Budi Santoso", "budi@email.com", "0812-3456-7890", "123456")
    )

    private val defaultVehicles = listOf(
        Vehicle(id = "v1", name = "Honda Beat 2022", plat = "B 1234 XYZ", km = "12.500 km", isMotor = true, year = "2022", taxDueDate = "15 Nov 2025", taxStatus = "Pajak STNK Aktif"),
        Vehicle(id = "v2", name = "Toyota Avanza 2019", plat = "B 9876 AA", km = "75.000 km", isMotor = false, year = "2019", taxDueDate = "20 Okt 2025", taxStatus = "Pajak STNK Aktif")
    )

    private val defaultHistory = listOf(
        HistoryItem(
            id = "h1",
            vehicleId = "v1",
            title = "Ganti Oli Mesin & Filter",
            date = "12 Des 2026",
            odometer = "12.500 km",
            biayaJasa = 15000,
            biayaPart = 65000,
            biayaAdmin = 5000,
            category = "Oli & Pelumas",
            provider = "Bengkel AHASS Motor Resmi",
            description = "Ganti Oli Shell Advance Ultra 10W-40 & penggantian ring baut pembuangan oli.",
            hasProofPhoto = true,
            proofPhotoNote = "Foto Nota Pembayaran Ganti Oli Motor #121226.jpg"
        ),
        HistoryItem(
            id = "h2",
            vehicleId = "v1",
            title = "Servis Berkala & Tune Up CVT",
            date = "10 Jun 2024",
            odometer = "10.000 km",
            biayaJasa = 45000,
            biayaPart = 95000,
            biayaAdmin = 0,
            category = "Mesin & Tune Up",
            provider = "AHASS Honda Bintang",
            description = "Pembersihan CVT, ganti busi NGK CPR9EA, dan tune up injeksi.",
            hasProofPhoto = true,
            proofPhotoNote = "Struk Nota Servis CVT & Ganti Busi.jpg"
        ),
        HistoryItem(
            id = "h3",
            vehicleId = "v1",
            title = "Ganti Kampas Rem & Minyak Rem",
            date = "15 Feb 2024",
            odometer = "8.000 km",
            biayaJasa = 25000,
            biayaPart = 75000,
            biayaAdmin = 5000,
            category = "Rem & Kaki-kaki",
            provider = "Bengkel Motor Berkah",
            description = "Penggantian kampas rem depan Nissin Original & kuras minyak rem Dot 4.",
            hasProofPhoto = true,
            proofPhotoNote = "Foto Nota Pembelian Kampas Rem.jpg"
        ),
        HistoryItem(
            id = "h4",
            vehicleId = "v2",
            title = "Ganti Oli Mesin & Filter Oli Mobil",
            date = "05 Des 2024",
            odometer = "74.000 km",
            biayaJasa = 80000,
            biayaPart = 380000,
            biayaAdmin = 20000,
            category = "Oli & Pelumas",
            provider = "Auto2000 Resmi Toyota",
            description = "Ganti Oli TMO Synthetic 5W-30 (4 Liter) & Filter Oli Toyota Original.",
            hasProofPhoto = true,
            proofPhotoNote = "Invoice_Auto2000_Service.pdf"
        ),
        HistoryItem(
            id = "h5",
            vehicleId = "v2",
            title = "Spooring, Balancing & Rotasi Ban",
            date = "20 Nov 2024",
            odometer = "70.000 km",
            biayaJasa = 150000,
            biayaPart = 200000,
            biayaAdmin = 0,
            category = "Rem & Kaki-kaki",
            provider = "Bridgestone One Stop Service",
            description = "Spooring 3D, balancing 4 roda, serta pengecekan tekanan angin nitrogen.",
            hasProofPhoto = true,
            proofPhotoNote = "Lembar_Hasil_3D_Spooring.jpg"
        )
    )

    private val defaultReminders = listOf(
        ReminderItem(id = "r1", vehicleId = "v1", title = "Ganti Oli Mesin Sintetik 10W-40", dateText = "12 Jul 2025", daysRemainingText = "dalam 120 hari", category = "Oli & Pelumas"),
        ReminderItem(id = "r2", vehicleId = "v1", title = "Cek V-Belt & Roller CVT", dateText = "12 Jul 2025", daysRemainingText = "dalam 120 hari", category = "Transmisi & V-Belt/Rantai"),
        ReminderItem(id = "r3", vehicleId = "v1", title = "Bayar Pajak STNK Tahunan", dateText = "15 Nov 2025", daysRemainingText = "dalam 247 hari", category = "Pajak & STNK"),
        ReminderItem(id = "r4", vehicleId = "v2", title = "Ganti Air Radiator / Coolant Mobil", dateText = "30 Ags 2025", daysRemainingText = "dalam 170 hari", category = "Pendingin & AC")
    )

    private val _vehicles = MutableStateFlow(defaultVehicles)
    val vehicles: StateFlow<List<Vehicle>> = _vehicles.asStateFlow()

    private val _selectedVehicleId = MutableStateFlow("v1")
    val selectedVehicleId: StateFlow<String> = _selectedVehicleId.asStateFlow()

    private val _history = MutableStateFlow(defaultHistory)
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    private val _reminders = MutableStateFlow(defaultReminders)
    val reminders: StateFlow<List<ReminderItem>> = _reminders.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    val selectedVehicle: Vehicle?
        get() = _vehicles.value.find { it.id == _selectedVehicleId.value } ?: _vehicles.value.firstOrNull()

    fun selectVehicle(id: String) {
        _selectedVehicleId.value = id
    }

    fun authenticateUser(email: String, password: String): Result<UserAccount> {
        val trimmedEmail = email.trim()
        val account = registeredUsers.find { it.email.equals(trimmedEmail, ignoreCase = true) }
            ?: return Result.failure(Exception("Email '$trimmedEmail' belum terdaftar. Silakan melakukan pendaftaran akun terlebih dahulu."))

        if (account.password != password) {
            return Result.failure(Exception("Kata sandi salah. Silakan periksa kembali kata sandi Anda."))
        }

        _userProfile.update {
            it.copy(
                name = account.name,
                email = account.email,
                phone = account.phone,
                isLoggedIn = true
            )
        }
        return Result.success(account)
    }

    fun registerUser(name: String, email: String, phone: String, password: String): Result<UserAccount> {
        val trimmedEmail = email.trim()
        if (registeredUsers.any { it.email.equals(trimmedEmail, ignoreCase = true) }) {
            return Result.failure(Exception("Email '$trimmedEmail' sudah terdaftar. Silakan langsung melakukan login."))
        }

        val newAccount = UserAccount(
            name = name.trim(),
            email = trimmedEmail,
            phone = phone.trim(),
            password = password
        )
        registeredUsers.add(newAccount)

        _userProfile.update {
            it.copy(
                name = newAccount.name,
                email = newAccount.email,
                phone = newAccount.phone,
                isLoggedIn = true
            )
        }
        return Result.success(newAccount)
    }

    fun addVehicle(name: String, plat: String, isMotor: Boolean, year: String, km: String) {
        val newVehicle = Vehicle(
            name = name.ifBlank { if (isMotor) "Motor Baru" else "Mobil Baru" },
            plat = plat.ifBlank { "B 0000 XX" },
            km = if (km.endsWith("km", ignoreCase = true)) km else "$km km",
            isMotor = isMotor,
            year = year.ifBlank { "2024" }
        )
        _vehicles.update { list -> list + newVehicle }
        _selectedVehicleId.value = newVehicle.id
    }

    fun deleteVehicle(id: String) {
        _vehicles.update { list -> list.filterNot { it.id == id } }
        if (_selectedVehicleId.value == id) {
            _selectedVehicleId.value = _vehicles.value.firstOrNull()?.id ?: ""
        }
    }

    fun addHistory(
        vehicleId: String,
        title: String,
        date: String,
        odometer: String,
        biayaJasa: Long,
        biayaPart: Long,
        biayaAdmin: Long,
        category: String,
        provider: String,
        description: String,
        photoBitmap: ImageBitmap? = null,
        hasProofPhoto: Boolean = true,
        proofPhotoNote: String = "Foto Nota & Bukti Servis Terlampir"
    ) {
        val newItem = HistoryItem(
            vehicleId = vehicleId.ifBlank { _selectedVehicleId.value },
            title = title.ifBlank { "Perawatan Kendaraan" },
            date = date.ifBlank { "Hari ini" },
            odometer = if (odometer.endsWith("km", ignoreCase = true)) odometer else "$odometer km",
            biayaJasa = biayaJasa,
            biayaPart = biayaPart,
            biayaAdmin = biayaAdmin,
            category = category,
            provider = provider.ifBlank { "Bengkel Langganan" },
            description = description.ifBlank { "Pemeriksaan dan perawatan berkala kendaraan." },
            photoBitmap = photoBitmap,
            hasProofPhoto = (hasProofPhoto || photoBitmap != null),
            proofPhotoNote = proofPhotoNote.ifBlank { "Bukti_Foto_Servis.jpg" }
        )
        _history.update { list -> listOf(newItem) + list }

        _vehicles.update { list ->
            list.map { v ->
                if (v.id == (vehicleId.ifBlank { _selectedVehicleId.value })) {
                    v.copy(km = newItem.odometer, lastServiceDate = newItem.date)
                } else v
            }
        }
    }

    fun deleteHistory(id: String) {
        _history.update { list -> list.filterNot { it.id == id } }
    }

    fun addReminder(title: String, dateText: String, daysRemainingText: String, category: String) {
        val newItem = ReminderItem(
            vehicleId = _selectedVehicleId.value,
            title = title.ifBlank { "Pengingat Baru" },
            dateText = dateText.ifBlank { "Segera" },
            daysRemainingText = daysRemainingText.ifBlank { "dalam 30 hari" },
            category = category
        )
        _reminders.update { list -> listOf(newItem) + list }
    }

    fun toggleReminder(id: String) {
        _reminders.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
            }
        }
    }

    fun deleteReminder(id: String) {
        _reminders.update { list -> list.filterNot { it.id == id } }
    }

    fun updateProfile(name: String, email: String, phone: String, avatarIndex: Int) {
        _userProfile.update { it.copy(name = name, email = email, phone = phone, avatarIndex = avatarIndex) }
    }

    fun logout() {
        _userProfile.update { it.copy(isLoggedIn = false) }
    }

    fun toggleNotifications(enabled: Boolean) {
        _userProfile.update { it.copy(isNotificationEnabled = enabled) }
    }

    fun getTotalExpenses(): Long = _history.value.sumOf { it.totalBiaya }

    fun getTotalJasaExpenses(): Long = _history.value.sumOf { it.biayaJasa }

    fun getTotalPartExpenses(): Long = _history.value.sumOf { it.biayaPart }

    fun getTotalAdminExpenses(): Long = _history.value.sumOf { it.biayaAdmin }

    fun getCategoryExpenses(category: String): Long =
        _history.value.filter { it.category.equals(category, ignoreCase = true) }.sumOf { it.totalBiaya }
}
