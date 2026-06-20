package com.example.data

import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val database: AppDatabase) {

    private val dao = database.projectDao()

    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    val allRisks: Flow<List<RiskEntity>> = dao.getAllRisks()
    val allBudgets: Flow<List<BudgetEntity>> = dao.getAllBudgets()

    // Task CRUD
    suspend fun insertTask(task: TaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTaskById(id: Int) = dao.deleteTaskById(id)

    // Risk CRUD
    suspend fun insertRisk(risk: RiskEntity) = dao.insertRisk(risk)
    suspend fun updateRisk(risk: RiskEntity) = dao.updateRisk(risk)
    suspend fun deleteRiskById(id: Int) = dao.deleteRiskById(id)

    // Budget CRUD
    suspend fun insertBudget(budget: BudgetEntity) = dao.insertBudget(budget)
    suspend fun updateBudget(budget: BudgetEntity) = dao.updateBudget(budget)
    suspend fun deleteBudgetById(id: Int) = dao.deleteBudgetById(id)

    // Raw SQL Sandbox Execution
    suspend fun executeRawQuery(sql: String): QueryResult {
        return database.executeRawQuery(sql)
    }
}
