package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.domain.components.*

internal val sceneFixture = scene {
    box("root") {
        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fill, background = Color(0xFFFFFFFF))
        child {
            column("column") {
                style = UiStyle(
                    width = UiDimension.Fixed(320.dp),
                    padding = PaddingValues(8.dp),
                    offsetX = 16.dp,
                    offsetY = 24.dp,
                    background = Color.White,
                )
                arrangement = Arrangement.spacedBy(12.dp)
                child {
                    card("card") {
                        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(240.dp))
                        color = Color(0xFFE0EAE5)
                        child {
                            column("contents") {
                                style = UiStyle(width = UiDimension.Fill, padding = PaddingValues(12.dp))
                                arrangement = Arrangement.spacedBy(8.dp)
                                child {
                                    image("photo") {
                                        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(80.dp))
                                        asset = R.drawable.rift_mountain
                                        contentScale = ContentScale.Crop
                                    }
                                }
                                child {
                                    row("heading") {
                                        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(32.dp))
                                        arrangement = Arrangement.spacedBy(8.dp)
                                        alignment = Alignment.CenterVertically
                                        child {
                                            icon("icon") {
                                                style = UiStyle(width = UiDimension.Fixed(24.dp), height = UiDimension.Fixed(24.dp))
                                                asset = R.drawable.rift_star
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
                                        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(48.dp))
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
                        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(60.dp))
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
                        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(80.dp), background = Color(0xFFECEFF1))
                        alignment = Alignment.Center
                        child {
                            text("centered") {
                                style = UiStyle(padding = PaddingValues(4.dp), background = Color(0xFF254D43), clip = RoundedCornerShape(8.dp))
                                text = "Center"
                                color = Color(0xFFFFFFFF)
                            }
                        }
                    }
                }
                child {
                    card("empty") {
                        style = UiStyle(width = UiDimension.Fill, height = UiDimension.Fixed(24.dp))
                        color = Color(0xFFB33D3D)
                        shape = RectangleShape
                    }
                }
                child {
                    box("clipper") {
                        style = UiStyle(width = UiDimension.Fixed(60.dp), height = UiDimension.Fixed(40.dp), clip = RectangleShape)
                        child {
                            box("overflow") {
                                style = UiStyle(width = UiDimension.Fixed(40.dp), height = UiDimension.Fixed(30.dp), offsetX = 48.dp, offsetY = 20.dp, background = Color(0xFF0000FF))
                            }
                        }
                    }
                }
            }
        }
        child {
            button("tiny-button") {
                style = UiStyle(width = UiDimension.Fixed(12.dp), height = UiDimension.Fixed(12.dp), offsetX = 340.dp, offsetY = 760.dp)
                contentPadding = PaddingValues(0.dp)
                color = Color(0xFFFF0000)
                shape = RectangleShape
            }
        }
    }
}
