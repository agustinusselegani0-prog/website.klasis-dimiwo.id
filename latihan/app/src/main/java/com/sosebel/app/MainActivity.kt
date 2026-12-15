package com.sosebel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Forest = Color(0xFF1E6038)
private val ForestDark = Color(0xFF17482B)
private val Gold = Color(0xFFF2D12E)
private val Sky = Color(0xFF329DBA)
private val Canvas = Color(0xFFF8F9F4)
private val Ink = Color(0xFF202820)
private val Muted = Color(0xFF69766B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SosebelTheme {
                SosebelEntry()
            }
        }
    }
}

@Composable
private fun SosebelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE2F0E3),
            onPrimaryContainer = ForestDark,
            secondary = Gold,
            onSecondary = Ink,
            tertiary = Sky,
            background = Canvas,
            surface = Color.White,
            onSurface = Ink,
            onSurfaceVariant = Muted,
            outline = Color(0xFFDCE4DB),
        ),
        content = content,
    )
}

@Composable
private fun SosebelEntry() {
    var previewMode by rememberSaveable { mutableStateOf(false) }
    val api = remember { ApiClient(LocalContext.current) }
    if (previewMode) {
        SosebelMainScreen(api = api, onReturnToWelcome = { previewMode = false })
    } else {
        WelcomeScreen(api = api, onOpenPreview = { previewMode = true })
    }
}

@Composable
private fun WelcomeScreen(api: ApiClient, onOpenPreview: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var isRegistering by rememberSaveable { mutableStateOf(false) }
    var showRecovery by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var acceptedTerms by rememberSaveable { mutableStateOf(false) }
    var showPostLoginPlacement by rememberSaveable { mutableStateOf(false) }
    var registeredCategory by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("") }
    var registeredSubjects by rememberSaveable { mutableStateOf("") }
    var selectedSubjects by rememberSaveable { mutableStateOf("") }

    if (showPostLoginPlacement) {
        AlertDialog(
            onDismissRequest = { /* Konfirmasi penugasan wajib setelah login. */ },
            title = { Text("Pilih jabatan dan mata pelajaran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Login berhasil. Pilih sesuai data akun yang terdaftar.")
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = { selectedCategory = it },
                        label = { Text("Kategori / jabatan") },
                        supportingText = { Text("Terdaftar: $registeredCategory") },
                        singleLine = true,
                    )
                    if (registeredCategory == "Guru Mata Pelajaran") {
                        OutlinedTextField(
                            value = selectedSubjects,
                            onValueChange = { selectedSubjects = it },
                            label = { Text("Mata pelajaran") },
                            supportingText = { Text("Terdaftar: $registeredSubjects") },
                            singleLine = true,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val categoryMatches = selectedCategory.trim() == registeredCategory
                    val subjectsMatch = registeredCategory != "Guru Mata Pelajaran" ||
                        (selectedSubjects.isNotBlank() &&
                            registeredSubjects.split(",").map { it.trim() }
                                .contains(selectedSubjects.trim()))
                    if (!categoryMatches) {
                        scope.launch { snackbarHostState.showSnackbar("Kategori/jabatan harus sesuai akun.") }
                    } else if (!subjectsMatch) {
                        scope.launch { snackbarHostState.showSnackbar("Mata pelajaran harus sesuai akun.") }
                    } else {
                        showPostLoginPlacement = false
                        onOpenPreview()
                    }
                }) {
                    Text("Lanjutkan")
                }
            },
        )
    }

    if (showRecovery) {
        AlertDialog(
            onDismissRequest = { showRecovery = false },
            icon = { androidx.compose.material3.Icon(Icons.Outlined.Info, contentDescription = null) },
            title = { Text("Pemulihan akun") },
            text = {
                Text(
                    "Pemulihan akun belum tersedia. Layanan autentikasi dan prosedur " +
                        "verifikasi harus disiapkan sebelum akun dapat dipulihkan.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showRecovery = false }) {
                    Text("Mengerti")
                }
            },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
    ) { insets ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFEAF3E9), Canvas, Color.White),
                    ),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(insets)
                    .padding(horizontal = 24.dp, vertical = 28.dp)
                    .widthIn(max = 480.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.sosebel_logo),
                    contentDescription = "Logo SOSEBEL",
                    modifier = Modifier.size(112.dp),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "SOSEBEL",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ForestDark,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                )
                Text(
                    "SODEGAU SELEGANI BELAU",
                    style = MaterialTheme.typography.titleSmall,
                    color = Forest,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "Satu Komunikasi, Satu Informasi, Satu Persaudaraan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            if (isRegistering) "BUAT AKUN" else "SELAMAT DATANG",
                            color = Forest,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                        )
                        Text(
                            if (isRegistering) "Bergabung dengan SOSEBEL" else "Masuk ke akun",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                        )
                        Text(
                            "Gunakan nomor telepon atau email yang terdaftar.",
                            color = Muted,
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        if (isRegistering) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Nama tampilan") },
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("ID pengguna") },
                                singleLine = true,
                            )
                        }
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Username") },
                            leadingIcon = {
                                androidx.compose.material3.Icon(
                                    Icons.Outlined.PhoneAndroid,
                                    contentDescription = null,
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                            ),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Kata sandi") },
                            leadingIcon = {
                                androidx.compose.material3.Icon(
                                    Icons.Outlined.Lock,
                                    contentDescription = null,
                                )
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                        )

                        if (isRegistering) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = acceptedTerms,
                                    onCheckedChange = { acceptedTerms = it },
                                )
                                Text(
                                    "Saya menyetujui ketentuan penggunaan dan kebijakan privasi.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted,
                                )
                            }
                        }

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            onClick = {
                                val inputValid = identifier.isNotBlank() &&
                                    password.length >= 8 &&
                                    (!isRegistering ||
                                        (name.isNotBlank() &&
                                            username.length >= 3 &&
                                            acceptedTerms))
                                scope.launch {
                                    if (!inputValid) {
                                        snackbarHostState.showSnackbar("Periksa isian dan persetujuan terlebih dahulu.")
                                    } else if (isRegistering) {
                                        snackbarHostState.showSnackbar(
                                            "Pendaftaran web/API memerlukan data lengkap. Gunakan akun yang sudah disetujui admin.",
                                        )
                                    } else {
                                        val result = api.login(identifier.trim(), password)
                                        if (result.ok) {
                                            val account = result.json?.optJSONObject("user")
                                            registeredCategory = account?.optString("employmentCategory")
                                                ?.ifBlank { account.optString("position") }.orEmpty()
                                            val subjectArray = account?.optJSONArray("requestedSubjects")
                                            registeredSubjects = if (subjectArray != null) {
                                                (0 until subjectArray.length()).joinToString(", ") {
                                                    subjectArray.optString(it)
                                                }
                                            } else ""
                                            selectedCategory = registeredCategory
                                            selectedSubjects = registeredSubjects
                                            showPostLoginPlacement = true
                                        } else {
                                            snackbarHostState.showSnackbar(result.message)
                                        }
                                    }
                                }
                            },
                        ) {
                            Text(
                                if (isRegistering) "Daftar" else "Masuk",
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (isRegistering) "Sudah punya akun?" else "Belum punya akun?",
                                color = Muted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            TextButton(onClick = { isRegistering = !isRegistering }) {
                                Text(if (isRegistering) "Masuk" else "Daftar")
                            }
                        }
                        if (!isRegistering) {
                            TextButton(
                                onClick = { showRecovery = true },
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            ) {
                                Text("Lupa kata sandi?")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF8D8),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        androidx.compose.material3.Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = Forest,
                        )
                        Text(
                            "Pratinjau awal: login, OTP, dan pendaftaran belum terhubung ke backend. " +
                                "Data tidak dikirim atau disimpan.",
                            color = Ink,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenPreview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Lihat pratinjau aplikasi")
                }
            }
        }
    }
}

