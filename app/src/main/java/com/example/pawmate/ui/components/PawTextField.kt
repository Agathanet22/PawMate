package com.example.pawmate.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.pawmate.ui.theme.*

@Composable
fun PawTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    var passwordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PawTextPrimary
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),

            enabled = enabled,
            singleLine = singleLine,
            isError = isError,

            textStyle = MaterialTheme.typography.bodyMedium,

            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PawTextSecondary
                )
            },

            leadingIcon = leadingIcon,

            trailingIcon = if (isPassword) {
                {
                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        },
                        enabled = enabled
                    ) {
                        Text(
                            text = if (passwordVisible) {
                                "Sembunyikan"
                            } else {
                                "Lihat"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = PawPrimary
                        )
                    }
                }
            } else {
                null
            },

            visualTransformation =
                if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },

            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) {
                    KeyboardType.Password
                } else {
                    keyboardType
                }
            ),

            shape = RoundedCornerShape(14.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PawSurface,
                unfocusedContainerColor = PawSurface,
                disabledContainerColor = PawSurface,
                errorContainerColor = PawSurface,

                focusedBorderColor = PawPrimary,
                unfocusedBorderColor = PawBorder,

                focusedTextColor = PawTextPrimary,
                unfocusedTextColor = PawTextPrimary,

                cursorColor = PawPrimary,

                focusedLeadingIconColor = PawPrimary,
                unfocusedLeadingIconColor = PawTextSecondary
            )
        )

        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}