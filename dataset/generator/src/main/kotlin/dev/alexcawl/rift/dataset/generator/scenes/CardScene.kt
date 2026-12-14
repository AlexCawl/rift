package dev.alexcawl.rift.dataset.generator.scenes

import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.domain.components.box
import dev.alexcawl.rift.dataset.domain.components.card
import dev.alexcawl.rift.dataset.domain.components.child
import dev.alexcawl.rift.dataset.domain.components.column
import dev.alexcawl.rift.dataset.domain.components.icon
import dev.alexcawl.rift.dataset.domain.components.image
import dev.alexcawl.rift.dataset.domain.components.text

fun cardScene(): UiScene = scene {
    box("root") {
        style = UiStyle(
            width = UiDimension.Fill,
            height = UiDimension.Fill,
            padding = PaddingValues(24.dp),
            background = Color(0xFFF9FAFC)
        )
        child {
            card("card") {
                style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(280.dp))
                color = Color(0xFFEDF2FA)
                child {
                    column("body") {
                        style = UiStyle(width = UiDimension.Fill, padding = PaddingValues(16.dp))
                        arrangement = Arrangement.spacedBy(12.dp)
                        child {
                            image("cover") {
                                style = UiStyle(
                                    width = UiDimension.Fill,
                                    height = UiDimension.Fixed(112.dp)
                                )
                                asset = R.drawable.rift_mountain
                                contentScale = ContentScale.Crop
                            }
                        }
                        child {
                            text("title") {
                                text = "Weekend in the mountains"
                                color = Color(0xFF202124)
                                fontSize = 20.sp
                            }
                        }
                        child {
                            text("description") {
                                text = "A quiet place to explore."
                                color = Color(0xFF454A52)
                            }
                        }
                        child {
                            icon("favorite") {
                                asset = R.drawable.rift_star
                                tint = Color(0xFF2459A6)
                            }
                        }
                    }
                }
            }
        }
    }
}
