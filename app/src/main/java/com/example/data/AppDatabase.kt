package com.example.data

import android.content.Context
import android.database.Cursor
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [TaskEntity::class, RiskEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao

    // Raw SQL Execution Helper
    fun executeRawQuery(sql: String): QueryResult {
        val readableDb = this.openHelper.readableDatabase
        var cursor: Cursor? = null
        try {
            cursor = readableDb.query(sql)
            if (cursor == null) {
                return QueryResult(headers = emptyList(), rows = emptyList())
            }

            val headers = cursor.columnNames.toList()
            val rows = mutableListOf<List<String>>()

            while (cursor.moveToNext()) {
                val row = mutableListOf<String>()
                for (i in 0 until cursor.columnCount) {
                    val value = try {
                        when (cursor.getType(i)) {
                            Cursor.FIELD_TYPE_NULL -> "NULL"
                            Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(i).toString()
                            Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(i).toString()
                            Cursor.FIELD_TYPE_STRING -> cursor.getString(i) ?: ""
                            Cursor.FIELD_TYPE_BLOB -> "[BLOB]"
                            else -> cursor.getString(i) ?: ""
                        }
                    } catch (e: Exception) {
                        ""
                    }
                    row.add(value)
                }
                rows.add(row)
            }

            return QueryResult(headers = headers, rows = rows)
        } catch (e: Exception) {
            return QueryResult(
                headers = listOf("Error"),
                rows = listOf(listOf(e.message ?: "Unknown SQLite database error"))
            )
        } finally {
            cursor?.close()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pm_dashboard_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.projectDao())
                }
            }
        }

        suspend fun populateDatabase(dao: ProjectDao) {
            // Populate Tasks
            val tasks = listOf(
                TaskEntity(
                    title = "Conduct Stakeholder Review & Scope Definition",
                    owner = "Alex Rivera",
                    status = "Completed",
                    priority = "High",
                    startDate = "2026-06-01",
                    deadline = "2026-06-05",
                    durationDays = 4,
                    progressPercent = 100,
                    sprint = "Sprint 1"
                ),
                TaskEntity(
                    title = "Design IAM Architecture & Security Guidelines",
                    owner = "Megan Chen",
                    status = "Completed",
                    priority = "High",
                    startDate = "2026-06-05",
                    deadline = "2026-06-12",
                    durationDays = 7,
                    progressPercent = 100,
                    sprint = "Sprint 1"
                ),
                TaskEntity(
                    title = "Write Python Automation Scripts for Onboarding",
                    owner = "John Doe",
                    status = "In Progress",
                    priority = "Medium",
                    startDate = "2026-06-10",
                    deadline = "2026-06-18",
                    durationDays = 8,
                    progressPercent = 80,
                    sprint = "Sprint 1"
                ),
                TaskEntity(
                    title = "Configure Security Sandbox Environment for testing",
                    owner = "Sarah Patel",
                    status = "In Progress",
                    priority = "High",
                    startDate = "2026-06-12",
                    deadline = "2026-06-22",
                    durationDays = 10,
                    progressPercent = 60,
                    sprint = "Sprint 1"
                ),
                TaskEntity(
                    title = "Audit OAuth2 Consent Apps and scopes",
                    owner = "John Doe",
                    status = "Not Started",
                    priority = "High",
                    startDate = "2026-06-20",
                    deadline = "2026-06-25",
                    durationDays = 5,
                    progressPercent = 0,
                    sprint = "Sprint 2"
                ),
                TaskEntity(
                    title = "Integrate Slack/Trello APIs and synchronize state",
                    owner = "Alex Rivera",
                    status = "Not Started",
                    priority = "Medium",
                    startDate = "2026-06-24",
                    deadline = "2026-06-30",
                    durationDays = 6,
                    progressPercent = 0,
                    sprint = "Sprint 2"
                ),
                TaskEntity(
                    title = "Perform Final Penetration Tests & Audit logs",
                    owner = "Megan Chen",
                    status = "Not Started",
                    priority = "High",
                    startDate = "2026-06-28",
                    deadline = "2026-07-04",
                    durationDays = 6,
                    progressPercent = 0,
                    sprint = "Sprint 2"
                ),
                TaskEntity(
                    title = "Define Risk Retrospective & Business Continuity Plan",
                    owner = "Sarah Patel",
                    status = "Not Started",
                    priority = "Low",
                    startDate = "2026-07-05",
                    deadline = "2026-07-15",
                    durationDays = 10,
                    progressPercent = 0,
                    sprint = "Backlog"
                ),
                TaskEntity(
                    title = "Establish Dashboard UI with HTML/CSS proof-of-concept",
                    owner = "Alex Rivera",
                    status = "Not Started",
                    priority = "Low",
                    startDate = "2026-07-10",
                    deadline = "2026-07-18",
                    durationDays = 8,
                    progressPercent = 0,
                    sprint = "Backlog"
                )
            )

            for (task in tasks) {
                dao.insertTask(task)
            }

            // Populate Risks
            val risks = listOf(
                RiskEntity(
                    riskDescription = "Scope Creep: Stakeholders requesting unapproved integration features during Sprint 2",
                    impact = "High",
                    probability = "Medium",
                    mitigationPlan = "Strict adherence to Change Control Board policy and pre-defined User Story boundaries."
                ),
                RiskEntity(
                    riskDescription = "Security Audit Failure: Legacy OAuth applications failing compliance",
                    impact = "High",
                    probability = "Low",
                    mitigationPlan = "Deploy early automated security scanning tools in Sandbox env and deprecate unsafe apps early."
                ),
                RiskEntity(
                    riskDescription = "API Rate Limiting: Third-party sync limits (Jira/Trello API throttle)",
                    impact = "Medium",
                    probability = "High",
                    mitigationPlan = "Implement local-first repository flow with client-side caching & batched queue requests."
                ),
                RiskEntity(
                    riskDescription = "Resource Constraint: Database admin pulled to support severe legacy incidents",
                    impact = "Medium",
                    probability = "Low",
                    mitigationPlan = "Sparsely load estimates (commit velocity at 80% capacity) to establish healthy buffers."
                )
            )

            for (risk in risks) {
                dao.insertRisk(risk)
            }

            // Populate Budgets
            val budgets = listOf(
                BudgetEntity(
                    category = "Software Licensing & GCP API Usage",
                    plannedCost = 15400.0,
                    actualCost = 14200.0
                ),
                BudgetEntity(
                    category = "Cloud Spanner & Storage Infrastructure",
                    plannedCost = 24500.0,
                    actualCost = 26100.0
                ),
                BudgetEntity(
                    category = "Security Auditing & Audit Contractors",
                    plannedCost = 12000.0,
                    actualCost = 11500.0
                ),
                BudgetEntity(
                    category = "Hardware Security Keys (Titan Keys)",
                    plannedCost = 4800.0,
                    actualCost = 4800.0
                ),
                BudgetEntity(
                    category = "Training & Scrum Certifications",
                    plannedCost = 3500.0,
                    actualCost = 3200.0
                )
            )

            for (budget in budgets) {
                dao.insertBudget(budget)
            }
        }
    }
}

data class QueryResult(
    val headers: List<String>,
    val rows: List<List<String>>
)
