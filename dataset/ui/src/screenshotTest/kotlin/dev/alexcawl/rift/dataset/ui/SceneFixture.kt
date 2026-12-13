package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.*

internal val sceneFixture = scene {
    box("root") {
        width = UiDimension.Fill
        height = UiDimension.Fill
        background = Color(0xFFFFFFFF)
        child {
            column("column") {
                width = UiDimension.Fixed(320.dp)
                padding = PaddingValues(8.dp)
                offsetX = 16.dp
                offsetY = 24.dp
                arrangement = Arrangement.spacedBy(12.dp)
                child {
                    card("card") {
                        width = UiDimension.Fill
                        height = UiDimension.Fixed(240.dp)
                        padding = PaddingValues(12.dp)
                        color = Color(0xFFE0EAE5)
                        child {
                            column("contents") {
                                width = UiDimension.Fill
                                arrangement = Arrangement.spacedBy(8.dp)
                                child {
                                    image("photo") {
                                        asset = "photo"
                                        width = UiDimension.Fill
                                        height = UiDimension.Fixed(80.dp)
                                        contentScale = ContentScale.Crop
                                    }
                                }
                                child {
                                    row("heading") {
                                        width = UiDimension.Fill
                                        height = UiDimension.Fixed(32.dp)
                                        arrangement = Arrangement.spacedBy(8.dp)
                                        alignment = Alignment.CenterVertically
                                        child {
                                            icon("icon") {
                                                imageVector = fixtureVector
                                                width = UiDimension.Fixed(24.dp)
                                                height = UiDimension.Fixed(24.dp)
                                                tint = Color(0xFF254D43)
                                            }
                                        }
                                        child {
                                            text("title") {
                                                text = "Rift"
                                                fontWeight = FontWeight.Bold
                                            }
                                        }
                                    }
                                }
                                child {
                                    button("action") {
                                        width = UiDimension.Fill
                                        height = UiDimension.Fixed(48.dp)
                                        color = Color(0xFF254D43)
                                        contentColor = Color(0xFFFFFFFF)
                                        child {
                                            text("action-label") { text = "Save" }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                child {
                    row("controls") {
                        width = UiDimension.Fill
                        height = UiDimension.Fixed(60.dp)
                        arrangement = Arrangement.SpaceBetween
                        alignment = Alignment.CenterVertically
                        child { checkbox("checkbox-on") { checked = true } }
                        child { checkbox("checkbox-off") }
                        child { switch("switch-on") { checked = true } }
                        child { switch("switch-off") { enabled = false } }
                    }
                }
                child {
                    box("aligned") {
                        width = UiDimension.Fill
                        height = UiDimension.Fixed(80.dp)
                        background = Color(0xFFECEFF1)
                        alignment = Alignment.Center
                        child {
                            text("centered") {
                                text = "Center"
                                padding = PaddingValues(4.dp)
                                background = Color(0xFF254D43)
                                clip = RoundedCornerShape(8.dp)
                                color = Color(0xFFFFFFFF)
                            }
                        }
                    }
                }
                child {
                    card("empty") {
                        width = UiDimension.Fill
                        height = UiDimension.Fixed(24.dp)
                        color = Color(0xFFB33D3D)
                        shape = RectangleShape
                    }
                }
                child {
                    box("clipper") {
                        width = UiDimension.Fixed(60.dp)
                        height = UiDimension.Fixed(40.dp)
                        clip = RectangleShape
                        child {
                            box("overflow") {
                                width = UiDimension.Fixed(40.dp)
                                height = UiDimension.Fixed(30.dp)
                                offsetX = 48.dp
                                offsetY = 20.dp
                                background = Color(0xFF0000FF)
                            }
                        }
                    }
                }
            }
        }
        child {
            button("tiny-button") {
                width = UiDimension.Fixed(12.dp)
                height = UiDimension.Fixed(12.dp)
                padding = PaddingValues(0.dp)
                offsetX = 340.dp
                offsetY = 760.dp
                color = Color(0xFFFF0000)
                shape = RectangleShape
            }
        }
    }
}
