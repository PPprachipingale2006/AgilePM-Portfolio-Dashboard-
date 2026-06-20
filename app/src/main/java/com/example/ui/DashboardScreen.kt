package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BudgetEntity
import com.example.data.RiskEntity
import com.example.data.TaskEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

// Define palette colors
val DarkSlate = Color(0xFF041E49)
val LightSlate = Color(0xFFE8F0FE) // Light Blue background
val BorderSlate = Color(0xFFC2D2E8)
val DarkBackground = Color(0xFF041E49)
val MintTeal = Color(0xFF0B57D0)
val AccentLime = Color(0xFFD3E3FD)
val BrightOrange = Color(0xFFFB8C00)
val SoftYellow = Color(0xFFF1F3F4)
val ErrorRed = Color(0xFFB3261E)
val TechBlue = Color(0xFF7CACEA)

enum class DashboardTab(val title: String, val icon: ImageVector) {
    OVERVIEW("Dashboard", Icons.Default.Dashboard),
    SPRINTS("Sprints & Backlog", Icons.Default.ViewWeek),
    TIMELINE("Gantt Schedule", Icons.Default.DateRange),
    RISK_BUDGET("Risk & Budget", Icons.Default.MonetizationOn),
    SQL_SANDBOX("SQL Sandbox", Icons.Default.Code),
    PYTHON_AUTO("Python Runner", Icons.Default.Terminal),
    AGILE_GUIDE("Scrum Guide", Icons.Default.MenuBook)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: ProjectViewModel) {
    var activeTab by remember { mutableStateOf(DashboardTab.OVERVIEW) }
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 800

    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val risks by viewModel.risks.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AgilePM Portfolio Dashboard",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = DarkSlate
                    )
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 16.dp, end = 8.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MintTeal),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MintTeal.copy(alpha = 0.08f))
                                .border(1.dp, MintTeal, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "ESTIMATED VELOCITY: 42 SP",
                                fontSize = 11.sp,
                                color = MintTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Profile badge "JD"
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.5.dp, Color(0xFFE0E0E0), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "JD",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = DarkSlate
                )
            )
        },
        bottomBar = {
            if (!isWideScreen) {
                NavigationBar(
                    containerColor = Color(0xFFF3F6FC),
                    contentColor = DarkSlate,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .border(1.dp, BorderSlate)
                ) {
                    DashboardTab.values().forEach { tab ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (selected) DarkSlate else Color(0xFF444746)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title.split(" ").first(),
                                    fontSize = 11.sp,
                                    color = if (selected) DarkSlate else Color(0xFF444746),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = AccentLime,
                                selectedIconColor = DarkSlate,
                                unselectedIconColor = Color(0xFF444746),
                                selectedTextColor = DarkSlate,
                                unselectedTextColor = Color(0xFF444746)
                            )
                        )
                    }
                }
            }
        },
        containerColor = LightSlate
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Sidebar Navigation Rail if wide screen
            if (isWideScreen) {
                NavigationRail(
                    containerColor = Color(0xFFF3F6FC),
                    contentColor = DarkSlate,
                    modifier = Modifier
                        .fillMaxHeight()
                        .drawBehind {
                            drawLine(
                                color = BorderSlate,
                                start = Offset(size.width, 0f),
                                end = Offset(size.width, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    DashboardTab.values().forEach { tab ->
                        val selected = activeTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (selected) DarkSlate else Color(0xFF444746)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 11.sp,
                                    color = if (selected) DarkSlate else Color(0xFF444746),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                indicatorColor = AccentLime,
                                selectedIconColor = DarkSlate,
                                unselectedIconColor = Color(0xFF444746),
                                selectedTextColor = DarkSlate,
                                unselectedTextColor = Color(0xFF444746)
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            // Main Frame Container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "tabTransition"
                ) { targetTab ->
                    when (targetTab) {
                        DashboardTab.OVERVIEW -> OverviewTab(viewModel, tasks, risks, budgets)
                        DashboardTab.SPRINTS -> SprintsTab(viewModel, tasks)
                        DashboardTab.TIMELINE -> TimelineTab(tasks)
                        DashboardTab.RISK_BUDGET -> RiskBudgetTab(viewModel, risks, budgets)
                        DashboardTab.SQL_SANDBOX -> SqlSandboxTab(viewModel)
                        DashboardTab.PYTHON_AUTO -> PythonAutoTab(viewModel)
                        DashboardTab.AGILE_GUIDE -> AgileGuideTab()
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. OVERVIEW TAB SCREEN -> High-Level Metrics
// ==========================================
@Composable
fun OverviewTab(
    viewModel: ProjectViewModel,
    tasks: List<TaskEntity>,
    risks: List<RiskEntity>,
    budgets: List<BudgetEntity>
) {
    val scrollState = rememberScrollState()

    // Calculate core statistics
    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.status == "Completed" }
    val progressRatio = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f
    val overallProgressPercent = (progressRatio * 100).toInt()

    val totalPlannedCost = budgets.sumOf { it.plannedCost }
    val totalActualCost = budgets.sumOf { it.actualCost }
    val budgetVariance = totalPlannedCost - totalActualCost
    val isOverBudget = totalActualCost > totalPlannedCost

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome / Portfolio Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(DarkSlate, DarkBackground)
                    )
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(AccentLime.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "GOOGLE APPRENTICESHIP PORTFOLIO PROJECT",
                        fontSize = 10.sp,
                        color = AccentLime,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Google Workspaces Automated Migration",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "A demonstrative showcase of end-to-end Agile execution, raw SQL database analysis, automatic Python reporting pipeline, and professional Scrum methodology.",
                    fontSize = 13.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(top = 4.dp, end = 24.dp)
                )
            }
        }

        // Metrics Row Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Overall Progress
            DashboardMetricCard(
                title = "Completion progress",
                value = "$overallProgressPercent%",
                secondaryText = "$completedTasks of $totalTasks Tasks Finished",
                icon = Icons.Default.TrendingUp,
                accentColor = MintTeal,
                modifier = Modifier.weight(1f)
            )

            // 2. Budget Variance
            DashboardMetricCard(
                title = "Total spent variance",
                value = if (budgetVariance >= 0) "+$${"%,.0f".format(budgetVariance)}" else "-$${"%,.0f".format(-budgetVariance)}",
                secondaryText = if (isOverBudget) "🚨 OVER PLANNED COST" else "✅ UNDER ALLOCATIONS",
                icon = Icons.Default.AttachMoney,
                accentColor = if (isOverBudget) ErrorRed else AccentLime,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3. active risks
            val highRisks = risks.count { it.impact == "High" }
            DashboardMetricCard(
                title = "Active risk warning",
                value = "$highRisks High Risks",
                secondaryText = "${risks.size} Threats Tracked in Log",
                icon = Icons.Default.Warning,
                accentColor = if (highRisks > 0) ErrorRed else SoftYellow,
                modifier = Modifier.weight(1f)
            )

            // 4. Sprint Status
            val sprintsCount = tasks.map { it.sprint }.distinct().size
            DashboardMetricCard(
                title = "Agile sprints active",
                value = "Sprint 1 & 2",
                secondaryText = "2 Sprints + Full Backlog",
                icon = Icons.Default.FlashOn,
                accentColor = TechBlue,
                modifier = Modifier.weight(1f)
            )
        }

        // Beautiful Custom Planned vs Actual Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Financial budget analytics (Planned vs Actual Spending)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkSlate
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Custom Draw Chart inside Canvas
                CustomBudgetBarChart(budgets = budgets)

                Spacer(modifier = Modifier.height(16.dp))
                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF64748B))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Planned Cost", fontSize = 12.sp, color = Color(0xFF444746))
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(MintTeal)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Actual Spent", fontSize = 12.sp, color = Color(0xFF444746))
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardMetricCard(
    title: String,
    value: String,
    secondaryText: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = title.uppercase(), fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = secondaryText, fontSize = 12.sp, color = Color(0xFF1F1F1F), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun CustomBudgetBarChart(budgets: List<BudgetEntity>) {
    val items = budgets.take(5)
    if (items.isEmpty()) return

    val maxVal = (items.maxOf { maxOf(it.plannedCost, it.actualCost) } * 1.15).toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            items.forEach { budget ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            // Planned Bar
                            val plannedRatio = (budget.plannedCost / maxVal).toFloat()
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(plannedRatio)
                                    .width(16.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(Color(0xFF64748B))
                            )

                            // Actual Bar
                            val actualRatio = (budget.actualCost / maxVal).toFloat()
                            val barColor = if (budget.actualCost > budget.plannedCost) ErrorRed else MintTeal
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(actualRatio)
                                    .width(16.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(barColor)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = budget.category.split(" ").firstOrNull() ?: "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkSlate,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "$${"%.0fk".format(budget.actualCost / 1000)}",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ==========================================
// 2. SPRINTS & BACKLOG TAB (Agile Board)
// ==========================================
@Composable
fun SprintsTab(viewModel: ProjectViewModel, tasks: List<TaskEntity>) {
    var selectedSprintFilter by remember { mutableStateOf("Sprint 1") }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val filteredTasks = tasks.filter { it.sprint == selectedSprintFilter }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Sprint Selection Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Sprint 1", "Sprint 2", "Backlog").forEach { sprint ->
                    val active = selectedSprintFilter == sprint
                    Button(
                        onClick = { selectedSprintFilter = sprint },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) DarkSlate else Color.Transparent,
                            contentColor = if (active) Color.White else DarkSlate
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sprint_tab_$sprint"),
                        elevation = null
                    ) {
                        Text(text = sprint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Board Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$selectedSprintFilter Planning Matrix (${filteredTasks.size} Cards)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkSlate
                )

                Button(
                    onClick = { showAddTaskDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MintTeal),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_task_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Task")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Add Task")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Task List
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AssignmentLate,
                            contentDescription = "Empty tasks",
                            tint = Color(0xFFB0B3B8),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No tasks found in $selectedSprintFilter.",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF202124)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Click 'Add Task' to create a custom User Story card.",
                            fontSize = 12.sp,
                            color = Color(0xFF5F6368)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskListItem(
                            task = task,
                            onStatusToggle = { completed ->
                                val updatedStatus = if (completed) "Completed" else "In Progress"
                                val updatedProgress = if (completed) 100 else 50
                                viewModel.updateTask(task.copy(status = updatedStatus, progressPercent = updatedProgress))
                            },
                            onDelete = {
                                viewModel.deleteTask(task.id)
                            }
                        )
                    }
                }
            }
        }

        // Add Task Dialog
        if (showAddTaskDialog) {
            AddTaskDialog(
                defaultSprint = selectedSprintFilter,
                onDismiss = { showAddTaskDialog = false },
                onConfirm = { newTask ->
                    viewModel.addTask(newTask)
                    showAddTaskDialog = false
                }
            )
        }
    }
}

@Composable
fun TaskListItem(
    task: TaskEntity,
    onStatusToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Checkbox, Title, Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = task.status == "Completed",
                    onCheckedChange = { onStatusToggle(it) },
                    colors = CheckboxDefaults.colors(checkedColor = MintTeal)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DarkSlate,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete task", tint = ErrorRed.copy(alpha = 0.7f))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Slider row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                LinearProgressIndicator(
                    progress = { task.progressPercent / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (task.status == "Completed") MintTeal else TechBlue,
                    trackColor = BorderSlate
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${task.progressPercent}%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = DarkSlate
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer Details Row: Assignee, Priority, Dates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Owner avatar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                when (task.owner) {
                                    "Alex Rivera" -> Color(0xFFE0F2FE)
                                    "Megan Chen" -> Color(0xFFFEE2E2)
                                    "John Doe" -> Color(0xFFFEF3C7)
                                    "Sarah Patel" -> Color(0xFFECFDF5)
                                    else -> Color(0xFFF1F5F9)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = task.owner.split(" ").mapNotNull { it.firstOrNull() }.joinToString(""),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkSlate
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = task.owner, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
                }

                // Priority Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (task.priority) {
                                "High" -> ErrorRed.copy(alpha = 0.12f)
                                "Medium" -> SoftYellow.copy(alpha = 0.15f)
                                "Low" -> TechBlue.copy(alpha = 0.12f)
                                else -> Color.LightGray
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = task.priority + " Priority",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (task.priority) {
                            "High" -> ErrorRed
                            "Medium" -> BrightOrange
                            "Low" -> TechBlue
                            else -> Color.DarkGray
                        }
                    )
                }

                // Deadline
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = task.deadline, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun AddTaskDialog(
    defaultSprint: String,
    onDismiss: () -> Unit,
    onConfirm: (TaskEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("Alex Rivera") }
    var priority by remember { mutableStateOf("High") }
    var sprint by remember { mutableStateOf(defaultSprint) }
    var duration by remember { mutableStateOf("5") }
    var deadline by remember { mutableStateOf(LocalDate.now().plusDays(5).toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Add New User Story Card", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkSlate)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task / User Story Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Owner selection dropdown (simplified inline button select)
                Text(text = "Assignee Owner", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Alex Rivera", "Megan Chen", "John Doe", "Sarah Patel")) { person ->
                        val selected = owner == person
                        Button(
                            onClick = { owner = person },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) MintTeal else BorderSlate,
                                contentColor = if (selected) Color.White else DarkSlate
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(text = person, fontSize = 11.sp)
                        }
                    }
                }

                // Priority select
                Text(text = "Priority Level", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("High", "Medium", "Low").forEach { level ->
                        val selected = priority == level
                        Button(
                            onClick = { priority = level },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) MintTeal else BorderSlate,
                                contentColor = if (selected) Color.White else DarkSlate
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = level, fontSize = 11.sp)
                        }
                    }
                }

                // Sprint choose
                Text(text = "Agile Milestone Block", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sprint 1", "Sprint 2", "Backlog").forEach { sp ->
                        val selected = sprint == sp
                        Button(
                            onClick = { sprint = sp },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) MintTeal else BorderSlate,
                                contentColor = if (selected) Color.White else DarkSlate
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = sp, fontSize = 10.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (Days)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Deadline (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(
                                    TaskEntity(
                                        title = title,
                                        owner = owner,
                                        status = "Not Started",
                                        priority = priority,
                                        startDate = LocalDate.now().toString(),
                                        deadline = deadline,
                                        durationDays = duration.toIntOrNull() ?: 5,
                                        progressPercent = 0,
                                        sprint = sprint
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintTeal)
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. INTERACTIVE GANTT TIMELINE SCHEDULER
// ==========================================
@Composable
fun TimelineTab(tasks: List<TaskEntity>) {
    if (tasks.isEmpty()) return
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Interactive Project Gantt Scheduler",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = DarkSlate
        )
        Text(
            text = "Visualizing the timeline across project sprints. Tasks adjust coordinates dynamically.",
            fontSize = 12.sp,
            color = Color(0xFF444746)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState)
                    .padding(14.dp)
            ) {
                // Timeline Header row (Dates from June 01 to July 20)
                Row(modifier = Modifier.padding(bottom = 8.dp)) {
                    Box(modifier = Modifier.width(160.dp)) {
                        Text(text = "Task Description", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkSlate)
                    }

                    // 5 Columns of weeks
                    listOf("W1 (Jun 01)", "W2 (Jun 10)", "W3 (Jun 20)", "W4 (Jun 30)", "W5 (Jul 10)").forEach { dateStr ->
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .drawBehind {
                                    drawLine(
                                        color = BorderSlate,
                                        start = Offset(0f, 0f),
                                        end = Offset(0f, size.height),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = dateStr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444746))
                        }
                    }
                }

                // Horizontal separator
                HorizontalDivider(color = BorderSlate)

                Spacer(modifier = Modifier.height(8.dp))

                // Tasks Rows with timeline blocks
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    items(tasks) { task ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Left Description
                            Column(
                                modifier = Modifier
                                    .width(160.dp)
                                    .padding(end = 6.dp)
                            ) {
                                Text(
                                    text = task.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = task.owner,
                                    fontSize = 10.sp,
                                    color = Color(0xFF5F6368)
                                )
                            }

                            // Timeline calculation
                            // Project starts on 2026-06-01. Calculate day difference
                            val baseDate = LocalDate.of(2026, 6, 1)
                            val taskStart = try {
                                LocalDate.parse(task.startDate)
                            } catch (e: Exception) {
                                baseDate
                            }

                            val daysOffset = ChronoUnit.DAYS.between(baseDate, taskStart).coerceAtLeast(0)
                            // Width is durationDays
                            val barWidthMultiplier = 12.0f / 7.0f // 120 pixels represent 7 days (1 week)
                            val leftPaddingPixels = (daysOffset * barWidthMultiplier * 10 * 1.5).toFloat() // Scale for visual representation
                            val barWidthPixels = (task.durationDays * barWidthMultiplier * 15).toFloat()

                            Box(modifier = Modifier.weight(1f)) {
                                Canvas(
                                    modifier = Modifier
                                        .padding(start = (leftPaddingPixels / 10).dp)
                                        .width((barWidthPixels / 10).dp)
                                        .height(28.dp)
                                ) {
                                    val brush = Brush.linearGradient(
                                        colors = when (task.priority) {
                                            "High" -> listOf(ErrorRed, BrightOrange)
                                            "Medium" -> listOf(SoftYellow, BrightOrange)
                                            else -> listOf(TechBlue, MintTeal)
                                        }
                                    )
                                    // Base bar
                                    drawRoundRect(
                                        brush = brush,
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )

                                    // Inner shading representing progress
                                    drawRoundRect(
                                        color = Color.White.copy(alpha = 0.25f),
                                        size = Size(size.width * (task.progressPercent / 100f), size.height),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                }

                                // Interactive Text Label inside bar
                                Text(
                                    text = "${task.progressPercent}%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .padding(start = (leftPaddingPixels / 10 + 6).dp)
                                        .align(Alignment.CenterStart)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. RISK & BUDGET CONTROL PLAN TAB
// ==========================================
@Composable
fun RiskBudgetTab(
    viewModel: ProjectViewModel,
    risks: List<RiskEntity>,
    budgets: List<BudgetEntity>
) {
    var showRiskDialog by remember { mutableStateOf(false) }
    var currentSubTab by remember { mutableStateOf("Risks") } // "Risks" or "Budget"

    Column(modifier = Modifier.padding(16.dp)) {
        // Tab selectors
        Row(
            modifier = Modifier
                .width(280.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BorderSlate)
                .padding(2.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Button(
                onClick = { currentSubTab = "Risks" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentSubTab == "Risks") Color.White else Color.Transparent,
                    contentColor = DarkSlate
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f),
                elevation = null
            ) {
                Text(text = "Risk Matrix", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Button(
                onClick = { currentSubTab = "Budget" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentSubTab == "Budget") Color.White else Color.Transparent,
                    contentColor = DarkSlate
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f),
                elevation = null
            ) {
                Text(text = "Budget Control", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (currentSubTab == "Risks") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Project Mitigation Risk Register",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkSlate
                )

                Button(
                    onClick = { showRiskDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MintTeal),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Risk")
                    Text(text = "Add Risk")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(risks) { risk ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Impact badge
                                    BadgePill(
                                        label = "Impact: ${risk.impact}",
                                        color = if (risk.impact == "High") ErrorRed else TechBlue
                                    )

                                    // Probability badge
                                    BadgePill(
                                        label = "Prob: ${risk.probability}",
                                        color = if (risk.probability == "High") ErrorRed else SoftYellow
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteRisk(risk.id) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed.copy(0.7f))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = risk.riskDescription,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DarkSlate
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Mitigation Action Plan:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFF5F6368)
                            )
                            Text(
                                text = risk.mitigationPlan,
                                fontSize = 12.sp,
                                color = DarkSlate
                            )
                        }
                    }
                }
            }
        } else {
            // BUDGET SUB-TAB
            Text(
                text = "Resource Cost Allocation Tracking",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DarkSlate
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(budgets) { budget ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = budget.category,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = DarkSlate
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Planned: $${"%,.0f".format(budget.plannedCost)} | Actual: $${"%,.0f".format(budget.actualCost)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF5F6368)
                                )
                            }

                            val difference = budget.plannedCost - budget.actualCost
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (difference >= 0) "+$${"%,.0f".format(difference)}" else "-$${"%,.0f".format(-difference)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (difference >= 0) MintTeal else ErrorRed
                                )
                                Text(
                                    text = if (difference >= 0) "Under Allocation" else "🚨 Over Allocation",
                                    fontSize = 10.sp,
                                    color = if (difference >= 0) Color(0xFF5F6368) else ErrorRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRiskDialog) {
        AddRiskDialog(
            onDismiss = { showRiskDialog = false },
            onConfirm = { description, impact, probability, mitigation ->
                viewModel.addRisk(
                    RiskEntity(
                        riskDescription = description,
                        impact = impact,
                        probability = probability,
                        mitigationPlan = mitigation
                    )
                )
                showRiskDialog = false
            }
        )
    }
}

@Composable
fun BadgePill(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AddRiskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var riskDescription by remember { mutableStateOf("") }
    var impact by remember { mutableStateOf("High") }
    var probability by remember { mutableStateOf("Medium") }
    var mitigationPlan by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = "Add Threat Register Card", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = riskDescription,
                    onValueChange = { riskDescription = it },
                    label = { Text("Risk / Threat Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "Impact Severity", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("High", "Medium", "Low").forEach { level ->
                        val active = impact == level
                        Button(
                            onClick = { impact = level },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) MintTeal else BorderSlate,
                                contentColor = if (active) Color.White else DarkSlate
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = level, fontSize = 11.sp)
                        }
                    }
                }

                Text(text = "Probability Rate", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("High", "Medium", "Low").forEach { level ->
                        val active = probability == level
                        Button(
                            onClick = { probability = level },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) MintTeal else BorderSlate,
                                contentColor = if (active) Color.White else DarkSlate
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = level, fontSize = 11.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = mitigationPlan,
                    onValueChange = { mitigationPlan = it },
                    label = { Text("Mitigation Strategy Plan") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (riskDescription.isNotBlank() && mitigationPlan.isNotBlank()) {
                                onConfirm(riskDescription, impact, probability, mitigationPlan)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintTeal)
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. Raw SQL SANDBOX TAB (Data analytics)
// ==========================================
@Composable
fun SqlSandboxTab(viewModel: ProjectViewModel) {
    val queryText by viewModel.queryText.collectAsStateWithLifecycle()
    val selectedIndex by viewModel.selectedQueryIndex.collectAsStateWithLifecycle()
    val queryResult by viewModel.queryResult.collectAsStateWithLifecycle()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "SQL Analytics Sandbox",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = DarkSlate
        )
        Text(
            text = "Execute direct queries against our Room SQLite DB. Modify elements & evaluate velocities.",
            fontSize = 12.sp,
            color = Color(0xFF444746)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Prebuilt SQL Row Layout
        Text(text = "Pre-defined Project Reports:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkSlate)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ProjectViewModel.PREBUILT_QUERIES.size) { index ->
                val queryObj = ProjectViewModel.PREBUILT_QUERIES[index]
                val active = selectedIndex == index
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (active) DarkSlate else Color.White
                    ),
                    modifier = Modifier
                        .clickable { viewModel.selectPrebuiltQuery(index) }
                        .testTag("prebuilt_query_card_$index"),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Text(
                        text = queryObj.title,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = if (active) Color.White else DarkSlate,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Large raw query text field editor
        OutlinedTextField(
            value = queryText,
            onValueChange = { viewModel.updateQueryText(it) },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("sql_editor_input"),
            textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp
            ),
            label = { Text("Query SQLite Compiler Engine") },
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { viewModel.runQuery(queryText) },
            colors = ButtonDefaults.buttonColors(containerColor = MintTeal),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("run_query_button"),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Execute query", tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "EXECUTE LIVE ROOM QUERY", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live grid output
        Text(text = "DB Query Results Sheet:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkSlate)
        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, BorderSlate, RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            val result = queryResult
            if (result == null || result.headers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Execute a query to fetch table database records", color = Color(0xFF5F6368), fontSize = 12.sp)
                }
            } else {
                SQLResultTable(result)
            }
        }
    }
}

@Composable
fun SQLResultTable(result: com.example.data.QueryResult) {
    val scrollStateHorizontal = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollStateHorizontal)
                .background(DarkSlate)
                .padding(vertical = 10.dp)
        ) {
            result.headers.forEach { header ->
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = header,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Rows
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(result.rows) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollStateHorizontal)
                        .padding(vertical = 8.dp)
                        .drawBehind {
                            drawLine(
                                color = BorderSlate,
                                start = Offset(0f, size.height),
                                end = Offset(size.width, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                ) {
                    row.forEach { cell ->
                        Box(
                            modifier = Modifier
                                .width(150.dp)
                                .padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = cell,
                                color = DarkSlate,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. PYTHON RUNNER TAB SCREEN (Automation scripts)
// ==========================================
@Composable
fun PythonAutoTab(viewModel: ProjectViewModel) {
    var selectedScriptId by remember { mutableStateOf(1) }
    val logs by viewModel.pythonLogs.collectAsStateWithLifecycle()
    val isRunning by viewModel.pythonIsRunning.collectAsStateWithLifecycle()
    val chartOut by viewModel.pythonGeneratedChart.collectAsStateWithLifecycle()

    val currentScript = ProjectViewModel.PYTHON_SCRIPTS.find { it.id == selectedScriptId } ?: return

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Python Report Automation",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = DarkSlate
        )
        Text(
            text = "Simulate analytical administrative Python scripts running on tasks databases.",
            fontSize = 12.sp,
            color = Color(0xFF444746)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Script choices buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProjectViewModel.PYTHON_SCRIPTS.forEach { script ->
                val active = selectedScriptId == script.id
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedScriptId = script.id },
                    colors = CardDefaults.cardColors(
                        containerColor = if (active) DarkSlate else Color.White
                    ),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = script.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (active) Color.White else DarkSlate
                        )
                        Text(
                            text = script.filename,
                            fontSize = 10.sp,
                            color = if (active) Color(0xFFD1D5DB) else Color(0xFF5F6368)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Code Area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "📄 ${currentScript.filename}", color = AccentLime, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "python 3.10", color = Color(0xFF94A3B8), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = currentScript.code,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = Color.White,
                    lineHeight = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.runPythonScript(selectedScriptId) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRunning) Color.Gray else MintTeal
            ),
            enabled = !isRunning,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isRunning) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Running Script...")
            } else {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Compile and Run Script", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Visual Terminal Logs Output
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black),
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "TERMINAL STDOUT OUTPUT:", color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Spacer(modifier = Modifier.height(6.dp))

                if (logs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Terminal inactive. Press compile to start job execution logs.", color = Color.DarkGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(logs) { logLine ->
                            Text(
                                text = logLine,
                                color = if (logLine.contains("SUCCESS") || logLine.contains("successfully")) AccentLime else if (logLine.contains("🚨") || logLine.contains("delayed")) ErrorRed else Color.LightGray,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        // If chart is generated, present a simulated popup of the report
        if (chartOut != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = AccentLime.copy(0.12f)),
                border = BorderStroke(1.dp, AccentLime)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.InsertDriveFile, contentDescription = null, tint = AccentLime)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (chartOut == "budget_chart") "SUCCESS: Consolidated PDF exported!" else "SUCCESS: Slack Triggered!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = DarkSlate
                        )
                        Text(
                            text = if (chartOut == "budget_chart") "Report exported to system folder: /output/variance_bar_charts.pdf" else "Mock Trello sync: POST alert sent directly into sandbox channel payload.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. AGILE METHODOLOGY & SCRUM Retrospective Board
// ==========================================
@Composable
fun AgileGuideTab() {
    val scrollState = rememberScrollState()

    // Retrospective states to allow user contribution
    var showRetroDialog by remember { mutableStateOf(false) }
    var selectedColumn by remember { mutableStateOf("What Went Well") }
    var inputRetroText by remember { mutableStateOf("") }

    val retroItems = remember {
        mutableStateListOf(
            RetroItem("Scrum daily standups completed before 10 AM established strong alignment.", "What Went Well"),
            RetroItem("KSP is configured properly. Real-time testing is functional.", "What Went Well"),
            RetroItem("SQLite Sandbox allows live SQL reporting audits.", "What Went Well"),
            RetroItem("Initial scope creep delayed IAM architecture specs review slightly.", "What To Improve"),
            RetroItem("Velocity calculations need dynamic buffers for resource safety.", "What To Improve"),
            RetroItem("Commit to commit velocity under 85% maximum capacity next sprint.", "Action Items"),
            RetroItem("Deploy automations on Sandbox immediately upon sprint onset.", "Action Items")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Agile PM Methodology description
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Agile scrum methodology alignment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkSlate
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "How GWASIP projects leverage scrum ceremonies to achieve outstanding predictability:",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                        
                Spacer(modifier = Modifier.height(10.dp))
                BulletAgile(title = "Sprint Planning", body = "Teams choose items from backlog to execute in the 2-week Sprint. GWASIP uses 42 Story points commitment.")
                BulletAgile(title = "Daily Standups", body = "15-minute syncs identifying blockages early. Keeps the Gantt charts up-to-date in real-time.")
                BulletAgile(title = "Sprint Reviews", body = "Demo of increment showing real SQL Sandbox and running Python reports directly to product owners.")
                BulletAgile(title = "Sprint Retrospective", body = "Review team efficiency and implement improvement cards into the next sprint register.")
            }
        }

        // Live Retrospective Board
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sprint Retrospective Board",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DarkSlate
            )
            Button(
                onClick = { showRetroDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MintTeal)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add retro note")
                Text(text = "Add Retro Card")
            }
        }

        // Columns layout
        listOf("What Went Well", "What To Improve", "Action Items").forEach { column ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = column.uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = when (column) {
                                "What Went Well" -> MintTeal
                                "What To Improve" -> ErrorRed
                                else -> TechBlue
                            }
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.LightGray.copy(0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            val count = retroItems.count { it.column == column }
                            Text(text = "$count items", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        retroItems.filter { it.column == column }.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LightSlate)
                                    .border(BorderStroke(1.dp, BorderSlate), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${item.text}",
                                        fontSize = 12.sp,
                                        color = DarkSlate,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { retroItems.remove(item) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Delete retro", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRetroDialog) {
        Dialog(onDismissRequest = { showRetroDialog = false }) {
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "Add Retrospective Feedback", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    OutlinedTextField(
                        value = inputRetroText,
                        onValueChange = { inputRetroText = it },
                        label = { Text("What happened in the Scrum Sprint?") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Select Retro Column", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("What Went Well", "What To Improve", "Action Items").forEach { col ->
                            val active = selectedColumn == col
                            Button(
                                onClick = { selectedColumn = col },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) MintTeal else BorderSlate,
                                    contentColor = if (active) Color.White else DarkSlate
                                ),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = col.replace("What", "").trim(),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showRetroDialog = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (inputRetroText.isNotBlank()) {
                                    retroItems.add(RetroItem(inputRetroText, selectedColumn))
                                    inputRetroText = ""
                                    showRetroDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MintTeal)
                        ) {
                            Text("Post")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BulletAgile(title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = MintTeal, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkSlate)
            Text(text = body, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

data class RetroItem(
    val text: String,
    val column: String
)
