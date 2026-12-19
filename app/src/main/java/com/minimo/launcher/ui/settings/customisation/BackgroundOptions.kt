package com.minimo.launcher.ui.settings.customisation

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.minimo.launcher.R
import com.minimo.launcher.data.WallpaperSource
import com.minimo.launcher.ui.main.Aurora

@Composable
internal fun BackgroundOptions(state: CustomisationState, viewModel: CustomisationViewModel) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) viewModel.importPhoto(uri)
    }
    fun pickPhoto() {
        try {
            picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.bg_load_error, Toast.LENGTH_LONG).show()
        }
    }
    LaunchedEffect(state.photoError) {
        if (state.photoError) {
            Toast.makeText(context, R.string.bg_load_error, Toast.LENGTH_LONG).show()
            viewModel.clearPhotoError()
        }
    }

    val source = state.wallpaperSource
    val hasPhoto = state.photoVersion > 0
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(stringResource(R.string.focus_background), style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WallpaperSource.entries.forEach { option ->
                val selected = option == source && (state.enableWallpaper || state.enableWallpaperOnDrawer)
                val shape = RoundedCornerShape(14.dp)
                val label = when (option) {
                    WallpaperSource.Phone -> R.string.bg_phone
                    WallpaperSource.Photo -> R.string.bg_photo
                    WallpaperSource.Aurora -> R.string.bg_aurora
                }
                Box(
                    modifier = Modifier.weight(1f).clip(shape)
                        .background(if (selected) colors.secondaryContainer else colors.surfaceVariant)
                        .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
                        .selectable(selected, enabled = !state.importingPhoto, role = Role.RadioButton) {
                            if (option == WallpaperSource.Photo && !hasPhoto) pickPhoto()
                            else viewModel.chooseBackground(option)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (option == WallpaperSource.Aurora) {
                        Aurora(Modifier.matchParentSize(), animate = false)
                    }
                    Text(
                        text = stringResource(label),
                        modifier = Modifier.padding(vertical = 18.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            option == WallpaperSource.Aurora -> Color.White
                            selected -> colors.onSecondaryContainer
                            else -> colors.onSurfaceVariant
                        }
                    )
                }
            }
        }

        val details = when {
            state.importingPhoto -> R.string.bg_loading
            source == WallpaperSource.Photo -> R.string.bg_photo_details
            source == WallpaperSource.Aurora -> R.string.bg_aurora_details
            else -> R.string.bg_phone_details
        }
        Text(stringResource(details), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        if (!state.importingPhoto && source == WallpaperSource.Phone &&
            (state.enableWallpaper || state.enableWallpaperOnDrawer) && !state.setWallpaperToThemeColor
        ) {
            TextButton(onClick = { openLivePicker(context) }) {
                Text(stringResource(R.string.bg_pick_live))
            }
        }
        if (!state.importingPhoto && source == WallpaperSource.Photo) {
            Row {
                TextButton(onClick = ::pickPhoto) {
                    Text(stringResource(if (hasPhoto) R.string.bg_change_photo else R.string.bg_pick_photo))
                }
                if (hasPhoto) {
                    TextButton(onClick = viewModel::removePhoto) { Text(stringResource(R.string.bg_remove_photo)) }
                }
            }
        }
    }
}

private fun openLivePicker(context: Context) {
    for (action in listOf(
        WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER,
        Intent.ACTION_SET_WALLPAPER
    )) {
        try {
            context.startActivity(Intent(action))
            return
        } catch (_: ActivityNotFoundException) {
            // Some vendors only expose their general wallpaper picker.
        } catch (_: SecurityException) {
            // Skip vendor-only activities.
        }
    }
    Toast.makeText(context, R.string.bg_picker_error, Toast.LENGTH_LONG).show()
}
