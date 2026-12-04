package com.xaser.note

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Toast'u olmayan platformlar (iOS) için ekran altı mesaj balonu */
object Messages {
    internal var text by mutableStateOf<String?>(null)
    internal var long by mutableStateOf(false)
    internal var serial by mutableStateOf(0)

    fun show(t: String, isLong: Boolean) { text = t; long = isLong; serial++ }
}

/** Uygulama kökünde bir kez çağrılır; [Messages.show] ile verilen yazıyı kısa süre gösterir */
@Composable
fun MessageHost() {
    val t = Messages.text
    LaunchedEffect(Messages.serial) {
        if (t != null) { delay(if (Messages.long) 3500 else 2000); Messages.text = null }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(t != null, enter = fadeIn(), exit = fadeOut()) {
            Text(
                t ?: "", color = Color.White, fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 48.dp).widthIn(max = 520.dp).clip(RoundedCornerShape(22.dp))
                    .background(Color(0xE6323232)).padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}
