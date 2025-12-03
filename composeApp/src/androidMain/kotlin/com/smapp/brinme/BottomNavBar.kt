package com.smapp.brinme

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.google.android.gms.common.util.CollectionUtils.listOf
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.post
import brinme.composeapp.generated.resources.profile
import brinme.composeapp.generated.resources.deliveries
import brinme.composeapp.generated.resources.search
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource


@Composable
fun BottomNavBar(pagerState: PagerState) {
    val coroutineScope = rememberCoroutineScope()

    data class TabItem(val title: String, val icon: ImageVector)

    val tabs = listOf(
        TabItem(stringResource(Res.string.search), Icons.Default.Search),
        TabItem(stringResource(Res.string.post), Icons.Default.Add),
        TabItem(stringResource(Res.string.deliveries), Icons.Outlined.NorthEast),
        TabItem(stringResource(Res.string.profile), Icons.Outlined.Person)
    )

    NavigationBar(
        modifier = Modifier
            .height(72.dp)
            .shadow(20.dp),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        tabs.forEachIndexed { index, tabItem ->
            NavigationBarItem(
                icon = {
                    Icon(
                        tabItem.icon,
                        contentDescription = null
                    )  },
                label = {
                    Text(
                        text = tabItem.title,
                        style = MaterialTheme.typography.displaySmall
                    ) },
                selected = pagerState.currentPage == index,
                onClick = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.onPrimary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}
