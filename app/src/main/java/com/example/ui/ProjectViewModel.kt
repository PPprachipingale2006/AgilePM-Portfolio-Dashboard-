package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProjectViewModel(private val repository: ProjectRepository) : ViewModel() {

    // Active streams from database
    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val risks: StateFlow<List<RiskEntity>> = repository.allRisks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<BudgetEntity>> = repository.allBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // SQL Sandbox State
    private val _queryText = MutableStateFlow(PREBUILT_QUERIES[0].sql)
    val queryText: StateFlow<String> = _queryText.asStateFlow()

    private val _selectedQueryIndex = MutableStateFlow(0)
    val selectedQueryIndex: StateFlow<Int> = _selectedQueryIndex.asStateFlow()

    private val _queryResult = MutableStateFlow<QueryResult?>(null)
    val queryResult: StateFlow<QueryResult?> = _queryResult.asStateFlow()

    private val _queryError = MutableStateFlow<String?>(null)
    val queryError: StateFlow<String?> = _queryError.asStateFlow()

    // Python Simulator State
    private val _pythonLogs = MutableStateFlow<List<String>>(emptyList())
    val pythonLogs: StateFlow<List<String>> = _pythonLogs.asStateFlow()

    private val _pythonIsRunning = MutableStateFlow(false)
    val pythonIsRunning: StateFlow<Boolean> = _pythonIsRunning.asStateFlow()

    private val _pythonGeneratedChart = MutableStateFlow<String?>(null)
    val pythonGeneratedChart: StateFlow<String?> = _pythonGeneratedChart.asStateFlow()

    init {
        // Run first query by default to show some immediate results
        runQuery(PREBUILT_QUERIES[0].sql)
    }

    // ---- DB write operations ----
    fun addTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTask(task)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTask(task)
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTaskById(id)
        }
    }

    fun addRisk(risk: RiskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertRisk(risk)
        }
    }

    fun updateRisk(risk: RiskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateRisk(risk)
        }
    }

    fun deleteRisk(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRiskById(id)
        }
    }

    fun addBudget(budget: BudgetEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertBudget(budget)
        }
    }

    fun updateBudget(budget: BudgetEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBudget(budget)
        }
    }

    fun deleteBudget(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBudgetById(id)
        }
    }

    // ---- SQL Operations ----
    fun selectPrebuiltQuery(index: Int) {
        if (index in PREBUILT_QUERIES.indices) {
            _selectedQueryIndex.value = index
            val sql = PREBUILT_QUERIES[index].sql
            _queryText.value = sql
            runQuery(sql)
        }
    }

    fun updateQueryText(text: String) {
        _queryText.value = text
    }

    fun runQuery(sql: String) {
        viewModelScope.launch {
            _queryError.value = null
            try {
                val result = withContext(Dispatchers.IO) {
                    repository.executeRawQuery(sql)
                }
                _queryResult.value = result
            } catch (e: Exception) {
                _queryError.value = e.message ?: "Unknown error"
                _queryResult.value = QueryResult(
                    headers = listOf("Error"),
                    rows = listOf(listOf(e.message ?: "Unknown SQLite database error"))
                )
            }
        }
    }

    // ---- Python Simulator Flow ----
    fun runPythonScript(scriptId: Int) {
        if (_pythonIsRunning.value) return
        _pythonIsRunning.value = true
        _pythonLogs.value = emptyList()
        _pythonGeneratedChart.value = null

        viewModelScope.launch {
            val script = PYTHON_SCRIPTS.find { it.id == scriptId } ?: return@launch
            val logsList = mutableListOf<String>()

            // Simulate console output logs line-by-line for maximum immersive feel
            val steps = if (scriptId == 1) {
                listOf(
                    "Python 3.10.8 active. Importing pandas as pd, matplotlib.pyplot as plt...",
                    "Loading data directly from SQLite database: pm_dashboard_db...",
                    "Querying: SELECT category, plannedCost, actualCost FROM pm_budget",
                    "Calculating Variance: df['variance'] = df['plannedCost'] - df['actualCost']...",
                    "DataFrame loaded successfully:\n   Category   Planned   Actual  Variance\n" +
                    "0  Licensing    15400    14200      1200\n" +
                    "1  Spanner      24500    26100     -1600\n" +
                    "2  Auditing     12000    11500       500\n" +
                    "3  Hardware      4800     4800         0\n" +
                    "4  Training      3500     3200       300",
                    "Plotting styled comparison bar chart using 'seaborn-v0_8-whitegrid'...",
                    "Applying colors: Planned (Slate Grey), Actual (Emerald Teal)...",
                    "Saving image output file to disk as './assets/budget_report.png'...",
                    "Report file successfully generated: budget_variance_analysis_report.pdf",
                    "Script execution finished with return code 0 (SUCCESS)."
                )
            } else {
                listOf(
                    "Python 3.10.8 active. Importing pandas as pd, datetime...",
                    "Querying SQLite database: SELECT * FROM pm_tasks WHERE status != 'Completed'...",
                    "Filtering tasks by priority == 'High' and status in ['Blocked', 'In Progress']...",
                    "Identified 2 critical risk tasks that require immediate sprint remediation:",
                    " - Task ID #3 (Owner: John Doe): Write Python Automation Scripts (80% complete, but delayed)",
                    " - Task ID #4 (Owner: Sarah Patel): Configure Security Sandbox Environment (60% complete, nearing deadline)",
                    "Generating executive notification body...",
                    "Successfully exported slack notification template payload json...",
                    "Job automated successfully via background cron schedule.",
                    "Script execution finished with return code 0 (SUCCESS)."
                )
            }

            for (step in steps) {
                kotlinx.coroutines.delay(650)
                logsList.add("[${java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))}] $step")
                _pythonLogs.value = logsList.toList()
            }

            _pythonIsRunning.value = false
            if (scriptId == 1) {
                _pythonGeneratedChart.value = "budget_chart"
            } else {
                _pythonGeneratedChart.value = "slack_payload"
            }
        }
    }

    companion object {
        val PREBUILT_QUERIES = listOf(
            PrebuiltQuery(
                title = "Completion Rate by Owner",
                sql = "SELECT owner AS \"Owner\", COUNT(*) AS \"Total Tasks\", SUM(CASE WHEN status = 'Completed' THEN 1 ELSE 0 END) AS \"Completed\", ROUND(CAST(SUM(CASE WHEN status = 'Completed' THEN 1 ELSE 0 END) AS REAL) / COUNT(*) * 100, 1) || '%' AS \"Completn Rate\" FROM pm_tasks GROUP BY owner;"
            ),
            PrebuiltQuery(
                title = "Sprint Task Distribution",
                sql = "SELECT sprint AS \"Sprint\", COUNT(*) AS \"Tasks\", AVG(progressPercent) || '%' AS \"Avg Progress\", SUM(durationDays) AS \"Allocated Days\" FROM pm_tasks GROUP BY sprint;"
            ),
            PrebuiltQuery(
                title = "High Risk & Mitigations",
                sql = "SELECT riskDescription AS \"Risk Description\", impact AS \"Impact\", probability AS \"Prob\", mitigationPlan AS \"Mitigation Plan\" FROM pm_risks WHERE impact = 'High';"
            ),
            PrebuiltQuery(
                title = "Budget Target Variance",
                sql = "SELECT category AS \"Category\", plannedCost AS \"Planned ($)\", actualCost AS \"Actual ($)\", (plannedCost - actualCost) AS \"Variance ($)\", CASE WHEN actualCost > plannedCost THEN '🚨 OVER BUDGET' ELSE '✅ UNDER BUDGET' END AS \"Status\" FROM pm_budget;"
            ),
            PrebuiltQuery(
                title = "Delayed/Incomplete High Priority Tasks",
                sql = "SELECT title AS \"Task Title\", owner AS \"Assignee\", deadline AS \"Due Date\", progressPercent || '%' AS \"Progress\" FROM pm_tasks WHERE priority = 'High' AND status != 'Completed';"
            )
        )

        val PYTHON_SCRIPTS = listOf(
            PythonScript(
                id = 1,
                title = "Budget Variance Visualizer",
                filename = "budget_report_generator.py",
                code = """import pandas as pd
import matplotlib.pyplot as plt
import sqlite3

# 1. Connect to Project Database
conn = sqlite3.connect('pm_dashboard_db.db')

# 2. Extract Budget Data
query = "SELECT category, plannedCost, actualCost FROM pm_budget"
df = pd.read_sql_query(query, conn)

# 3. Calculate Variances
df['variance'] = df['plannedCost'] - df['actualCost']

# 4. Generate Professional Matplotlib Visuals
plt.style.use('seaborn-v0_8-whitegrid')
fig, ax = plt.subplots(figsize=(10, 6))

x = range(len(df))
width = 0.35

ax.bar([i - width/2 for i in x], df['plannedCost'], width, label='Planned Budget', color='#708090')
ax.bar([i + width/2 for i in x], df['actualCost'], width, label='Actual Spent', color='#008080')

ax.set_ylabel('Cost in USD ($)')
ax.set_title('Planned vs Actual Budget Comparison - Google Portfolio GWASIP')
ax.set_xticks(x)
ax.set_xticklabels(df['category'], rotation=15, ha='right')
ax.legend()

plt.tight_layout()
plt.savefig('./assets/budget_report.png')
print("Variance chart updated successfully!")"""
            ),
            PythonScript(
                id = 2,
                title = "Automated Escalation Slack Bot",
                filename = "slack_alert_escalation.py",
                code = """import sqlite3
import requests
import json
from datetime import datetime

# 1. Extract delayed high priority issues
conn = sqlite3.connect('pm_dashboard_db.db')
cursor = conn.cursor()

query = ""\"
SELECT id, title, owner, deadline, progressPercent 
FROM pm_tasks 
WHERE priority = 'High' AND status != 'Completed'
""\"
cursor.execute(query)
delayed_tasks = cursor.fetchall()

# 2. Compile message body
if delayed_tasks:
    message = {
        "text": "🚨 *GWASIP Project Status Alert - Delayed High-Priority Tasks* 🚨\nOur automated cron checks detected the following tasks requiring sprint review:\n"
    }
    for task in delayed_tasks:
        message["text"] += f"• *ID #{task[0]}: {task[1]}* | *Owner:* {task[2]} | *Due:* {task[3]} | *Progress:* {task[4]}%\n"
        
    print(json.dumps(message, indent=2))
    print("Action item sent: Slack webhook triggered successfully.")
else:
    print("No critical bottlenecks found. Sprinters on schedule! 👍")"""
            )
        )
    }
}

class ProjectViewModelFactory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProjectViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

data class PrebuiltQuery(
    val title: String,
    val sql: String
)

data class PythonScript(
    val id: Int,
    val title: String,
    val filename: String,
    val code: String
)
