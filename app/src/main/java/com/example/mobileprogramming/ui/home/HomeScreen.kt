package com.example.mobileprogramming.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileprogramming.R
import com.example.mobileprogramming.data.model.ServiceCategory
import com.example.mobileprogramming.data.repository.DemoQueueServices
import com.example.mobileprogramming.ui.components.QueueTopBar
import com.example.mobileprogramming.ui.components.ServiceCard
import com.example.mobileprogramming.ui.components.categoryLabel
import com.example.mobileprogramming.ui.theme.MobileprogrammingTheme

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    waitingTicketsCount: Int,
    onServiceClick: ((String) -> Unit)?,
    onRefresh: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (ServiceCategory?) -> Unit,
    onOpenOnlyChange: (Boolean) -> Unit,
    onResetFilters: () -> Unit,
    onExploreClick: () -> Unit,
    onTicketsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    val error = uiState.error

    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        topBar = {
            Surface {
                Column {
                    QueueTopBar(
                        title = stringResource(R.string.app_name),
                        actions = {
                            if (!uiState.isLoading && error == null) {
                                IconButton(onClick = onRefresh) {
                                    Icon(
                                        Icons.Filled.Refresh,
                                        contentDescription = stringResource(R.string.home_refresh)
                                    )
                                }
                            }
                            IconButton(onClick = onProfileClick) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = stringResource(R.string.profile_title)
                                )
                            }
                        }
                    )
                    ServiceSearchField(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HomeHeader(
                    waitingTicketsCount = waitingTicketsCount,
                    onExploreClick = onExploreClick,
                    onTicketsClick = onTicketsClick
                )
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.home_places_nearby),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.home_demo_data),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            item {
                ServiceFilters(
                    uiState = uiState,
                    onCategoryChange = onCategoryChange,
                    onOpenOnlyChange = onOpenOnlyChange,
                    onResetFilters = onResetFilters
                )
            }

            if (uiState.isLoading) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val message = if (uiState.isRefreshing) {
                            R.string.home_refreshing
                        } else {
                            R.string.home_loading
                        }
                        Text(stringResource(message))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            } else if (error != null) {
                item {
                    Column {
                        val message = when (error) {
                            HomeLoadError.SERVICES_LOAD_FAILED -> R.string.home_load_error
                            HomeLoadError.SERVICES_REFRESH_FAILED -> R.string.home_refresh_error
                        }
                        Text(stringResource(message), color = MaterialTheme.colorScheme.error)
                        Button(onClick = onRefresh) {
                            Text(stringResource(R.string.home_retry))
                        }
                    }
                }
            }

            if (
                uiState.services.isEmpty() && !uiState.isInitialLoading &&
                (error == null || uiState.hasUnfilteredServices)
            ) {
                item {
                    if (uiState.hasUnfilteredServices) {
                        Column {
                            Text(stringResource(R.string.home_no_search_results))
                            if (uiState.searchQuery.isNotBlank()) {
                                TextButton(onClick = { onSearchQueryChange("") }) {
                                    Text(stringResource(R.string.home_clear_search))
                                }
                            }
                        }
                    } else {
                        Text(stringResource(R.string.home_no_services))
                    }
                }
            }

            items(uiState.services, key = { service -> service.id }) { service ->
                ServiceCard(
                    service = service,
                    onClick = onServiceClick?.let { callback -> { callback(service.id) } }
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
    waitingTicketsCount: Int,
    onExploreClick: () -> Unit,
    onTicketsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.home_header_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.home_header_message),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(
                    icon = Icons.Filled.Search,
                    label = stringResource(R.string.home_explore),
                    onClick = onExploreClick,
                    modifier = Modifier.weight(1f)
                )
                QuickAction(
                    icon = Icons.AutoMirrored.Filled.List,
                    label = if (waitingTicketsCount > 0) {
                        stringResource(R.string.home_my_tickets_count, waitingTicketsCount)
                    } else {
                        stringResource(R.string.home_my_tickets)
                    },
                    onClick = onTicketsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ServiceFilters(
    uiState: HomeUiState,
    onCategoryChange: (ServiceCategory?) -> Unit,
    onOpenOnlyChange: (Boolean) -> Unit,
    onResetFilters: () -> Unit
) {
    val categoryScroll = rememberScrollState()

    LaunchedEffect(uiState.selectedCategory) {
        if (uiState.selectedCategory == null) categoryScroll.scrollTo(0)
    }

    Column {
        Row(
            modifier = Modifier.horizontalScroll(categoryScroll).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = uiState.selectedCategory == null,
                onClick = { onCategoryChange(null) },
                label = { Text(stringResource(R.string.home_category_all)) }
            )
            ServiceCategory.entries.forEach { category ->
                FilterChip(
                    selected = uiState.selectedCategory == category,
                    onClick = { onCategoryChange(category) },
                    label = { Text(stringResource(categoryLabel(category))) }
                )
            }
        }

        val openOnlyLabel = stringResource(R.string.home_open_only)
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = openOnlyLabel,
                modifier = Modifier.weight(1f).clearAndSetSemantics {}
            )
            Switch(
                checked = uiState.openOnly,
                onCheckedChange = onOpenOnlyChange,
                modifier = Modifier.semantics { contentDescription = openOnlyLabel }
            )
        }

        if (uiState.hasActiveFilters) {
            TextButton(onClick = onResetFilters) {
                Text(stringResource(R.string.home_reset_filters))
            }
        }
    }
}