private data class MainTab(
    val label: String,
    val icon: ImageVector,
)

private val mainTabs = listOf(
    MainTab("Beranda", Icons.Outlined.Home),
    MainTab("Pesan", Icons.Outlined.ChatBubbleOutline),
    MainTab("Komunitas", Icons.Outlined.Groups),
    MainTab("Status", Icons.Outlined.DonutLarge),
    MainTab("Profil", Icons.Outlined.PersonOutline),
)

@Composable
private fun SosebelMainScreen(api: ApiClient, onReturnToWelcome: () -> Unit) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedModule by rememberSaveable { mutableStateOf<Int?>(null) }
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.sosebel_logo),
                    contentDescription = "Logo SOSEBEL",
                    modifier = Modifier.size(38.dp),
                )
                Column {
                    Text(
                        "SOSEBEL",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestDark,
                    )
                    Text(
                        "SODEGAU SELEGANI BELAU",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                mainTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            androidx.compose.material3.Icon(
                                tab.icon,
                                contentDescription = tab.label,
                            )
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        containerColor = Canvas,
    ) { padding ->
        if (selectedModule != null) {
            SchoolModuleScreen(
                padding = padding,
                moduleNumber = selectedModule!!,
                api = api,
                onBack = { selectedModule = null },
            )
        } else when (selectedTab) {
            0 -> HomeScreen(padding, api) { selectedModule = it }
            1 -> EmptyFeatureScreen(
                padding = padding,
                icon = Icons.Outlined.ChatBubbleOutline,
                title = "Pesan",
                message = "Percakapan akan muncul di sini setelah layanan pesan SOSEBEL tersedia.",
            )
            2 -> EmptyFeatureScreen(
                padding = padding,
                icon = Icons.Outlined.Groups,
                title = "Komunitas",
                message = "Komunitas, grup, dan saluran akan tersedia setelah backend disiapkan.",
            )
            3 -> EmptyFeatureScreen(
                padding = padding,
                icon = Icons.Outlined.DonutLarge,
                title = "Status",
                message = "Status akan ditampilkan di sini setelah fitur ini dikembangkan.",
            )
            else -> ProfileScreen(padding, api, onReturnToWelcome)
        }
    }
}

