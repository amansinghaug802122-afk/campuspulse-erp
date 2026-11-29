package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutFromGoogle
import com.example.data.CampusRepository
import com.example.data.local.CampusDatabase
import com.example.data.remote.CampusCloudRepository
import com.example.model.CampusTab
import com.example.model.FeeInvoice
import com.example.model.Gatepass
import com.example.model.GradeRecord
import com.example.model.UserRole
import com.example.ui.components.AdmitCardDialog
import com.example.ui.components.CampusSidebarContent
import com.example.ui.components.CampusTopBar
import com.example.ui.components.FeeReceiptDialog
import com.example.ui.components.GlobalSearchDialog
import com.example.ui.components.GradeEditorDialog
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.ParentLinkedChildBanner
import com.example.ui.components.QrPassDialog
import com.example.ui.components.ReportCardDialog
import com.example.ui.components.ResetDemoDialog
import com.example.ui.components.tabIcon
import com.example.ui.screens.AdmissionsScreen
import com.example.ui.screens.AssignmentsScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookVenueScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CampusDriveScreen
import com.example.ui.screens.ClubsScreen
import com.example.ui.screens.CommunityHubScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectMessagesScreen
import com.example.ui.screens.ExternalLinksScreen
import com.example.ui.screens.GatepassScreen
import com.example.ui.screens.GradebookScreen
import com.example.ui.screens.HostelScreen
import com.example.ui.screens.InvoicesAndCreditNotesScreen
import com.example.ui.screens.MyPostsScreen
import com.example.ui.screens.OnlineExamScreen
import com.example.ui.screens.PaymentsPortalScreen
import com.example.ui.screens.SecureCheckoutDialog
import com.example.ui.theme.CampusPulseTheme
import com.example.ui.theme.Slate900
import com.example.viewmodel.CampusViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = CampusDatabase.getInstance(applicationContext)
        val repository = CampusRepository(database.snapshotDao())

        setContent {
            CampusPulseTheme {
                AppNavigation(repository = repository)
            }
        }
    }
}

@Composable
fun AppNavigation(repository: CampusRepository) {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { /* authStateFlow updates reactively */ },
        )
    } else {
        val uid = user.uid
        val displayName = user.displayName.orEmpty().ifBlank {
            user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "CampusPulse Member"
        }
        val email = user.email.orEmpty()
        val photoUrl = user.photoUrl?.toString()

        key(uid) {
            val vm: CampusViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        CampusViewModel(
                            repository = repository,
                            cloudRepository = CampusCloudRepository(db = db, auth = auth),
                            currentUserId = uid,
                            signedInDisplayName = displayName,
                            signedInEmail = email,
                            signedInPhotoUrl = photoUrl,
                        )
                    }
                },
            )
            CampusPulseApp(
                vm = vm,
                signedInName = displayName,
                signedInEmail = email,
                onSignOutClick = {
                    signOutFromGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                    )
                },
            )
        }
    }
}

