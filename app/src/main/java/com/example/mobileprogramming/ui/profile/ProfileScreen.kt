package com.example.mobileprogramming.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileprogramming.R
import com.example.mobileprogramming.data.model.UserProfile
import com.example.mobileprogramming.ui.components.QueueTopBar
import com.example.mobileprogramming.ui.components.StatCard
import com.example.mobileprogramming.ui.theme.MobileprogrammingTheme

@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val activeTickets by viewModel.activeTicketsCount.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    ProfileScreen(
        profile = profile,
        activeTicketsCount = activeTickets,
        isDarkTheme = isDarkTheme,
        onNameChange = viewModel::updateName,
        onPhoneChange = viewModel::updatePhone,
        onEmailChange = viewModel::updateEmail,
        onDarkThemeChange = viewModel::setDarkTheme,
        onResetClick = viewModel::resetSettings,
        onBackClick = onBackClick
    )
}

@Composable
fun ProfileScreen(
    profile: UserProfile,
    activeTicketsCount: Int,
    isDarkTheme: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onResetClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            QueueTopBar(
                title = stringResource(R.string.profile_title),
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.name.trim().take(1).uppercase().ifEmpty { "?" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Text(
                text = profile.name.ifBlank { stringResource(R.string.profile_your_name) },
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = profile.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.profile_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = profile.phone,
                onValueChange = onPhoneChange,
                label = { Text(stringResource(R.string.profile_phone)) },
                leadingIcon = {
                    Icon(Icons.Filled.Phone, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = profile.email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.profile_email)) },
                leadingIcon = {
                    Icon(Icons.Filled.Email, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            StatCard(
                value = activeTicketsCount.toString(),
                label = stringResource(R.string.profile_active_tickets),
                modifier = Modifier.fillMaxWidth()
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.profile_dark_theme),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.profile_saved_on_device),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onDarkThemeChange
                    )
                }
            }

            OutlinedButton(
                onClick = onResetClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.profile_reset))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun ProfileScreenPreview() {
    MobileprogrammingTheme {
        ProfileScreen(
            profile = UserProfile(
                name = "Guest",
                phone = "+7 700 000 00 00",
                email = "guest@example.com"
            ),
            activeTicketsCount = 2,
            isDarkTheme = false,
            onNameChange = {},
            onPhoneChange = {},
            onEmailChange = {},
            onDarkThemeChange = {},
            onResetClick = {},
            onBackClick = {}
        )
    }
}
