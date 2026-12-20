
package com.tibhukebus.app.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tibhukebus.app.R
import com.tibhukebus.app.core.designsystem.theme.Spacing

private const val LOGO_ASPECT_RATIO = 1365f / 768f
private val GoogleBlue = Color(0xFF4285F4)

/** The scrolling page shared by the sign-in, sign-up and password reset screens. */
@Composable
fun AuthContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
fun AuthBackButton(onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.auth_back)
            )
        }
    }
}

@Composable
fun AuthHeader(
    subtitle: String,
    modifier: Modifier = Modifier,
    logoWidth: Dp = 220.dp
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small)
    ) {
        Image(
            painter = painterResource(R.drawable.tibhukebus_logo_transparent),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.width(logoWidth).aspectRatio(LOGO_ASPECT_RATIO),
            contentScale = ContentScale.Fit
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun OrDivider(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.auth_or),
            modifier = Modifier.padding(horizontal = Spacing.Medium),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
fun GoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        // A plain coloured "G" until the official Google logo asset is added.
        Text(
            text = "G",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = GoogleBlue
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.auth_continue_with_google),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

/** The message for a form field error, or null when the field is fine. */
@Composable
fun FieldError?.toMessage(): String? = when (this) {
    null -> null
    FieldError.Required -> stringResource(R.string.error_required)
    FieldError.InvalidEmail -> stringResource(R.string.error_invalid_email)
    FieldError.PasswordTooShort -> stringResource(R.string.error_password_short)
    FieldError.PasswordMismatch -> stringResource(R.string.error_password_mismatch)
    FieldError.InvalidPhone -> stringResource(R.string.error_invalid_phone)
}
