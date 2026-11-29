package com.example.pawmate.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pawmate.ui.theme.*

enum class PawButtonType {
    PRIMARY,
    ACCENT,
    OUTLINE,
    DANGER
}

@Composable
fun PawButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: PawButtonType = PawButtonType.PRIMARY,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val backgroundColor = when (type) {
        PawButtonType.PRIMARY -> PawPrimary
        PawButtonType.ACCENT -> PawAccent
        PawButtonType.OUTLINE -> PawSurface
        PawButtonType.DANGER -> Color(0xFFBA1A1A)
    }

    val contentColor = when (type) {
        PawButtonType.PRIMARY -> Color.White
        PawButtonType.ACCENT -> PawTextPrimary
        PawButtonType.OUTLINE -> PawTextPrimary
        PawButtonType.DANGER -> Color.White
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),

        enabled = enabled && !isLoading,

        shape = RoundedCornerShape(16.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor,
            disabledContainerColor = PawBorder,
            disabledContentColor = PawTextSecondary
        ),

        border = if (type == PawButtonType.OUTLINE) {
            BorderStroke(1.dp, PawBorder)
        } else {
            null
        },

        contentPadding = PaddingValues(
            horizontal = 24.dp,
            vertical = 12.dp
        )
    ) {
        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = PawPrimary,
                    strokeWidth = 2.dp
                )

                Text(
                    text = "Mohon tunggu...",
                    style = MaterialTheme.typography.labelLarge
                )
            } else {
                leadingIcon?.invoke()

                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}