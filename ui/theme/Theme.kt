package hr.ferit.emanuelflorijan.emiapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun EmiAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = DenimBlue,
            secondary = DenimLight,
            background = OffWhite,
            surface = Color.White,
            onPrimary = Color.White,
            onSurface = TextDark
        ),
        content = content
    )
}