@Composable
fun CampusPulseApp(
    vm: CampusViewModel,
    signedInName: String? = null,
    signedInEmail: String? = null,
    onSignOutClick: () -> Unit = {},
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showSearch by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var reportCardStudentId by remember { mutableStateOf<String?>(null) }
    var receiptInvoice by remember { mutableStateOf<FeeInvoice?>(null) }
    var checkoutInvoice by remember { mutableStateOf<FeeInvoice?>(null) }
    var admitCardStudentId by remember { mutableStateOf<String?>(null) }
    var qrGatepass by remember { mutableStateOf<Gatepass?>(null) }
    var gradeEditorTarget by remember { mutableStateOf<Pair<Boolean, GradeRecord?>>(false to null) }

    LaunchedEffect(Unit) {
        vm.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (state.currentTab != CampusTab.DASHBOARD) {
        BackHandler {
            vm.switchTab(CampusTab.DASHBOARD)
        }
    }

    val activeStudent = vm.getActiveStudent(state)
    val financialSummary = vm.getFinancialSummary(
        studentId = if (state.currentRole.isStaff) null else activeStudent?.id,
        state = state,
    )
    val unreadNotifications = state.notifications.count { !it.read }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 840.dp

        val drawerContent: @Composable () -> Unit = {
            CampusSidebarContent(
                state = state,
                hasPendingDues = financialSummary.pendingBalance > 0,
                signedInName = signedInName,
                signedInEmail = signedInEmail,
                onSelectTab = { tab ->
                    vm.switchTab(tab)
                    if (!isExpandedScreen) scope.launch { drawerState.close() }
                },
                onToggleCategory = vm::toggleCategoryCollapsed,
                onResetDemoClick = {
                    if (!isExpandedScreen) scope.launch { drawerState.close() }
                    showResetConfirm = true
                },
                onSignOutClick = {
                    if (!isExpandedScreen) scope.launch { drawerState.close() }
                    onSignOutClick()
                },
            )
        }

        val primaryBottomTabs = listOf(
            CampusTab.DASHBOARD to "Home",
            CampusTab.GRADEBOOK to "Grades",
            CampusTab.ASSIGNMENTS to "Assign",
            CampusTab.PAYMENTS to "Fees",
        )

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState)
                },
                bottomBar = {
                    if (!isExpandedScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            primaryBottomTabs.forEach { (tab, shortLabel) ->
                                NavigationBarItem(
                                    selected = state.currentTab == tab,
                                    onClick = { vm.switchTab(tab) },
                                    icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                                    label = { Text(shortLabel, maxLines = 1) },
                                )
                            }
                            val isOtherTab = primaryBottomTabs.none { it.first == state.currentTab }
                            NavigationBarItem(
                                selected = isOtherTab,
                                onClick = { scope.launch { drawerState.open() } },
                                icon = { Icon(Icons.Filled.Menu, contentDescription = "All Modules") },
                                label = { Text("More", maxLines = 1) },
                            )
                        }
                    }
                },
                topBar = {
                    Column {
                        CampusTopBar(
                            title = state.currentTab.label,
                            currentRole = state.currentRole,
                            unreadNotifications = unreadNotifications,
                            showMenuButton = !isExpandedScreen,
                            signedInName = signedInName,
                            signedInEmail = signedInEmail,
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onSearchClick = { showSearch = true },
                            onRoleSelected = vm::switchRole,
                            onNotificationsClick = { showNotifications = true },
                            onSignOutClick = onSignOutClick,
                        )
                        if (state.currentRole == UserRole.PARENT) {
                            val children = UserRole.PARENT.linkedChildrenIds
                                .mapNotNull { id -> state.students.find { it.id == id } }
                            ParentLinkedChildBanner(
                                children = children,
                                selectedChildId = state.selectedChildId,
                                onSelectChild = vm::selectParentChild,
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .then(if (isExpandedScreen) Modifier.navigationBarsPadding() else Modifier),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(modifier = Modifier.widthIn(max = 980.dp).fillMaxSize()) {
                        when (state.currentTab) {
                            CampusTab.DASHBOARD -> DashboardScreen(
                                state = state,
                                activeStudent = activeStudent,
                                financialSummary = financialSummary,
                                campusGpa = vm.getCampusAverageGpa(state),
                                studentGpa = activeStudent?.let { vm.getStudentAverageGpa(it.id, state) } ?: 0.0,
                                onNavigate = vm::switchTab,
                                onOpenGradeEditor = { gradeEditorTarget = true to null },
                                onOpenReportCard = { stuId -> reportCardStudentId = stuId },
                                onOpenChannel = { chId ->
                                    vm.selectChannel(chId)
                                    vm.switchTab(CampusTab.COMMUNITY)
                                },
                            )

                            CampusTab.GRADEBOOK -> GradebookScreen(
                                state = state,
                                activeStudent = activeStudent,
                                onFilterChange = vm::setGradebookFilter,
                                onEditGrade = { existing -> gradeEditorTarget = true to existing },
                                onOpenReportCard = { stuId -> reportCardStudentId = stuId },
                            )

                            CampusTab.ASSIGNMENTS -> AssignmentsScreen(
                                state = state,
                                activeStudent = activeStudent,
                                onFilterCourseChange = vm::setAssignmentFilterCourse,
                                onShareAssignment = vm::shareNewAssignment,
                                onSubmitWork = vm::submitAssignmentWork,
                                onGradeSubmission = vm::gradeAssignmentSubmission,
                                onNotifyToast = vm::emitToast,
                            )

                            CampusTab.ATTENDANCE -> AttendanceScreen(
                                state = state,
                                activeStudent = activeStudent,
                                onFilterChange = vm::setAttendanceFilter,
                                onToggleAttendance = vm::toggleAttendance,
                                onSaveAndNotify = vm::saveAttendanceAndNotifyAbsent,
                            )

                            CampusTab.COURSES -> CoursesScreen(
                                state = state,
                                activeStudent = activeStudent,
                                onAddCourse = vm::addCourse,
                            )

                            CampusTab.ONLINE_EXAM -> OnlineExamScreen(
                                state = state,
                                activeStudent = activeStudent,
                                onSelectSubTab = vm::setExamSubTab,
                                onSelectOption = vm::selectExamAnswer,
                                onSetExamIndex = vm::setExamIndex,
                                onSubmitExam = vm::submitOnlineExam,
                                onResetExam = vm::resetOnlineExam,
                                onToggleEnrollment = vm::toggleExamEnrollment,
                                onOpenAdmitCard = { stuId -> admitCardStudentId = stuId },
                            )

                            CampusTab.ADMISSIONS -> AdmissionsScreen(
                                state = state,
                                onUpdateStatus = vm::updateAdmissionStatus,
                                onSubmitApplication = vm::submitAdmission,
                            )

                            CampusTab.PAYMENTS -> PaymentsPortalScreen(
                                state = state,
                                financialSummary = financialSummary,
                                onFilterChange = vm::setFeeFilters,
                                onNavigateInvoices = { vm.switchTab(CampusTab.INVOICES) },
                                onPayInvoice = { inv -> checkoutInvoice = inv },
                                onOpenReceipt = { inv -> receiptInvoice = inv },
                                onSendReminder = vm::sendFeeReminder,
                                onCreateInvoice = vm::createInvoice,
                            )

                            CampusTab.INVOICES -> InvoicesAndCreditNotesScreen(
                                state = state,
                                financialSummary = financialSummary,
                                onNavigatePayments = { vm.switchTab(CampusTab.PAYMENTS) },
                                onPayInvoice = { inv -> checkoutInvoice = inv },
                                onOpenReceipt = { inv -> receiptInvoice = inv },
                                onIssueCreditNote = vm::issueCreditNote,
                            )

                            CampusTab.COMMUNITY -> CommunityHubScreen(
                                state = state,
                                onSelectChannel = vm::selectChannel,
                                onToggleChannelMode = vm::toggleChannelMode,
                                onLikePost = vm::togglePostLike,
                                onRsvpPost = vm::togglePostRsvp,
                                onAddComment = vm::addPostComment,
                                onCreatePost = vm::createCommunityPost,
                            )

                            CampusTab.MESSAGES -> DirectMessagesScreen(
                                state = state,
                                onSelectThread = vm::selectDmThread,
                                onSendMessage = vm::sendDirectMessage,
                            )

                            CampusTab.MY_POSTS -> MyPostsScreen(
                                state = state,
                                onLikePost = vm::togglePostLike,
                                onRsvpPost = vm::togglePostRsvp,
                                onAddComment = vm::addPostComment,
                                onCreatePost = vm::createCommunityPost,
                            )

                            CampusTab.CALENDAR -> CalendarScreen(
                                state = state,
                                onAddEvent = vm::addCalendarEvent,
                            )

                            CampusTab.DRIVE -> CampusDriveScreen(
                                state = state,
                                onUploadFile = vm::addDriveFile,
                                onDownloadFile = { fileName -> vm.emitToast("Downloading $fileName...") },
                            )

                            CampusTab.VENUES -> BookVenueScreen(
                                state = state,
                                onBookVenue = vm::bookVenue,
                            )

                            CampusTab.GATEPASS -> GatepassScreen(
                                state = state,
                                activeStudent = activeStudent,
                                onRequestGatepass = vm::requestGatepass,
                                onUpdateStatus = vm::updateGatepassStatus,
                                onOpenQrPass = { gp -> qrGatepass = gp },
                            )

                            CampusTab.HOSTEL -> HostelScreen(
                                state = state,
                                onSelectDay = vm::setHostelDay,
                            )

                            CampusTab.CLUBS -> ClubsScreen(
                                state = state,
                                onToggleMembership = vm::toggleClubMembership,
                            )

                            CampusTab.EXTERNAL_LINKS -> ExternalLinksScreen(
                                onShowBusTelemetry = {
                                    vm.emitToast("Bus #4 is currently on time near JLN Marg (ETA 8 mins).")
                                },
                            )
                        }
                    }
                }
            }
        }

        if (isExpandedScreen) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        drawerContainerColor = Slate900,
                        modifier = Modifier.width(280.dp),
                    ) { drawerContent() }
                },
            ) {
                mainScaffold()
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Slate900,
                        modifier = Modifier.width(280.dp),
                    ) { drawerContent() }
                },
            ) {
                mainScaffold()
            }
        }
    }

    // Active Modals
    if (showSearch) {
        GlobalSearchDialog(
            state = state,
            onDismiss = { showSearch = false },
            onOpenReportCard = { stuId -> reportCardStudentId = stuId },
            onNavigate = vm::switchTab,
        )
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = state.notifications,
            onDismiss = { showNotifications = false },
            onMarkRead = vm::markNotificationRead,
            onMarkAllRead = vm::markAllNotificationsRead,
        )
    }

    if (showResetConfirm) {
        ResetDemoDialog(
            onDismiss = { showResetConfirm = false },
            onConfirm = {
                showResetConfirm = false
                vm.resetDemoData()
            },
        )
    }

    reportCardStudentId?.let { stuId ->
        val student = state.students.find { it.id == stuId }
        if (student != null) {
            ReportCardDialog(
                student = student,
                grades = state.grades.filter { it.studentId == stuId },
                courses = state.courses,
                gpa = vm.getStudentAverageGpa(stuId, state),
                onDismiss = { reportCardStudentId = null },
            )
        }
    }

    checkoutInvoice?.let { inv ->
        val stu = state.students.find { it.id == inv.studentId }
        SecureCheckoutDialog(
            invoice = inv,
            student = stu,
            onDismiss = { checkoutInvoice = null },
            onCompletePayment = { amount, method ->
                val updated = vm.processFeePayment(inv.id, amount, method)
                checkoutInvoice = null
                if (updated != null) receiptInvoice = updated
            },
        )
    }

    receiptInvoice?.let { inv ->
        val stu = state.students.find { it.id == inv.studentId }
        FeeReceiptDialog(
            invoice = inv,
            student = stu,
            onDismiss = { receiptInvoice = null },
        )
    }

    admitCardStudentId?.let { stuId ->
        val stu = state.students.find { it.id == stuId } ?: state.students.firstOrNull()
        if (stu != null) {
            AdmitCardDialog(
                student = stu,
                state = state,
                onDismiss = { admitCardStudentId = null },
            )
        }
    }

    qrGatepass?.let { gp ->
        val stu = state.students.find { it.id == gp.studentId }
        QrPassDialog(
            gatepass = gp,
            student = stu,
            onDismiss = { qrGatepass = null },
        )
    }

    if (gradeEditorTarget.first) {
        GradeEditorDialog(
            existing = gradeEditorTarget.second,
            students = state.students,
            courses = state.courses,
            onDismiss = { gradeEditorTarget = false to null },
            onSave = { existingId, stuId, crsId, a, q, m, f, remarks ->
                vm.saveGrade(existingId, stuId, crsId, a, q, m, f, remarks)
                gradeEditorTarget = false to null
            },
        )
    }
}