@Composable
private fun HomeScreen(
    padding: PaddingValues,
    api: ApiClient,
    onOpenModule: (Int) -> Unit,
) {
    var dashboardMessage by remember { mutableStateOf("Memuat ringkasan sekolah...") }
    LaunchedEffect(api) {
        val result = api.dashboard()
        dashboardMessage = if (result.ok && result.json != null) {
            val json = result.json
            buildString {
                append("Guru/staf: ${json.optInt("staff", 0)}  ")
                append("Siswa: ${json.optInt("students", 0)}  ")
                append("Kelas: ${json.optInt("classes", 0)}")
            }
        } else {
            result.message
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Forest),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Satu Komunikasi,",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    "Satu Informasi, Satu Persaudaraan.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                Text(
                    "Ruang komunikasi dan informasi SOSEBEL.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = .86f),
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column {
                Image(
                    painter = painterResource(R.drawable.agapa_school_photo),
                    contentDescription = "Foto SD Negeri Agapa",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    contentScale = ContentScale.Crop,
                )
                Text(
                    "SD Negeri Agapa",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestDark,
                )
            }
        }
        FeatureStatusCard(
            title = "Ringkasan sekolah",
            detail = dashboardMessage,
        )
        val schoolModules = listOf(
            10 to "Manajemen kepegawaian",
            11 to "Manajemen peserta didik",
            12 to "Keuangan sekolah",
            13 to "Inventaris sekolah",
            14 to "Monitoring kegiatan guru",
            15 to "Pengumuman dan komunikasi",
            16 to "Pusat arsip digital",
            17 to "Pengaturan sistem Admin",
            18 to "Audit dan keamanan",
            19 to "Penerimaan siswa baru",
            20 to "Perpustakaan digital",
            21 to "Kesehatan sekolah",
            22 to "Kegiatan ekstrakurikuler",
            23 to "Kalender dan agenda sekolah",
            24 to "Laporan perkembangan sekolah",
            33 to "Manajemen mutu sekolah",
            34 to "Manajemen bantuan pendidikan",
            35 to "Manajemen fasilitas sekolah",
            36 to "Sistem rapor digital",
            37 to "Manajemen kelulusan",
            38 to "Pusat informasi orang tua",
            39 to "Sistem pengaduan",
            40 to "Laporan kinerja sekolah",
            41 to "Mode jaringan terbatas",
            42 to "Penggunaan hemat internet",
            43 to "Absensi sederhana",
            44 to "Pusat bantuan aplikasi",
            45 to "Data legalitas sekolah",
            46 to "Buku administrasi sekolah",
            47 to "Manajemen surat resmi",
            48 to "Data pendidikan dan kurikulum",
            49 to "Pembinaan guru",
            50 to "Kedisiplinan siswa",
            51 to "Program kerja sekolah",
            52 to "Kartu digital",
            53 to "Sertifikat digital",
            54 to "Profil publik sekolah",
            55 to "Kontrol sistem",
            56 to "Pusat statistik",
            57 to "Sistem arsip tahunan",
            58 to "Portal orang tua",
            59 to "Data keluarga siswa",
            60 to "Sistem perlindungan anak",
            61 to "Keamanan lingkungan sekolah",
            62 to "Pembangunan sekolah",
            63 to "Pengelolaan bantuan",
            64 to "Pelatihan guru",
            65 to "Komunitas belajar",
            66 to "Informasi publik sekolah",
            67 to "Layanan pengajuan online",
            68 to "Evaluasi pelayanan",
            69 to "Asisten AI Admin",
            70 to "Asisten AI Guru",
            71 to "Analisis data sekolah",
            72 to "Pesan internal",
            73 to "Panggilan dan rapat",
            74 to "Pemberitahuan otomatis",
            75 to "Evaluasi kinerja",
            76 to "Monitoring kehadiran",
            77 to "Evaluasi pembelajaran",
        )
        Text(
            "Modul sekolah",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ForestDark,
        )
        schoolModules.forEach { (number, title) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                onClick = { onOpenModule(number) },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFE2F0E3),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                number.toString(),
                                color = Forest,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Text(
                        title,
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                    )
                }
            }
        }
        FeatureStatusCard(
            title = "Pengumuman",
            detail = "Belum ada pengumuman. Informasi resmi akan tampil setelah layanan terhubung.",
        )
        FeatureStatusCard(
            title = "Agenda",
            detail = "Agenda kegiatan belum tersedia.",
        )
        FeatureStatusCard(
            title = "Berita SOSEBEL",
            detail = "Publikasi berita akan tersedia pada tahap pengembangan berikutnya.",
        )
    }
}

