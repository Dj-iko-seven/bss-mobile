package bi.bss.mobile.feature.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bi.bss.mobile.R
import bi.bss.mobile.core.common.AccountStatus
import bi.bss.mobile.core.common.DemoData
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssPlaceholderScreen
import bi.bss.mobile.feature.account.AccountScreen
import bi.bss.mobile.feature.cms.CmsAdminScreen
import bi.bss.mobile.feature.map.MapScreen
import bi.bss.mobile.feature.market.MarketScreen
import bi.bss.mobile.feature.notifications.NotificationsScreen
import bi.bss.mobile.feature.opportunities.OpportunitiesScreen
import bi.bss.mobile.feature.publicservices.PublicServicesScreen
import bi.bss.mobile.feature.subscriptions.SubscriptionsScreen
import bi.bss.mobile.feature.support.SupportScreen
import bi.bss.mobile.feature.superadmin.AdminValidationsScreen
import bi.bss.mobile.feature.superadmin.AdminUsersScreen
import bi.bss.mobile.feature.tenders.TendersScreen

private data class NavItem(val labelRes: Int, val key: String, val icon: @Composable () -> Unit)

@Composable
fun RoleShell(
    session: UserSession?,
    onChangeLanguage: (String) -> Unit,
    onLogout: () -> Unit
) {
    val role = session?.role ?: UserRole.CITIZEN
    val items = when (role) {
        UserRole.CITIZEN -> listOf(
            NavItem(R.string.nav_home, "home") { Icon(Icons.Default.Home, null) },
            NavItem(R.string.nav_services, "services") { Icon(Icons.Default.List, null) },
            NavItem(R.string.nav_opportunities, "opportunities") { Icon(Icons.Default.Notifications, null) },
            NavItem(R.string.nav_market, "market") { Icon(Icons.Default.ShoppingCart, null) },
            NavItem(R.string.nav_profile, "profile") { Icon(Icons.Default.AccountCircle, null) },
        )
        UserRole.BUSINESS -> listOf(
            NavItem(R.string.nav_dashboard, "home") { Icon(Icons.Default.Home, null) },
            NavItem(R.string.nav_catalog, "market") { Icon(Icons.Default.List, null) },
            NavItem(R.string.nav_subscriptions, "subscriptions") { Icon(Icons.Default.ShoppingCart, null) },
            NavItem(R.string.nav_requests, "support") { Icon(Icons.Default.Notifications, null) },
            NavItem(R.string.nav_profile, "profile") { Icon(Icons.Default.AccountCircle, null) },
        )
        UserRole.PUBLIC_ADMIN -> listOf(
            NavItem(R.string.nav_home, "home") { Icon(Icons.Default.Home, null) },
            NavItem(R.string.nav_services, "services") { Icon(Icons.Default.List, null) },
            NavItem(R.string.landing_map, "tenders") { Icon(Icons.Default.Place, null) },
            NavItem(R.string.nav_notifications, "notifications") { Icon(Icons.Default.Notifications, null) },
            NavItem(R.string.nav_profile, "profile") { Icon(Icons.Default.AccountCircle, null) },
        )
        UserRole.SUPER_ADMIN -> listOf(
            NavItem(R.string.nav_dashboard, "home") { Icon(Icons.Default.Home, null) },
            NavItem(R.string.nav_validations, "validations") { Icon(Icons.Default.List, null) },
            NavItem(R.string.nav_users, "users") { Icon(Icons.Default.AccountCircle, null) },
            NavItem(R.string.cms_title, "cms") { Icon(Icons.Default.Home, null) },
            NavItem(R.string.nav_notifications, "notifications") { Icon(Icons.Default.Notifications, null) },
            NavItem(R.string.nav_profile, "profile") { Icon(Icons.Default.AccountCircle, null) },
        )
    }
    var selectedKey by remember(role) { mutableStateOf("home") }
    val isPublicAdminBlocked = role == UserRole.PUBLIC_ADMIN && session?.status != AccountStatus.ACTIVE

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { item ->
                    NavigationBarItem(
                        selected = selectedKey == item.key,
                        onClick = { selectedKey = item.key },
                        icon = item.icon,
                        label = { Text(stringResource(item.labelRes)) }
                    )
                }
            }
        }
    ) { padding ->
        val mod = Modifier.padding(padding)
        if (isPublicAdminBlocked) {
            BssPlaceholderScreen(
                title = stringResource(R.string.register_pending_title),
                message = stringResource(R.string.register_pending_message) + "\n\n" + stringResource(R.string.status_label) + ": " + (session?.status?.name ?: AccountStatus.PENDING.name),
                modifier = mod
            )
            return@Scaffold
        }
        when (selectedKey) {
            "home" -> DashboardScreen(session = session, onOpen = { selectedKey = it }, modifier = mod)
            "profile" -> AccountScreen(
                session = session,
                onChangeLanguage = onChangeLanguage,
                onLogout = onLogout,
                modifier = mod
            )
            "services" -> PublicServicesScreen(mod)
            "opportunities" -> OpportunitiesScreen(mod)
            "market" -> MarketScreen(session = session, modifier = mod)
            "notifications" -> NotificationsScreen(mod)
            "support" -> SupportScreen(mod)
            "map" -> MapScreen(mod)
            "subscriptions" -> SubscriptionsScreen(mod)
            "tenders" -> TendersScreen(mod)
            "validations" -> AdminValidationsScreen(mod)
            "users" -> AdminUsersScreen(mod)
            "cms" -> CmsAdminScreen(modifier = mod)
            else -> BssPlaceholderScreen(stringResource(R.string.app_name), stringResource(R.string.coming_not_enabled), mod)
        }
    }
}
