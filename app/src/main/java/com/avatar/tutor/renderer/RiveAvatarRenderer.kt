package com.avatar.tutor.renderer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.rive.Fit
import app.rive.Result
import app.rive.Rive
import app.rive.RiveFileSource
import app.rive.ViewModelSource
import app.rive.rememberArtboard
import app.rive.rememberRiveFile
import app.rive.rememberRiveWorker
import app.rive.rememberStateMachine
import app.rive.rememberViewModelInstance
import com.avatar.tutor.core.AvatarFrame

@Composable
fun RiveAvatarRenderer(
    frame: AvatarFrame,
    modifier: Modifier = Modifier,
    config: RiveAvatarConfig = RiveAvatarConfig.Default
) {
    val riveWorker = rememberRiveWorker()
    val riveFileResult = rememberRiveFile(
        RiveFileSource.RawRes.from(config.riveResource),
        riveWorker
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (riveFileResult) {
            is Result.Loading -> CircularProgressIndicator(color = Color(0xFF4A90D9))
            is Result.Error -> Text(
                text = "Rive load failed — switch to Compose renderer",
                color = Color(0xFF94A3B8)
            )
            is Result.Success -> {
                val riveFile = riveFileResult.value
                val artboard = config.artboardName?.let { rememberArtboard(riveFile, it) }
                val stateMachine = when {
                    artboard != null && config.stateMachineName != null ->
                        rememberStateMachine(artboard, config.stateMachineName)
                    artboard != null -> null
                    config.stateMachineName != null -> null
                    else -> null
                }

                val vmiSource = config.viewModelName?.let { ViewModelSource.Named(it).defaultInstance() }
                val vmi = if (vmiSource != null) {
                    rememberViewModelInstance(riveFile, vmiSource)
                } else {
                    rememberViewModelInstance(riveFile)
                }

                LaunchedEffect(frame) {
                    RiveAvatarBridge.applyFrame(vmi, frame, config)
                }

                Rive(
                    file = riveFile,
                    artboard = artboard,
                    stateMachine = stateMachine,
                    viewModelInstance = vmi,
                    fit = Fit.Contain(),
                    playing = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { contentDescription = "Rive tutor avatar" }
                )
            }
        }
    }
}
