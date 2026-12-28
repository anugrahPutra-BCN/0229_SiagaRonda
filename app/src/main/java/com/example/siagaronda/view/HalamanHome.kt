package com.example.siagaronda.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siagaronda.R
import com.example.siagaronda.Roles
import com.example.siagaronda.modeldata.CatatanDto
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.modeldata.TukarDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.viewmodel.BerandaViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun BerandaScreen(
    container: AppContainer,
    onNavigateTab: (Int) -> Unit
) {
    val viewModel: BerandaViewModel = viewModel(factory = BerandaViewModel.factory(container))
    val session by viewModel.session.collectAsStateWithLifecycle(initialValue = null)
    val isLoggingOut by viewModel.isLoggingOut.collectAsStateWithLifecycle()
    val dashboard by viewModel.dashboardState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    val isKetua = session?.role == Roles.KETUA_RT
    val todayIso = LocalDate.now().toString()
    val upcomingJadwal = remember(dashboard.jadwalList) {
        dashboard.jadwalList
            .mapNotNull { jadwal ->
                parseTanggal(jadwal.tanggal)?.let { jadwal to it }
            }
            .filter { !it.second.isBefore(LocalDate.now()) }
            .sortedWith(compareBy({ it.second }, { it.first.shift }))
            .map { it.first }
    }
    val heroJadwal = upcomingJadwal.firstOrNull()
    val nextJadwal = upcomingJadwal.drop(1).firstOrNull()

    Scaffold(
        bottomBar = {
            bottomBar(
                selectedTab = 0,
                isKetua = isKetua,
                onNavigateTab = onNavigateTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header malam: gradasi langit, siluet kampung di bawah, logo gazebo.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.beranda_header_height))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                HeaderGradientTop,
                                HeaderGradientMid,
                                HeaderGradientBottom
                            )
                        )
                    )
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_siluet_header),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.header_siluet_height))
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(dimensionResource(R.dimen.spacing_lg))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_logo_gazebo_light),
                            contentDescription = stringResource(R.string.cd_logo),
                            modifier = Modifier.size(dimensionResource(R.dimen.logo_mark_size))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                        Column(modifier = Modifier.weight(1f)) {
                            val appNameFirst = stringResource(R.string.app_name_first)
                            val appNameSecond = stringResource(R.string.app_name_second)
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = MaterialTheme.colorScheme.inverseOnSurface
                                        )
                                    ) {
                                        append(appNameFirst)
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        append(appNameSecond)
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = stringResource(
                                    if (isKetua) {
                                        R.string.beranda_brand_subtitle_ketua
                                    } else {
                                        R.string.beranda_brand_subtitle_warga
                                    }
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            enabled = !isLoggingOut
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Logout,
                                contentDescription = stringResource(R.string.cd_logout),
                                tint = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
                    Text(
                        text = stringResource(R.string.beranda_hello_kicker),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(
                            if (isKetua) {
                                R.string.beranda_hello_ketua
                            } else {
                                R.string.beranda_hello_warga
                            }
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.inverseOnSurface
                    )
                }
            }

            // Kartu profil ringkas menumpuk di bawah header.
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.screen_padding))
                    .offset(y = -dimensionResource(R.dimen.profile_overlap_sm)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = dimensionResource(R.dimen.card_elevation)
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.avatar_size))
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = session?.nama?.firstOrNull()?.uppercase().orEmpty(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session?.nama.orEmpty(),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(
                                R.string.dashboard_profile_subtitle,
                                session?.username.orEmpty(),
                                roleLabel(session?.role)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = roleLabel(session?.role),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.spacing_sm),
                                vertical = dimensionResource(R.dimen.spacing_xxs)
                            )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.screen_padding)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
            ) {
                CatatanStripCard(
                    catatan = dashboard.catatanTerbaru,
                    todayIso = todayIso,
                    onOpenCatatan = { onNavigateTab(3) }
                )

                if (isKetua) {
                    val aktifCount = dashboard.wargaList.count { it.isActive }
                    WargaSummaryCard(
                        total = dashboard.wargaList.size,
                        aktif = aktifCount,
                        nonaktif = dashboard.wargaList.size - aktifCount,
                        onOpenWarga = { onNavigateTab(5) }
                    )
                }

                when {
                    dashboard.isLoading -> {
                        Card(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = dimensionResource(R.dimen.card_elevation)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.spacing_lg)),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(stringResource(R.string.loading_text))
                            }
                        }
                    }

                    dashboard.errorRes != null && dashboard.jadwalList.isEmpty() -> {
                        Card(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = dimensionResource(R.dimen.card_elevation)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                            ) {
                                dashboard.errorRes?.let { errorRes ->
                                    Text(
                                        text = stringResource(errorRes),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Button(
                                    onClick = { viewModel.loadDashboard() },
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(dimensionResource(R.dimen.button_height))
                                ) {
                                    Text(stringResource(R.string.button_retry))
                                }
                            }
                        }
                    }

                    else -> {
                        if (heroJadwal != null) {
                            val myRecord = if (isKetua) {
                                null
                            } else {
                                dashboard.kehadiranList.firstOrNull { it.jadwalId == heroJadwal.id }
                            }
                            val recordedCount = dashboard.kehadiranList
                                .count { it.jadwalId == heroJadwal.id }
                            JadwalHeroCard(
                                jadwal = heroJadwal,
                                isKetua = isKetua,
                                todayIso = todayIso,
                                myRecord = myRecord,
                                recordedCount = recordedCount,
                                onOpenJadwal = { onNavigateTab(1) }
                            )
                        } else {
                            Card(
                                onClick = { onNavigateTab(1) },
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = dimensionResource(R.dimen.card_elevation)
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
                                    Text(
                                        text = stringResource(R.string.menu_jadwal_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        text = stringResource(R.string.dashboard_empty_jadwal_title),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                                    Text(
                                        text = stringResource(R.string.dashboard_empty_jadwal_body),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (!isKetua) {
                            dashboard.tukarPending.firstOrNull()?.let { tukar ->
                                TukarDecisionCard(
                                    tukar = tukar,
                                    pendingCount = dashboard.tukarPending.size,
                                    onOpenJadwal = { onNavigateTab(1) }
                                )
                            }
                        } else if (heroJadwal != null && heroJadwal.tanggal == todayIso) {
                            val recordedIds = dashboard.kehadiranList
                                .filter { it.jadwalId == heroJadwal.id }
                                .map { it.userId }
                                .toSet()
                            val unrecordedNames = heroJadwal.peserta
                                .filter { it.userId !in recordedIds }
                                .map { it.nama }
                            if (unrecordedNames.isNotEmpty()) {
                                BelumTercatatCard(
                                    names = unrecordedNames,
                                    jadwal = heroJadwal,
                                    onOpenJadwal = { onNavigateTab(1) }
                                )
                            }
                        }

                        RingkasanBulananCard(
                            isKetua = isKetua,
                            jadwalList = dashboard.jadwalList,
                            kehadiranList = dashboard.kehadiranList,
                            todayIso = todayIso,
                            onOpenRiwayat = { onNavigateTab(2) }
                        )

                        nextJadwal?.let { next ->
                            JadwalBerikutnyaCard(
                                jadwal = next,
                                onOpenJadwal = { onNavigateTab(1) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_dialog_title)) },
            text = { Text(stringResource(R.string.logout_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    enabled = !isLoggingOut
                ) {
                    Text(stringResource(R.string.logout_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }
}

@Composable
private fun JadwalHeroCard(
    jadwal: JadwalDto,
    isKetua: Boolean,
    todayIso: String,
    myRecord: KehadiranDto?,
    recordedCount: Int,
    onOpenJadwal: () -> Unit
) {
    Card(
        onClick = onOpenJadwal,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Max)) {
            Box(
                modifier = Modifier
                    .width(dimensionResource(R.dimen.accent_bar_width))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(dimensionResource(R.dimen.card_padding))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(
                            R.string.format_dua_bagian,
                            stringResource(
                                if (jadwal.tanggal == todayIso) {
                                    R.string.dashboard_label_tonight
                                } else {
                                    R.string.dashboard_label_next
                                }
                            ),
                            formatShortDate(jadwal.tanggal)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = statusJadwalLabel(jadwal.status),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.spacing_sm),
                                vertical = dimensionResource(R.dimen.spacing_xxs)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                if (isKetua) {
                    Text(
                        text = stringResource(
                            R.string.dashboard_ketua_hero_title,
                            jadwal.peserta.size
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = stringResource(
                            R.string.format_dua_bagian,
                            jadwal.shiftLabel ?: jadwal.shift,
                            jadwal.pos
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = if (recordedCount == 0) {
                            stringResource(R.string.dashboard_ketua_hero_waiting)
                        } else {
                            stringResource(
                                R.string.dashboard_ketua_hero_recorded,
                                recordedCount,
                                jadwal.peserta.size
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                    Button(
                        onClick = onOpenJadwal,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        Text(stringResource(R.string.dashboard_pantau_kehadiran))
                    }
                } else {
                    Text(
                        text = stringResource(
                            R.string.format_dua_bagian,
                            jadwal.shiftLabel ?: jadwal.shift,
                            jadwal.pos
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = stringResource(
                            R.string.dashboard_hero_participants,
                            jadwal.peserta.size
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = if (myRecord != null) {
                            stringResource(
                                R.string.dashboard_hero_status_recorded,
                                myRecord.statusLabel ?: myRecord.status,
                                formatTime(myRecord.waktuPencatatan)
                            )
                        } else {
                            stringResource(R.string.dashboard_hero_status_waiting)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                    Text(
                        text = stringResource(R.string.dashboard_detail_jadwal),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .clickable { onOpenJadwal() }
                            .padding(vertical = dimensionResource(R.dimen.spacing_xxs))
                    )
                }
            }
        }
    }
}

@Composable
private fun CatatanStripCard(
    catatan: CatatanDto?,
    todayIso: String,
    onOpenCatatan: () -> Unit
) {
    Card(
        onClick = onOpenCatatan,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Max)) {
            Box(
                modifier = Modifier
                    .width(dimensionResource(R.dimen.accent_bar_width))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.tertiary)
            )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.dashboard_icon_box))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius)))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = stringResource(R.string.menu_catatan_title),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                )
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.dashboard_catatan_kicker),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                Text(
                    text = catatan?.judul ?: stringResource(R.string.dashboard_catatan_title),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                Text(
                    text = if (catatan != null) {
                        val timeText = if (catatan.tanggalKejadian == todayIso) {
                            stringResource(
                                R.string.dashboard_catatan_today_time,
                                formatTime(catatan.waktuKejadian)
                            )
                        } else {
                            stringResource(
                                R.string.format_dua_bagian,
                                formatShortDate(catatan.tanggalKejadian),
                                formatTime(catatan.waktuKejadian)
                            )
                        }
                        stringResource(
                            R.string.format_dua_bagian,
                            timeText,
                            catatan.pemilik?.nama.orEmpty()
                        )
                    } else {
                        stringResource(R.string.dashboard_catatan_body)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (catatan != null && catatan.tanggalKejadian == todayIso) {
                Surface(
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = stringResource(R.string.catatan_baru_tag),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.spacing_sm),
                            vertical = dimensionResource(R.dimen.spacing_xxs)
                        )
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                )
            }
            }
        }
    }
}

@Composable
private fun TukarDecisionCard(
    tukar: TukarDto,
    pendingCount: Int,
    onOpenJadwal: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.dashboard_tukar_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                        color = MaterialTheme.colorScheme.secondary
                    ) {
                        Text(
                            text = stringResource(R.string.dashboard_tukar_count, pendingCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.spacing_sm),
                                vertical = dimensionResource(R.dimen.spacing_xxs)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                Text(
                    text = stringResource(
                        R.string.dashboard_tukar_meta,
                        tukar.pengaju?.nama.orEmpty()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.dashboard_tukar_line,
                        formatShortDate(tukar.jadwal?.tanggal),
                        shiftLabelOf(tukar.jadwal?.shift),
                        stringResource(R.string.dashboard_tukar_reason, tukar.alasan)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
            Button(
                onClick = onOpenJadwal,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_xl))
            ) {
                Text(stringResource(R.string.dashboard_tukar_tinjau))
            }
        }
    }
}

@Composable
private fun BelumTercatatCard(
    names: List<String>,
    jadwal: JadwalDto,
    onOpenJadwal: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.dashboard_unrecorded_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                        color = MaterialTheme.colorScheme.secondary
                    ) {
                        Text(
                            text = stringResource(R.string.dashboard_unrecorded_count, names.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.spacing_sm),
                                vertical = dimensionResource(R.dimen.spacing_xxs)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                Text(
                    text = names.joinToString(stringResource(R.string.format_separator_names)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.format_dua_bagian,
                        jadwal.shiftLabel ?: jadwal.shift,
                        jadwal.pos
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
            Button(
                onClick = onOpenJadwal,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_xl))
            ) {
                Text(stringResource(R.string.dashboard_lihat))
            }
        }
    }
}

@Composable
private fun WargaSummaryCard(
    total: Int,
    aktif: Int,
    nonaktif: Int,
    onOpenWarga: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.dashboard_warga_summary_title),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.dashboard_kelola_warga),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .clickable { onOpenWarga() }
                        .padding(vertical = dimensionResource(R.dimen.spacing_xxs))
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                StatBox(
                    count = total,
                    labelRes = R.string.dashboard_warga_total_label,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    count = aktif,
                    labelRes = R.string.status_aktif,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    count = nonaktif,
                    labelRes = R.string.status_nonaktif,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RingkasanBulananCard(
    isKetua: Boolean,
    jadwalList: List<JadwalDto>,
    kehadiranList: List<KehadiranDto>,
    todayIso: String,
    onOpenRiwayat: () -> Unit
) {
    val periodeIni = YearMonth.now().toString()
    val dueThisMonth = jadwalList.filter {
        it.tanggal.startsWith(periodeIni) && it.tanggal <= todayIso
    }
    val total = if (isKetua) {
        dueThisMonth.sumOf { it.peserta.size }
    } else {
        dueThisMonth.size
    }
    val hadir = kehadiranList.count { it.status == KonstantaStatus.KEHADIRAN_HADIR }
    val izinSakit = kehadiranList.count {
        it.status == KonstantaStatus.KEHADIRAN_IZIN || it.status == KonstantaStatus.KEHADIRAN_SAKIT
    }
    val tidakHadir = kehadiranList.count { it.status == KonstantaStatus.KEHADIRAN_TIDAK_HADIR }
    val percent = if (total > 0) (hadir * 100) / total else 0

    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        if (isKetua) R.string.dashboard_month_ketua else R.string.dashboard_month_warga
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                if (!isKetua) {
                    Text(
                        text = stringResource(R.string.dashboard_riwayat),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .clickable { onOpenRiwayat() }
                            .padding(vertical = dimensionResource(R.dimen.spacing_xxs))
                    )
                }
            }
            if (total == 0) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                Text(
                    text = stringResource(R.string.dashboard_empty_jadwal_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = buildAnnotatedString {
                            append(hadir.toString())
                            withStyle(
                                SpanStyle(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = MaterialTheme.typography.titleMedium.fontSize
                                )
                            ) {
                                append(
                                    stringResource(R.string.format_total_tugas, total)
                                )
                            }
                        },
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Text(
                        text = stringResource(
                            if (isKetua) {
                                R.string.dashboard_month_sub_ketua
                            } else {
                                R.string.dashboard_month_sub_warga
                            },
                            percent,
                            total
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_xxs))
                    )
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.spacing_xs))
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius)))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((hadir.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    StatBox(count = hadir, labelRes = R.string.status_kehadiran_hadir, modifier = Modifier.weight(1f))
                    StatBox(count = izinSakit, labelRes = R.string.status_kehadiran_izin_sakit, modifier = Modifier.weight(1f))
                    StatBox(count = tidakHadir, labelRes = R.string.status_kehadiran_tidak_hadir, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatBox(count: Int, labelRes: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceContainerLow,
                RoundedCornerShape(dimensionResource(R.dimen.corner_radius))
            )
            .padding(vertical = dimensionResource(R.dimen.spacing_xs)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun JadwalBerikutnyaCard(
    jadwal: JadwalDto,
    onOpenJadwal: () -> Unit
) {
    Card(
        onClick = onOpenJadwal,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.dashboard_next_title),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.dashboard_all_jadwal),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatDayNum(jadwal.tanggal),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = formatMonthShort(jadwal.tanggal),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.format_dua_bagian,
                            jadwal.shiftLabel ?: jadwal.shift,
                            jadwal.pos
                        ),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = participantsShort(jadwal.peserta.map { it.nama }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = statusJadwalLabel(jadwal.status),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.spacing_sm),
                            vertical = dimensionResource(R.dimen.spacing_xxs)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun participantsShort(names: List<String>): String {
    return when {
        names.isEmpty() -> ""
        names.size == 1 -> names.first()
        names.size == 2 -> stringResource(R.string.format_dua_bagian, names[0], names[1])
        else -> stringResource(
            R.string.dashboard_participants_short,
            names[0],
            names[1],
            names.size - 2
        )
    }
}

@Composable
private fun statusJadwalLabel(status: String): String {
    return when (status) {
        KonstantaStatus.JADWAL_TERJADWAL -> stringResource(R.string.jadwal_status_terjadwal)
        KonstantaStatus.JADWAL_SELESAI -> stringResource(R.string.jadwal_status_selesai)
        KonstantaStatus.JADWAL_DIBATALKAN -> stringResource(R.string.jadwal_status_dibatalkan)
        else -> status
    }
}

@Composable
private fun shiftLabelOf(shift: String?): String {
    return when (shift) {
        KonstantaStatus.SHIFT_1 -> stringResource(R.string.jadwal_shift_1)
        KonstantaStatus.SHIFT_2 -> stringResource(R.string.jadwal_shift_2)
        else -> shift.orEmpty()
    }
}

@Composable
private fun roleLabel(role: String?): String {
    return when (role) {
        Roles.KETUA_RT -> stringResource(R.string.role_ketua_rt)
        Roles.WARGA -> stringResource(R.string.role_warga)
        else -> role.orEmpty()
    }
}

private fun parseTanggal(tanggal: String?): LocalDate? {
    return runCatching { LocalDate.parse(tanggal) }.getOrNull()
}

private fun formatShortDate(tanggal: String?): String {
    val parsed = parseTanggal(tanggal) ?: return tanggal.orEmpty()
    return parsed.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID")))
}

private fun formatDayNum(tanggal: String?): String {
    return parseTanggal(tanggal)?.dayOfMonth?.toString().orEmpty()
}

private fun formatMonthShort(tanggal: String?): String {
    val parsed = parseTanggal(tanggal) ?: return ""
    return parsed.format(DateTimeFormatter.ofPattern("MMM", Locale("id", "ID")))
        .uppercase(Locale("id", "ID"))
}

private fun formatTime(dateTime: String?): String {
    val value = dateTime.orEmpty()
    return if (value.length >= 16) value.substring(11, 16) else value
}
