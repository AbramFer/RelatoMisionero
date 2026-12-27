package misionero.y.rumbo.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import misionero.y.rumbo.data.UserPrefsState
import misionero.y.rumbo.model.MissionStory
import misionero.y.rumbo.model.ReaderTheme
import misionero.y.rumbo.ui.theme.AmberAccent
import misionero.y.rumbo.ui.theme.DarkBackground
import misionero.y.rumbo.ui.theme.DarkInk
import misionero.y.rumbo.ui.theme.DarkInkSecondary
import misionero.y.rumbo.ui.theme.DarkSurface
import misionero.y.rumbo.ui.theme.InkPrimary
import misionero.y.rumbo.ui.theme.InkSecondary
import misionero.y.rumbo.ui.theme.NavyPrimary
import misionero.y.rumbo.ui.theme.SepiaBackground
import misionero.y.rumbo.ui.theme.SepiaInk
import misionero.y.rumbo.ui.theme.SepiaInkSecondary
import misionero.y.rumbo.ui.theme.SepiaSurface
import misionero.y.rumbo.ui.theme.SuccessGreen
import misionero.y.rumbo.ui.theme.WarmPaper
import misionero.y.rumbo.ui.theme.WarmSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryReaderScreen(
    story: MissionStory,
    previousStory: MissionStory?,
    nextStory: MissionStory?,
    userPrefs: UserPrefsState,
    onBack: () -> Unit,
    onNavigateToStory: (String) -> Unit,
    onToggleRead: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onSelectTheme: (ReaderTheme) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var showAppearanceSheet by remember { mutableStateOf(false) }
    val isRead = story.id in userPrefs.readStoryIds

    LaunchedEffect(story.id) {
        scrollState.scrollTo(0)
    }

    // Keep screen on while reading at the church pulpit if enabled
    DisposableEffect(userPrefs.keepScreenOn) {
        val window = (context as? Activity)?.window
        if (userPrefs.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val bgColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> WarmPaper
        ReaderTheme.SEPIA -> SepiaBackground
        ReaderTheme.DARK -> DarkBackground
    }
    val cardColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> WarmSurface
        ReaderTheme.SEPIA -> SepiaSurface
        ReaderTheme.DARK -> DarkSurface
    }
    val textColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> InkPrimary
        ReaderTheme.SEPIA -> SepiaInk
        ReaderTheme.DARK -> DarkInk
    }
    val secondaryTextColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> InkSecondary
        ReaderTheme.SEPIA -> SepiaInkSecondary
        ReaderTheme.DARK -> DarkInkSecondary
    }
    val accentColor = when (userPrefs.readerTheme) {
        ReaderTheme.DARK -> Color(0xFFE9AE67)
        else -> AmberAccent
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Semana ${story.weekNumber} • ${story.dateLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        color = secondaryTextColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Volver",
                            tint = textColor
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showAppearanceSheet = true }) {
                        Icon(
                            imageVector = Icons.Outlined.TextFields,
                            contentDescription = "Ajustes de lectura",
                            tint = textColor
                        )
                    }
                    IconButton(onClick = {
                        val shareText = buildString {
                            append("📖 Relato Misionero — ${story.dateLabel}\n")
                            append("${story.flagEmoji} ${story.country}\n")
                            append("«${story.title}»\n\n")
                            if (story.summary.isNotBlank()) {
                                append("${story.summary}\n\n")
                            }
                            if (story.videoUrl.isNotBlank()) {
                                append("🎥 Video Mission Spotlight: ${story.videoUrl}\n")
                            }
                            append("\nCompartido desde la app Relato Misionero")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, story.title)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Compartir relato"))
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Compartir",
                            tint = textColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Country & Sabbath badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = accentColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${story.flagEmoji}  ${story.country}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                if (story.isThirteenthSabbath) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NavyPrimary
                    ) {
                        Text(
                            text = "13.º Sábado",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Story Title
            Text(
                text = story.title,
                style = MaterialTheme.typography.headlineMedium,
                color = textColor,
                lineHeight = 34.sp
            )

            // Protagonist & reading time
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (story.protagonist.isNotBlank()) {
                    Text(
                        text = "Protagonista: ${story.protagonist}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = secondaryTextColor
                    )
                }
                Text(
                    text = "•  ${story.estimatedMinutes} min de lectura",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryTextColor
                )
            }

            // Video card if available
            if (story.videoUrl.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(story.videoUrl)))
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircle,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(32.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Video Mission Spotlight",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                text = "Ver video oficial de esta semana",
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryTextColor
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = secondaryTextColor.copy(alpha = 0.2f))

            // Story body paragraphs
            story.paragraphs.forEach { paragraph ->
                Text(
                    text = paragraph,
                    fontFamily = FontFamily.Serif,
                    fontSize = userPrefs.fontSizeSp.sp,
                    lineHeight = (userPrefs.fontSizeSp * 1.65f).sp,
                    color = textColor
                )
            }

            // Cápsula informativa
            if (story.fastFacts.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(1.dp, secondaryTextColor.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Cápsula informativa",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                        story.fastFacts.forEach { fact ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (userPrefs.fontSizeSp - 2f).sp
                                )
                                Text(
                                    text = fact,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = (userPrefs.fontSizeSp - 2.5f).coerceAtLeast(13f).sp,
                                    lineHeight = ((userPrefs.fontSizeSp - 2.5f).coerceAtLeast(13f) * 1.45f).sp,
                                    color = secondaryTextColor
                                )
                            }
                        }
                    }
                }
            }

            // Offering note
            if (story.offeringNote.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = accentColor.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VolunteerActivism,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = story.offeringNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor,
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            // Mark as read button
            Button(
                onClick = onToggleRead,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRead) SuccessGreen else NavyPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (isRead) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRead) "Relato marcado como leído" else "Marcar relato como leído",
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Previous / Next week navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (previousStory != null) {
                    OutlinedButton(
                        onClick = { onNavigateToStory(previousStory.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sem. ${previousStory.weekNumber}")
                    }
                }
                if (nextStory != null) {
                    FilledTonalButton(
                        onClick = { onNavigateToStory(nextStory.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Sem. ${nextStory.weekNumber}")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (showAppearanceSheet) {
        ModalBottomSheet(onDismissRequest = { showAppearanceSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Ajustes de lectura",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                // Font size row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tamaño de letra (${userPrefs.fontSizeSp.toInt()} pt)",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDecreaseFont) { Text("A-") }
                        FilledTonalButton(onClick = onIncreaseFont) { Text("A+") }
                    }
                }

                // Theme selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tema del lector",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ReaderTheme.entries.forEachIndexed { idx, theme ->
                            SegmentedButton(
                                selected = userPrefs.readerTheme == theme,
                                onClick = { onSelectTheme(theme) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = ReaderTheme.entries.size
                                )
                            ) {
                                Text(theme.labelEs)
                            }
                        }
                    }
                }

                // Keep screen on toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mantener pantalla encendida",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Evita que se bloquee mientras lees en la iglesia",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = userPrefs.keepScreenOn,
                        onCheckedChange = onToggleKeepScreenOn
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
