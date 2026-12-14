package dev.alexcawl.rift.dataset.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.painterResource
import dev.alexcawl.rift.dataset.domain.components.UiIcon

@Composable
internal fun RenderIcon(element: UiIcon, modifier: Modifier) {
    Icon(
        painter = painterResource(element.asset),
        contentDescription = element.contentDescription,
        modifier = modifier,
        tint = element.tint.takeOrElse { LocalContentColor.current },
    )
}
