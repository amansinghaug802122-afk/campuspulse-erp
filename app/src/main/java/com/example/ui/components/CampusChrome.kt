package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CampusTab
import com.example.model.CampusUiState
import com.example.model.NavCategory
import com.example.model.Student
import com.example.model.UserRole
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.VioletSecondary
import com.example.ui.theme.White

fun tabIcon(tab: CampusTab): ImageVector = when (tab) {
    CampusTab.DASHBOARD -> Icons.Filled.Dashboard
    CampusTab.GRADEBOOK -> Icons.Filled.Book
    CampusTab.ASSIGNMENTS -> Icons.Filled.Assignment
    CampusTab.ATTENDANCE -> Icons.Filled.EventAvailable
    CampusTab.COURSES -> Icons.Filled.LocalLibrary
    CampusTab.ONLINE_EXAM -> Icons.Filled.Quiz
    CampusTab.ADMISSIONS -> Icons.Filled.PersonAdd
    CampusTab.PAYMENTS -> Icons.Filled.Wallet
    CampusTab.INVOICES -> Icons.Filled.ReceiptLong
    CampusTab.COMMUNITY -> Icons.Filled.Groups
    CampusTab.MESSAGES -> Icons.Filled.Forum
    CampusTab.MY_POSTS -> Icons.Filled.Description
    CampusTab.CALENDAR -> Icons.Filled.CalendarMonth
    CampusTab.DRIVE -> Icons.Filled.FolderOpen
    CampusTab.VENUES -> Icons.Filled.Apartment
    CampusTab.GATEPASS -> Icons.Filled.ConfirmationNumber
    CampusTab.HOSTEL -> Icons.Filled.Bed
    CampusTab.CLUBS -> Icons.Filled.AutoAwesome
    CampusTab.EXTERNAL_LINKS -> Icons.AutoMirrored.Filled.OpenInNew
}

