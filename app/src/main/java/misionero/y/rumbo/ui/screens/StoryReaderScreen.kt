package misionero.y.rumbo.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import misionero.y.rumbo.data.UserPrefsState
import misionero.y.rumbo.model.MissionStory
import misionero.y.rumbo.model.ReaderTheme
import misionero.y.rumbo.ui.components.imageOutlineColor
import misionero.y.rumbo.ui.components.pressScale
import misionero.y.rumbo.ui.components.storyPhotoRes
import misionero.y.rumbo.ui.theme.DarkCanvas
import misionero.y.rumbo.ui.theme.DarkDivider
import misionero.y.rumbo.ui.theme.DarkInk
import misionero.y.rumbo.ui.theme.DarkInkMuted
import misionero.y.rumbo.ui.theme.DarkSubtle
import misionero.y.rumbo.ui.theme.ForestAccent
import misionero.y.rumbo.ui.theme.ForestAccentLight
import misionero.y.rumbo.ui.theme.LightCanvas
import misionero.y.rumbo.ui.theme.LightDivider
import misionero.y.rumbo.ui.theme.LightInk
import misionero.y.rumbo.ui.theme.LightInkMuted
import misionero.y.rumbo.ui.theme.LightSubtle
import misionero.y.rumbo.ui.theme.SepiaCanvas
import misionero.y.rumbo.ui.theme.SepiaInk
import misionero.y.rumbo.ui.theme.SepiaInkMuted
import misionero.y.rumbo.ui.theme.SepiaSubtle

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
    val markInteraction = remember { MutableInteractionSource() }

    LaunchedEffect(story.id) {
        scrollState.scrollTo(0)
    }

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

    val isDarkReader = userPrefs.readerTheme == ReaderTheme.DARK
    val bgColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> LightCanvas
        ReaderTheme.SEPIA -> SepiaCanvas
        ReaderTheme.DARK -> DarkCanvas
    }
    val subtleColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> LightSubtle
        ReaderTheme.SEPIA -> SepiaSubtle
        ReaderTheme.DARK -> DarkSubtle
    }
    val textColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> LightInk
        ReaderTheme.SEPIA -> SepiaInk
        ReaderTheme.DARK -> DarkInk
    }
    val mutedColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> LightInkMuted
        ReaderTheme.SEPIA -> SepiaInkMuted
        ReaderTheme.DARK -> DarkInkMuted
    }
    val dividerColor = when (userPrefs.readerTheme) {
        ReaderTheme.LIGHT -> LightDivider
        ReaderTheme.SEPIA -> SepiaInkMuted.copy(alpha = 0.22f)
        ReaderTheme.DARK -> DarkDivider
    }
    val accentColor = if (isDarkReader) ForestAccentLight else ForestAccent
    val progress = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Semana ${story.weekNumber} · ${story.dateLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = mutedColor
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
                                append("Relato Misionero — ${story.dateLabel} (${story.country})\n")
                                append("«${story.title}»\n\n")
                                if (story.summary.isNotBlank()) {
                                    append("${story.summary}\n\n")
                                }
                                if (story.videoUrl.isNotBlank()) {
                                    append("Video Mission Spotlight: ${story.videoUrl}\n")
                                }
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
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = accentColor,
                    trackColor = dividerColor
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Title leads directly
            Text(
                text = story.title,
                style = MaterialTheme.typography.headlineMedium,
                color = textColor,
                lineHeight = 33.sp
            )

            // Protagonist + portrait + metadata row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                storyPhotoRes(story.weekNumber)?.let { photo ->
                    Image(
                        painter = painterResource(id = photo),
                        contentDescription = story.protagonist,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, imageOutlineColor(isDarkReader), RoundedCornerShape(8.dp))
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = buildString {
                            if (story.protagonist.isNotBlank()) {
                                append(story.protagonist)
                                append(" · ")
                            }
                            append(story.country)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor
                    )
                    Text(
                        text = buildString {
                            append("Sábado ${story.dateLabel} · ${story.estimatedMinutes} min de lectura")
                            if (story.isThirteenthSabbath) append(" · 13.º Sábado")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = mutedColor
                    )
                }
            }

            // Inline video bar (clean, restrained)
            if (story.videoUrl.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(subtleColor)
                        .clickable {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(story.videoUrl)))
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Ver video oficial de Mission Spotlight",
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = dividerColor)

            // Long-form serif story paragraphs
            story.paragraphs.forEach { paragraph ->
                Text(
                    text = paragraph,
                    fontFamily = FontFamily.Serif,
                    fontSize = userPrefs.fontSizeSp.sp,
                    lineHeight = (userPrefs.fontSizeSp * 1.68f).sp,
                    color = textColor
                )
            }

            // Cápsula informativa on subtle surface
            if (story.fastFacts.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(subtleColor)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Cápsula informativa",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    story.fastFacts.forEach { fact ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "·",
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = fact,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = (userPrefs.fontSizeSp - 3f).coerceAtLeast(13f).sp,
                                lineHeight = ((userPrefs.fontSizeSp - 3f).coerceAtLeast(13f) * 1.48f).sp,
                                color = mutedColor
                            )
                        }
                    }
                }
            }

            // Offering note
            if (story.offeringNote.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Ofrenda misionera",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                    Text(
                        text = story.offeringNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedColor,
                        lineHeight = 21.sp
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = dividerColor)

            // Mark as read button
            Button(
                onClick = onToggleRead,
                interactionSource = markInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRead) subtleColor else accentColor,
                    contentColor = if (isRead) textColor else Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(markInteraction)
            ) {
                Icon(
                    imageVector = if (isRead) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isRead) accentColor else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRead) "Marcado como leído" else "Marcar como leído",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Prev / Next navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (previousStory != null) {
                    OutlinedButton(
                        onClick = { onNavigateToStory(previousStory.id) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Semana ${previousStory.weekNumber}")
                    }
                }
                if (nextStory != null) {
                    OutlinedButton(
                        onClick = { onNavigateToStory(nextStory.id) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Semana ${nextStory.weekNumber}")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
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
                    style = MaterialTheme.typography.titleLarge
                )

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
                        OutlinedButton(
                            onClick = onDecreaseFont,
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("A-") }
                        OutlinedButton(
                            onClick = onIncreaseFont,
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("A+") }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Fondo del lector",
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
