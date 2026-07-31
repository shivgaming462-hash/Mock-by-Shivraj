package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassDarkCanvas
import com.example.ui.theme.GlassLightCanvas
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.TealDark
import com.example.ui.theme.TealGlow

// Spring animation specs for fluid OriginOS / iOS physics felt interactions
val PhysicsSpringSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessLow
)

val GentleSpringSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium
)

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bgGradient = if (isDark) {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFF2A2D7C),
                Color(0xFF131638),
                GlassDarkCanvas
            ),
            radius = 1600f
        )
    } else {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFFE8EAF6),
                Color(0xFFE0F2F1),
                GlassLightCanvas
            ),
            radius = 1600f
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
    ) {
        // Subtle ambient blur circles in background for frosted glass depth
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationX = -120f
                    translationY = -120f
                }
                .blur(80.dp)
                .background(
                    if (isDark) Color(0x3300BFA5) else Color(0x223F51B5),
                    shape = RoundedCornerShape(300.dp)
                )
        )

        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationX = 300f
                    translationY = 600f
                }
                .blur(90.dp)
                .background(
                    if (isDark) Color(0x223F51B5) else Color(0x2200BFA5),
                    shape = RoundedCornerShape(300.dp)
                )
        )

        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    borderGlow: Boolean = false,
    glowColor: Color = TealGlow,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.96f else 1f,
        animationSpec = PhysicsSpringSpec,
        label = "glassCardScale"
    )

    val surfaceColor = if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color.White.copy(alpha = 0.65f)
    }

    val borderBrush = if (borderGlow) {
        Brush.linearGradient(
            colors = listOf(glowColor, glowColor.copy(alpha = 0.3f), Color.Transparent)
        )
    } else {
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(GlassBorderDark, GlassBorderDark.copy(alpha = 0.1f))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(GlassBorderLight, GlassBorderLight.copy(alpha = 0.2f))
            )
        }
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(surfaceColor)
            .border(
                border = BorderStroke(1.2.dp, borderBrush),
                shape = shape
            )
            .then(clickableModifier)
    ) {
        content()
    }
}

@Composable
fun GlassButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isSecondary: Boolean = false,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = PhysicsSpringSpec,
        label = "buttonScale"
    )

    val isDark = isSystemInDarkTheme()

    val bgBrush = if (!enabled) {
        Brush.linearGradient(colors = listOf(Color.Gray.copy(alpha = 0.3f), Color.Gray.copy(alpha = 0.2f)))
    } else if (isSecondary) {
        Brush.linearGradient(
            colors = if (isDark) listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.08f))
            else listOf(Color.White.copy(alpha = 0.8f), Color.White.copy(alpha = 0.5f))
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF00BFA5),
                Color(0xFF3F51B5)
            )
        )
    }

    val textColor = if (!enabled) {
        Color.Gray
    } else if (isSecondary) {
        MaterialTheme.colorScheme.onSurface
    } else {
        Color.White
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .background(bgBrush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.5f),
                        Color.White.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        androidx.compose.material3.Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
        )
    }
}