@Composable
fun CampusSidebarContent(
    state: CampusUiState,
    hasPendingDues: Boolean,
    signedInName: String? = null,
    signedInEmail: String? = null,
    onSelectTab: (CampusTab) -> Unit,
    onToggleCategory: (NavCategory) -> Unit,
    onResetDemoClick: () -> Unit,
    onSignOutClick: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .width(280.dp)
            .fillMaxHeight()
            .background(Slate900)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Brand Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(IndigoPrimary, VioletSecondary))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.School, contentDescription = "CampusPulse Logo", tint = White, modifier = Modifier.size(22.dp))
            }
            Column {
                Text("CampusPulse", style = MaterialTheme.typography.titleMedium, color = White)
                Text("Enterprise Campus ERP", style = MaterialTheme.typography.bodySmall, color = Slate400, fontSize = 11.sp)
            }
        }
        HorizontalDivider(color = Slate800)

        // Active Role Profile Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            shape = RoundedCornerShape(14.dp),
            color = Slate800,
            border = BorderStroke(1.dp, Slate700),
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(state.currentRole.badgeColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        state.currentRole.avatarInitials,
                        style = MaterialTheme.typography.labelMedium,
                        color = White,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        signedInName?.takeIf { it.isNotBlank() } ?: state.currentRole.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        state.currentRole.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!signedInEmail.isNullOrBlank()) {
                        Text(
                            signedInEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldAccent,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = Slate800)

        // Categorized Navigation List
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            NavCategory.entries.forEach { category ->
                val isCollapsed = category in state.collapsedCategories
                val items = CampusTab.entries.filter { it.category == category }

                Surface(
                    onClick = { onToggleCategory(category) },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400,
                        )
                        Icon(
                            if (isCollapsed) Icons.Filled.KeyboardArrowRight else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                AnimatedVisibility(visible = !isCollapsed) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items.forEach { tab ->
                            val selected = state.currentTab == tab
                            Surface(
                                onClick = { onSelectTab(tab) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) IndigoPrimary else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("nav_${tab.name.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        tabIcon(tab),
                                        contentDescription = tab.label,
                                        tint = if (selected) White else Slate400,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) White else Color(0xFFCBD5E1),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (tab == CampusTab.PAYMENTS && hasPendingDues) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (selected) White.copy(alpha = 0.22f) else AmberAccent.copy(alpha = 0.22f),
                                        ) {
                                            Text(
                                                "Due",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) White else Color(0xFFFCD34D),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Session & Reset Demo Data
        HorizontalDivider(color = Slate800)
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = Slate800) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Session 2026–27", style = MaterialTheme.typography.bodySmall, color = Slate400)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(EmeraldAccent))
                        Text("Online", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                    }
                }
            }
            Surface(
                onClick = onResetDemoClick,
                shape = RoundedCornerShape(12.dp),
                color = Slate800.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("reset_demo_button"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = "Reset Demo Data", tint = Slate400, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Demo Data", style = MaterialTheme.typography.labelMedium, color = Slate400)
                }
            }
            if (!signedInEmail.isNullOrBlank()) {
                Surface(
                    onClick = onSignOutClick,
                    shape = RoundedCornerShape(12.dp),
                    color = RoseAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sign_out_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = Color(0xFFFDA4AF), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFDA4AF), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun CampusTopBar(
    title: String,
    currentRole: UserRole,
    unreadNotifications: Int,
    showMenuButton: Boolean,
    signedInName: String? = null,
    signedInEmail: String? = null,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRoleSelected: (UserRole) -> Unit,
    onNotificationsClick: () -> Unit,
    onSignOutClick: () -> Unit = {},
) {
    var roleMenuExpanded by remember { mutableStateOf(false) }
    var accountMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (showMenuButton) {
                    IconButton(onClick = onMenuClick, modifier = Modifier.testTag("menu_button")) {
                        Icon(Icons.Filled.Menu, contentDescription = "Open Navigation")
                    }
                }

                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = if (showMenuButton) 0.dp else 8.dp),
                )

                IconButton(onClick = onSearchClick, modifier = Modifier.testTag("search_button")) {
                    Icon(Icons.Filled.Search, contentDescription = "Search Students, Invoices, Courses")
                }

                // Role Switcher
                Box {
                    Surface(
                        onClick = { roleMenuExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("role_switcher_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(currentRole.badgeColor))
                            Text(currentRole.label, style = MaterialTheme.typography.labelMedium)
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Switch Role", modifier = Modifier.size(16.dp))
                        }
                    }

                    DropdownMenu(
                        expanded = roleMenuExpanded,
                        onDismissRequest = { roleMenuExpanded = false },
                    ) {
                        UserRole.entries.forEach { role ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(role.badgeColor))
                                        Column {
                                            Text(role.label, fontWeight = FontWeight.SemiBold)
                                            Text(role.displayName, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                },
                                onClick = {
                                    roleMenuExpanded = false
                                    onRoleSelected(role)
                                },
                            )
                        }
                    }
                }

                // Notification Bell
                Box {
                    IconButton(onClick = onNotificationsClick, modifier = Modifier.testTag("notifications_button")) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                    }
                    if (unreadNotifications > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(RoseAccent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (unreadNotifications > 9) "9+" else "$unreadNotifications",
                                color = White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Gmail Account / Sign-Out Menu
                if (!signedInEmail.isNullOrBlank()) {
                    Box {
                        IconButton(
                            onClick = { accountMenuExpanded = true },
                            modifier = Modifier.testTag("account_menu_button"),
                        ) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "Signed-in Gmail Account",
                                tint = IndigoPrimary,
                            )
                        }
                        DropdownMenu(
                            expanded = accountMenuExpanded,
                            onDismissRequest = { accountMenuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            signedInName?.takeIf { it.isNotBlank() } ?: "Gmail User",
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            signedInEmail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                },
                                onClick = { accountMenuExpanded = false },
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = null,
                                        tint = RoseAccent,
                                    )
                                },
                                text = { Text("Sign Out", color = RoseAccent, fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    accountMenuExpanded = false
                                    onSignOutClick()
                                },
                                modifier = Modifier.testTag("top_bar_sign_out_item"),
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun ParentLinkedChildBanner(
    children: List<Student>,
    selectedChildId: String,
    onSelectChild: (String) -> Unit,
) {
    val active = children.find { it.id == selectedChildId } ?: children.firstOrNull() ?: return
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(IndigoPrimary, VioletSecondary)))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Parent Portal · Linked Child: ${active.name} (${active.gradeLevel})",
                style = MaterialTheme.typography.labelMedium,
                color = White,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                children.forEach { child ->
                    val selected = child.id == selectedChildId
                    Surface(
                        onClick = { onSelectChild(child.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) White else White.copy(alpha = 0.18f),
                        modifier = Modifier.heightIn(min = 40.dp).minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (selected) IndigoPrimary else White,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                "${child.name} (${child.gradeLevel.removePrefix("Grade ")})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) IndigoPrimary else White,
                            )
                        }
                    }
                }
            }
        }
    }
}