@Composable
private fun SchoolModuleScreen(
    padding: PaddingValues,
    moduleNumber: Int,
    api: ApiClient,
    onBack: () -> Unit,
) {
    val moduleDetails = mapOf(
        10 to "Identitas guru, NIP/NUPTK, status kepegawaian, pendidikan, jabatan, riwayat mengajar, dan dokumen.",
        11 to "NIS/NISN, biodata, wali, alamat, status masuk-keluar, siswa pindahan, dan alumni.",
        12 to "Pemasukan, pengeluaran, buku kas, bukti transaksi, rekap dana, serta laporan bulanan/tahunan.",
        13 to "Meja-kursi, buku, komputer, bangunan, kondisi barang, serta barang rusak/hilang.",
        14 to "Jurnal harian, kegiatan pembelajaran, perangkat ajar, program semester, RPP/modul, dan supervisi.",
        15 to "Pengumuman guru, pesan kepala sekolah, rapat, agenda sekolah, dan perubahan jadwal.",
        16 to "Dokumen PDF, Word, dan Excel berdasarkan tahun beserta pencarian, unduh, dan cetak.",
        17 to "Tahun ajaran, semester, profil kepala sekolah, logo, profil aplikasi, dan cadangan database.",
        18 to "Jejak aktor dan waktu perubahan, persetujuan penghapusan, pembatasan pribadi, serta pemulihan.",
        19 to "Pendaftaran calon siswa, dokumen persyaratan, verifikasi, seleksi, pengumuman, dan daftar ulang.",
        20 to "Data buku dan inventaris, anggota, peminjaman, pengembalian, denda, dan laporan.",
        21 to "Pemeriksaan kesehatan siswa, kegiatan UKS, kunjungan, kejadian, dan tindak lanjut.",
        22 to "Kegiatan, jadwal latihan, peserta, kehadiran, serta laporan ekstrakurikuler.",
        23 to "Rapat, ujian, pembagian rapor, hari libur, peringatan hari besar, dan pengingat.",
        24 to "Kehadiran guru dan siswa, perkembangan siswa, nilai, kegiatan, dan statistik semester/tahun.",
        33 to "Evaluasi diri, program tahunan, rencana kegiatan, monitoring, evaluasi kinerja, dan bukti.",
        34 to "Penerima bantuan, riwayat penyaluran, dokumen pendukung, dan laporan pertanggungjawaban.",
        35 to "Ruangan, sanitasi, listrik dan air, kondisi bangunan, serta permohonan perbaikan.",
        36 to "Nilai tugas, ujian, sikap, keterampilan, catatan wali kelas, rekap, dan cetak rapor.",
        37 to "Siswa kelas akhir, nilai akhir, status kelulusan, surat lulus, dan arsip alumni.",
        38 to "Perkembangan siswa, pengumuman, jadwal, kehadiran, dan komunikasi wali kelas.",
        39 to "Pengaduan guru/orang tua, laporan fasilitas, status tindak lanjut, dan riwayat penyelesaian.",
        40 to "Rekap tahunan, administrasi, pembelajaran, kehadiran, fasilitas, dan perkembangan sekolah.",
        41 to "Data tersimpan, formulir antre sinkronisasi, kirim otomatis, dan status sinkronisasi.",
        42 to "Tampilan ringan, kompresi gambar, tanpa video otomatis, dan penggunaan data minimal.",
        43 to "Absensi guru dan siswa melalui HP, rekap admin, serta pencetakan.",
        44 to "Panduan akun, absensi, nilai, dan kontak operator sekolah.",
        45 to "NPSN, SK pendirian, izin operasional, akreditasi, rekening, penyelenggara, dan dokumen.",
        46 to "Buku induk dan mutasi siswa/guru, buku tamu, surat, notulen, serta inventaris.",
        47 to "Nomor otomatis, kop surat, template, arsip masuk-keluar, disposisi, dan PDF.",
        48 to "Kurikulum, capaian dan tujuan belajar, program tahunan/semester, kalender, dan perangkat guru.",
        49 to "Pembinaan, jadwal supervisi, evaluasi administrasi, tindak lanjut, dan pelatihan.",
        50 to "Keterlambatan, pelanggaran, prestasi, penghargaan, dan pembinaan siswa.",
        51 to "Rencana kerja sekolah/guru, target bulanan/tahunan, dan evaluasi.",
        52 to "Kartu guru/siswa, foto, nomor identitas, dan QR verifikasi.",
        53 to "Sertifikat kegiatan, penghargaan, pelatihan, nomor otomatis, dan arsip.",
        54 to "Sejarah, visi-misi, foto, guru, kegiatan, prestasi, dan kontak publik.",
        55 to "Aktivitas pengguna, kunci akun, izin menu, kelengkapan data, error, backup, dan pemulihan.",
        56 to "Grafik siswa/guru/kehadiran/nilai/kegiatan dan laporan tahunan.",
        57 to "Arsip tahun sebelumnya, lulusan, guru pindah, laporan tahunan, dan pencarian.",
        58 to "Akun orang tua untuk hadir, perkembangan, jadwal, pengumuman, rapor, dan wali kelas.",
        59 to "Ayah, ibu, wali, keluarga, alamat, hubungan, dan kontak darurat siswa.",
        60 to "Laporan perundungan, kekerasan, diskriminasi, penanganan rahasia, dan tindak lanjut.",
        61 to "Kejadian darurat, kontak darurat, evakuasi, bangunan, dan keselamatan sekolah.",
        62 to "Kondisi bangunan, rencana ruang kelas, rehabilitasi, dokumentasi, dan progres.",
        63 to "Buku, perlengkapan, sarana, bantuan pemerintah, dan arsip penyaluran.",
        64 to "Pelatihan guru, jadwal, sertifikat, kompetensi, dan hasil pelatihan.",
        65 to "Forum guru, modul, materi, pengalaman mengajar, dan dokumentasi belajar.",
        66 to "Profil, visi-misi, program, kegiatan, prestasi, dan pengumuman resmi.",
        67 to "Surat keterangan/pindah/dokumen, izin, nomor permohonan, dan pelacakan status.",
        68 to "Kritik, saran, survei kepuasan, masukan masyarakat, dan tindak lanjut.",
        69 to "Draf surat, laporan bulanan, pengumuman, dan pencarian dokumen. Hasil AI wajib diperiksa Admin.",
        70 to "Draf modul ajar, soal, bahan pembelajaran, jurnal, dan evaluasi. Hasil AI wajib diperiksa guru.",
        71 to "Analisis kehadiran, nilai, grafik perkembangan, serta peringatan kelengkapan data.",
        72 to "Pesan Admin/kepala sekolah, wali kelas, pengguna berizin, dan riwayat percakapan.",
        73 to "Jadwal rapat, undangan, peserta, notulen, dan dokumentasi rapat.",
        74 to "Pengingat absensi, nilai, rapat, laporan bulanan, dan tugas administrasi.",
        75 to "Target guru/sekolah, rekap pelaksanaan tugas, evaluasi, dan rencana perbaikan.",
        76 to "Rekap kehadiran harian, mingguan, bulanan, keterlambatan, dan ketidakhadiran.",
        77 to "Perkembangan hasil belajar, analisis ujian, nilai kelas, kesulitan, dan tindak lanjut.",
    )
    var liveMessage by remember(moduleNumber) { mutableStateOf("Memuat data dari server...") }
    var liveRows by remember(moduleNumber) { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(moduleNumber) {
        val result = when (moduleNumber) {
            10 -> api.employeeProfiles()
            11 -> api.studentProfiles()
            12 -> api.finance()
            13 -> api.inventory()
            14 -> api.teachingJournals()
            15 -> api.announcements()
            16 -> api.archives()
            17 -> api.settings()
            18 -> api.audit()
            19 -> api.admissions()
            20 -> api.libraryBooks()
            21 -> api.healthRecords()
            22 -> api.extracurricular()
            23 -> api.calendar()
            24 -> api.schoolReport()
            33 -> api.qualityPrograms()
            34 -> api.educationAids()
            35 -> api.facilities()
            36 -> api.reportCards()
            37 -> api.graduations()
            38 -> api.parentInformations()
            39 -> api.complaints()
            40 -> api.schoolReport()
            41 -> api.offlineSyncStatus()
            42 -> null
            43 -> api.schoolAttendance()
            44 -> api.help()
            45 -> api.legalities()
            46 -> api.administrationBooks()
            47 -> api.officialLetters()
            48 -> api.curriculum()
            49 -> api.teacherCoaching()
            50 -> api.studentDiscipline()
            51 -> api.workPrograms()
            52 -> api.digitalCards()
            53 -> api.certificates()
            54 -> api.publicProfile()
            55 -> api.systemControl()
            56 -> api.statistics()
            57 -> api.annualArchives()
            58 -> api.schoolReport()
            59 -> api.familyProfiles()
            60 -> api.childProtection()
            61 -> api.schoolSafety()
            62 -> api.schoolConstructions()
            63 -> api.aidManagement()
            64 -> api.teacherTrainings()
            65 -> api.learningCommunity()
            66 -> api.publicSchoolInformation()
            67 -> api.onlineSubmissions()
            68 -> api.serviceEvaluations()
            69, 70 -> api.aiDrafts()
            71 -> api.aiAnalysis()
            72 -> api.internalMessages()
            73 -> api.meetings()
            74 -> api.automaticReminders()
            75 -> api.performanceEvaluations()
            76 -> api.attendanceMonitoring()
            77 -> api.learningEvaluations()
            else -> null
        }
        if (result == null) {
            liveMessage = "Belum tersedia sebagai endpoint API. Modul ini siap diperluas pada tahap backend berikutnya."
            liveRows = emptyList()
        } else if (!result.ok) {
            liveMessage = result.message
        } else {
            val json = result.json
            val rows = when (moduleNumber) {
                10 -> json?.optJSONArray("employees")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("full_name")} | ${item.optString("employment_status")} | NIP ${item.optString("nip")} | ${item.optString("position")}"
                    }
                }.orEmpty()
                11 -> json?.optJSONArray("studentProfiles")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("full_name")} | NIS ${item.optString("nis")} | NISN ${item.optString("nisn")} | ${item.optString("class_name")}"
                    }
                }.orEmpty()
                12 -> json?.optJSONArray("records")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("record_date")} | ${item.optString("direction")} | Rp ${item.optString("amount")} - ${item.optString("description")}"
                    }
                }.orEmpty()
                13 -> json?.optJSONArray("inventory")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("category")} | ${item.optString("name")} | ${item.optInt("quantity")} unit | ${item.optString("condition")}"
                    }
                }.orEmpty()
                14 -> json?.optJSONArray("journals")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("journal_date")} | ${item.optString("teacher_name")} | ${item.optString("class_name")} | ${item.optString("learning_notes")}"
                    }
                }.orEmpty()
                15 -> json?.optJSONArray("announcements")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("title")} | ${item.optString("event_date")} | ${item.optString("message")}"
                    }
                }.orEmpty()
                16 -> json?.optJSONArray("archives")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("academic_year")} | ${item.optString("title")} | ${item.optString("file_name")}"
                    }
                }.orEmpty()
                17 -> json?.optJSONArray("settings")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("key")} = ${item.optString("value")}"
                    }
                }.orEmpty()
                19 -> json?.optJSONArray("admissions")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("registration_number")} | ${item.optString("full_name")} | Verifikasi ${item.optString("verification_status")} | Seleksi ${item.optString("selection_status")} | Daftar ulang ${item.optString("re_enrollment_status")}"
                    }
                }.orEmpty()
                20 -> json?.optJSONArray("books")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("inventory_number")} | ${item.optString("title")} | ${item.optString("author")} | ${item.optInt("quantity")} eksemplar"
                    }
                }.orEmpty()
                21 -> json?.optJSONArray("healthRecords")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("examination_date")} | ${item.optString("student_name")} | ${item.optString("health_status")} | ${item.optString("follow_up")}"
                    }
                }.orEmpty()
                22 -> json?.optJSONArray("activities")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("name")} | Jadwal: ${item.optString("schedule")} | Peserta: ${item.optInt("participants")} | Pelatih: ${item.optString("coach_name")}"
                    }
                }.orEmpty()
                23 -> json?.optJSONArray("events")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("event_date")} | ${item.optString("event_type")} | ${item.optString("title")} | Pengingat ${item.optInt("reminder_minutes")} menit"
                    }
                }.orEmpty()
                24 -> json?.optJSONObject("report")?.let { report ->
                    listOf(
                        "Guru/staf aktif: ${report.optInt("active_staff")}",
                        "Jumlah siswa: ${report.optInt("students")}",
                        "Rekap kehadiran: ${report.optInt("attendance_records")}",
                        "Rekap nilai: ${report.optInt("grade_records")}",
                        "Jurnal pembelajaran: ${report.optInt("teaching_records")}",
                        "Peminjaman perpustakaan: ${report.optInt("library_loans")}",
                    )
                }.orEmpty()
                33 -> json?.optJSONArray("qualityPrograms")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("title")} | ${item.optString("achievement_status")} | ${item.optString("academic_year")} | ${item.optString("evidence")}"
                    }
                }.orEmpty()
                34 -> json?.optJSONArray("educationAids")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("recipient_name")} | ${item.optString("aid_type")} | Rp ${item.optString("amount")} | ${item.optString("status")}"
                    }
                }.orEmpty()
                35 -> json?.optJSONArray("facilities")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("facility_type")} | ${item.optString("name")} | ${item.optString("location")} | ${item.optString("condition")} | ${item.optString("repair_status")}"
                    }
                }.orEmpty()
                36 -> json?.optJSONArray("reportCards")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("student_name")} | ${item.optString("subject_name")} | Tugas ${item.optString("assignment_score")} | Ujian ${item.optString("exam_score")} | Akhir ${item.optString("final_score")}"
                    }
                }.orEmpty()
                37 -> json?.optJSONArray("graduations")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("student_name")} | ${item.optString("student_number")} | Nilai ${item.optString("final_score")} | ${item.optString("status")}"
                    }
                }.orEmpty()
                38 -> json?.optJSONArray("parentInformations")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("student_name")} | ${item.optString("title")} | ${item.optString("attendance_status")} | ${item.optString("information")}"
                    }
                }.orEmpty()
                39 -> json?.optJSONArray("complaints")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("subject")} | ${item.optString("category")} | ${item.optString("reporter_type")} | ${item.optString("status")}"
                    }
                }.orEmpty()
                40 -> json?.optJSONObject("report")?.let { report ->
                    listOf(
                        "Guru/staf aktif: ${report.optInt("active_staff")}",
                        "Jumlah siswa: ${report.optInt("students")}",
                        "Rekap kehadiran: ${report.optInt("attendance_records")}",
                        "Rekap nilai: ${report.optInt("grade_records")}",
                        "Jurnal pembelajaran: ${report.optInt("teaching_records")}",
                        "Peminjaman/peralatan: ${report.optInt("library_loans")}",
                    )
                }.orEmpty()
                41 -> listOf("Status sinkronisasi: ${json?.optString("status", "synced")}", "Data antre: ${json?.optInt("pending", 0)}")
                42 -> listOf("Mode hemat aktif: gambar dikompres, video tidak diputar otomatis.")
                43 -> json?.optJSONArray("attendance")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("attendance_date")} | ${item.optString("person_name")} | ${item.optString("status")} | ${item.optString("attendance_type")}"
                    }
                }.orEmpty()
                44 -> json?.optJSONArray("help")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("category")} | ${item.optString("title")} | ${item.optString("content")}"
                    }
                }.orEmpty()
                45 -> json?.optJSONArray("legalities")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "NPSN ${item.optString("npsn")} | Akreditasi ${item.optString("accreditation")} | SK ${item.optString("establishment_decree")}"
                    }
                }.orEmpty()
                46 -> json?.optJSONArray("books")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("book_type")} | ${item.optString("title")} | ${item.optString("record_date")}"
                    }
                }.orEmpty()
                47 -> json?.optJSONArray("letters")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("letter_number")} | ${item.optString("letter_type")} | ${item.optString("subject")}"
                    }
                }.orEmpty()
                48 -> json?.optJSONArray("curriculum")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("curriculum_name")} | ${item.optString("learning_outcomes")} | ${item.optString("semester_program")}"
                    }
                }.orEmpty()
                49 -> json?.optJSONArray("coaching")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("teacher_name")} | ${item.optString("supervision_date")} | ${item.optString("follow_up")}"
                    }
                }.orEmpty()
                50 -> json?.optJSONArray("discipline")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("record_date")} | ${item.optString("student_name")} | ${item.optString("record_type")} | ${item.optString("description")}"
                    }
                }.orEmpty()
                51 -> json?.optJSONArray("workPrograms")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("program_owner")} | ${item.optString("title")} | ${item.optString("target_type")} | ${item.optString("status")}"
                    }
                }.orEmpty()
                52 -> json?.optJSONArray("cards")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("owner_type")} | ${item.optString("full_name")} | ${item.optString("internal_number")}"
                    }
                }.orEmpty()
                53 -> json?.optJSONArray("certificates")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("certificate_number")} | ${item.optString("recipient_name")} | ${item.optString("title")}"
                    }
                }.orEmpty()
                54 -> json?.optJSONObject("profile")?.let { profile ->
                    listOf("Visi: ${profile.optString("vision")}", "Misi: ${profile.optString("mission")}", "Kontak: ${profile.optString("contact_phone")}")
                }.orEmpty()
                55 -> listOf("Kunci akun: ${json?.optJSONArray("locks")?.length() ?: 0}", "Aturan menu: ${json?.optJSONArray("permissions")?.length() ?: 0}", "Laporan error: ${json?.optJSONArray("errors")?.length() ?: 0}")
                56 -> json?.optJSONObject("statistics")?.let { stats ->
                    listOf("Siswa: ${stats.optInt("students")}", "Guru: ${stats.optInt("teachers")}", "Kehadiran: ${stats.optInt("attendance_records")}", "Nilai: ${stats.optInt("grade_records")}", "Kegiatan: ${stats.optInt("activities")}")
                }.orEmpty()
                57 -> json?.optJSONArray("archives")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("academic_year")} | ${item.optString("archive_category")} | ${item.optString("title")}"
                    }
                }.orEmpty()
                58 -> listOf("Portal orang tua terhubung dengan kehadiran, rapor, jadwal, dan informasi wali kelas.")
                59 -> json?.optJSONArray("familyProfiles")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("student_name")} | Ayah ${item.optString("father_name")} | Ibu ${item.optString("mother_name")} | Wali ${item.optString("guardian_name")}"
                    }
                }.orEmpty()
                60 -> json?.optJSONArray("reports")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("report_type")} | ${item.optString("status")} | ${item.optString("follow_up")}"
                    }
                }.orEmpty()
                61 -> json?.optJSONArray("safety")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("incident_type")} | ${item.optString("location")} | ${item.optString("status")} | ${item.optString("description")}"
                    }
                }.orEmpty()
                62 -> json?.optJSONArray("constructions")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("title")} | ${item.optString("status")} | ${item.optInt("progress_percent")}%"
                    }
                }.orEmpty()
                63 -> json?.optJSONArray("aidManagement")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("aid_name")} | ${item.optString("aid_type")} | ${item.optInt("recipient_count")} penerima | ${item.optString("status")}"
                    }
                }.orEmpty()
                64 -> json?.optJSONArray("trainings")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("teacher_name")} | ${item.optString("training_name")} | ${item.optString("training_date")}"
                    }
                }.orEmpty()
                65 -> json?.optJSONArray("posts")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("post_type")} | ${item.optString("title")} | ${item.optString("author_name")}"
                    }
                }.orEmpty()
                66 -> json?.optJSONArray("publicInformation")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("info_type")} | ${item.optString("title")} | ${item.optString("content")}"
                    }
                }.orEmpty()
                67 -> json?.optJSONArray("submissions")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("submission_number")} | ${item.optString("submission_type")} | ${item.optString("status")}"
                    }
                }.orEmpty()
                68 -> json?.optJSONArray("evaluations")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("feedback_type")} | Rating ${item.optInt("rating")} | ${item.optString("status")} | ${item.optString("message")}"
                    }
                }.orEmpty()
                69, 70 -> json?.optJSONArray("drafts")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("draft_type")} | ${item.optString("reviewer_status")} | ${item.optString("created_by_name")} | Draf AI wajib diperiksa."
                    }
                }.orEmpty()
                71 -> json?.optJSONObject("analysis")?.let { analysis ->
                    listOf(
                        "Rekap kehadiran: ${analysis.optInt("attendanceRecords")}",
                        "Rekap nilai: ${analysis.optInt("gradeRecords")}",
                        "Rata-rata nilai: ${analysis.optString("averageGrade")}",
                        "Jumlah siswa: ${analysis.optInt("students")}",
                        "Jumlah kelas: ${analysis.optInt("classes")}",
                        "Peringatan: ${json?.optJSONArray("warnings")?.let { warnings -> (0 until warnings.length()).joinToString("; ") { warnings.optString(it) } }.orEmpty()}",
                    )
                }.orEmpty()
                72 -> json?.optJSONArray("messages")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("created_at")} | ${item.optString("sender_name")} | ${item.optString("message")}"
                    }
                }.orEmpty()
                73 -> json?.optJSONArray("meetings")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("start_at")} | ${item.optString("title")} | ${item.optString("status")} | ${item.optString("meeting_url")}"
                    }
                }.orEmpty()
                74 -> json?.optJSONArray("reminders")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("reminder_type")} | ${item.optString("title")} | ${item.optString("reminder_at")} | ${item.optString("status")}"
                    }
                }.orEmpty()
                75 -> json?.optJSONArray("evaluations")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("employee_name", "Sekolah")} | ${item.optString("evaluation_scope")} | ${item.optString("status")} | ${item.optString("evaluation_note")}"
                    }
                }.orEmpty()
                76 -> {
                    val live = json?.optJSONObject("live")
                    val saved = json?.optJSONArray("summaries")
                    buildList {
                        add("Hadir: ${live?.optInt("present_count", 0)}")
                        add("Terlambat: ${live?.optInt("late_count", 0)}")
                        add("Tidak hadir: ${live?.optInt("absent_count", 0)}")
                        add("Izin: ${live?.optInt("excused_count", 0)}")
                        if (saved != null) {
                            (0 until saved.length()).forEach { i ->
                                val item = saved.optJSONObject(i)
                                add("${item.optString("period_type")} | ${item.optString("period_start")} | ${item.optString("person_name")} | Hadir ${item.optInt("present_count")}")
                            }
                        }
                    }
                }
                77 -> json?.optJSONArray("evaluations")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("student_name", "Kelas " + item.optString("class_name"))} | ${item.optString("subject_name")} | ${item.optString("learning_difficulty")} | ${item.optString("follow_up_plan")}"
                    }
                }.orEmpty()
                18 -> json?.optJSONArray("events")?.let { array ->
                    (0 until array.length()).map { i ->
                        val item = array.optJSONObject(i)
                        "${item.optString("created_at")} | ${item.optString("full_name", "Sistem")} | ${item.optString("event_type")}"
                    }
                }.orEmpty()
                else -> emptyList()
            }
            liveRows = rows
            liveMessage = if (rows.isEmpty()) "Tidak ada data yang dapat ditampilkan." else "${rows.size} data ditemukan."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Modul $moduleNumber",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ForestDark,
            )
            TextButton(onClick = onBack) { Text("Kembali") }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    titleForModule(moduleNumber),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(moduleDetails[moduleNumber].orEmpty(), color = Muted)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3E9)),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Status data", fontWeight = FontWeight.Bold, color = ForestDark)
                Text(liveMessage, color = Ink)
                liveRows.forEach { row ->
                    Text(
                        row,
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

private fun titleForModule(number: Int): String = when (number) {
    10 -> "Manajemen kepegawaian"
    11 -> "Manajemen peserta didik"
    12 -> "Keuangan sekolah"
    13 -> "Inventaris sekolah"
    14 -> "Monitoring kegiatan guru"
    15 -> "Pengumuman dan komunikasi"
    16 -> "Pusat arsip digital"
    17 -> "Pengaturan sistem Admin"
    18 -> "Audit dan keamanan"
    19 -> "Penerimaan siswa baru"
    20 -> "Perpustakaan digital"
    21 -> "Kesehatan sekolah"
    22 -> "Kegiatan ekstrakurikuler"
    23 -> "Kalender dan agenda sekolah"
    24 -> "Laporan perkembangan sekolah"
    33 -> "Manajemen mutu sekolah"
    34 -> "Manajemen bantuan pendidikan"
    35 -> "Manajemen fasilitas sekolah"
    36 -> "Sistem rapor digital"
    37 -> "Manajemen kelulusan"
    38 -> "Pusat informasi orang tua"
    39 -> "Sistem pengaduan"
    40 -> "Laporan kinerja sekolah"
    41 -> "Mode jaringan terbatas"
    42 -> "Penggunaan hemat internet"
    43 -> "Absensi sederhana"
    44 -> "Pusat bantuan aplikasi"
    45 -> "Data legalitas sekolah"
    46 -> "Buku administrasi sekolah"
    47 -> "Manajemen surat resmi"
    48 -> "Data pendidikan dan kurikulum"
    49 -> "Pembinaan guru"
    50 -> "Kedisiplinan siswa"
    51 -> "Program kerja sekolah"
    52 -> "Kartu digital"
    53 -> "Sertifikat digital"
    54 -> "Profil publik sekolah"
    55 -> "Kontrol sistem"
    56 -> "Pusat statistik"
    57 -> "Sistem arsip tahunan"
    58 -> "Portal orang tua"
    59 -> "Data keluarga siswa"
    60 -> "Sistem perlindungan anak"
    61 -> "Keamanan lingkungan sekolah"
    62 -> "Pembangunan sekolah"
    63 -> "Pengelolaan bantuan"
    64 -> "Pelatihan guru"
    65 -> "Komunitas belajar"
    66 -> "Informasi publik sekolah"
    67 -> "Layanan pengajuan online"
    68 -> "Evaluasi pelayanan"
    69 -> "Asisten AI Admin"
    70 -> "Asisten AI Guru"
    71 -> "Analisis data sekolah"
    72 -> "Pesan internal"
    73 -> "Panggilan dan rapat"
    74 -> "Pemberitahuan otomatis"
    75 -> "Evaluasi kinerja"
    76 -> "Monitoring kehadiran"
    77 -> "Evaluasi pembelajaran"
    else -> "Modul sekolah"
}

@Composable
private fun FeatureStatusCard(title: String, detail: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestDark,
            )
            Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@Composable
private fun EmptyFeatureScreen(
    padding: PaddingValues,
    icon: ImageVector,
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFE2F0E3),
            modifier = Modifier.size(76.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                androidx.compose.material3.Icon(
                    icon,
                    contentDescription = null,
                    tint = Forest,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProfileScreen(
    padding: PaddingValues,
    api: ApiClient,
    onReturnToWelcome: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.sosebel_logo),
            contentDescription = "Logo SOSEBEL",
            modifier = Modifier.size(86.dp),
        )
        Spacer(Modifier.height(14.dp))
        Text("Pratinjau tanpa akun", fontWeight = FontWeight.Bold)
        Text(
            "Profil dan kartu anggota memerlukan akun yang terverifikasi.",
            color = Muted,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
        )
        OutlinedButton(onClick = {
            scope.launch {
                api.logout()
                onReturnToWelcome()
            }
        }) {
            Text("Kembali ke halaman masuk")
        }
    }
}
