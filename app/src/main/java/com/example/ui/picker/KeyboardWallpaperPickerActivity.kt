package com.example.ui.picker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.launch

/**
 * Lightweight transparent helper Activity using Android's zero-permission Photo Picker
 * (ActivityResultContracts.PickVisualMedia) so users can pick a gallery wallpaper directly
 * from inside the IME customization drawer or Companion App.
 */
class KeyboardWallpaperPickerActivity : ComponentActivity() {

    private val pickMediaLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            finish()
            return@registerForActivityResult
        }

        lifecycleScope.launch {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val savedPath = WallpaperHelper.savePickedImageToInternalStorage(
                context = applicationContext,
                uri = uri
            )
            if (!savedPath.isNullOrBlank()) {
                SettingsRepository(applicationContext).setWallpaperPath(savedPath)
            } else {
                SettingsRepository(applicationContext).setWallpaperPath(uri.toString())
            }
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            pickMediaLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
}