@Composable
private fun ServiceSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        label = { Text(stringResource(R.string.home_search_services)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(R.string.home_clear_search)
                    )
                }
            }
        }
    )
}

@Preview(name = "Services", showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun HomeScreenPreview() = PreviewHomeScreen(
    HomeUiState(services = DemoQueueServices.services, isLoading = false)
)

@Preview(name = "No matches", showBackground = true, widthDp = 320, heightDp = 600)
@Composable
private fun HomeScreenNoResultsPreview() = PreviewHomeScreen(
    HomeUiState(
        isLoading = false,
        searchQuery = "Burger",
        selectedCategory = ServiceCategory.FOOD,
        openOnly = true,
        hasUnfilteredServices = true
    )
)

@Preview(name = "Loading", showBackground = true, widthDp = 360, heightDp = 540)
@Composable
private fun HomeScreenLoadingPreview() = PreviewHomeScreen(HomeUiState())

@Preview(name = "Empty source", showBackground = true, widthDp = 360, heightDp = 540)
@Composable
private fun HomeScreenEmptyPreview() = PreviewHomeScreen(HomeUiState(isLoading = false))

@Preview(name = "Load error", showBackground = true, widthDp = 360, heightDp = 540)
@Composable
private fun HomeScreenLoadErrorPreview() = PreviewHomeScreen(
    HomeUiState(isLoading = false, error = HomeLoadError.SERVICES_LOAD_FAILED)
)

@Preview(name = "Refreshing", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun HomeScreenRefreshingPreview() = PreviewHomeScreen(
    HomeUiState(services = DemoQueueServices.services.take(1))
)

@Preview(name = "Refresh error", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun HomeScreenRefreshErrorPreview() = PreviewHomeScreen(
    HomeUiState(
        services = DemoQueueServices.services.take(1),
        isLoading = false,
        error = HomeLoadError.SERVICES_REFRESH_FAILED
    )
)

@Composable
private fun PreviewHomeScreen(uiState: HomeUiState) {
    MobileprogrammingTheme {
        HomeScreen(
            uiState = uiState,
            waitingTicketsCount = 1,
            onServiceClick = null,
            onRefresh = {},
            onSearchQueryChange = {},
            onCategoryChange = {},
            onOpenOnlyChange = {},
            onResetFilters = {},
            onExploreClick = {},
            onTicketsClick = {},
            onProfileClick = {}
        )
    }
}
