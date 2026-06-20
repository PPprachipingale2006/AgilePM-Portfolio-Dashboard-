package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    // ---- TASKS Operations ----
    @Query("SELECT * FROM pm_tasks ORDER BY deadline ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM pm_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    // ---- RISKS Operations ----
    @Query("SELECT * FROM pm_risks")
    fun getAllRisks(): Flow<List<RiskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRisk(risk: RiskEntity)

    @Update
    suspend fun updateRisk(risk: RiskEntity)

    @Query("DELETE FROM pm_risks WHERE id = :id")
    suspend fun deleteRiskById(id: Int)

    // ---- BUDGET Operations ----
    @Query("SELECT * FROM pm_budget")
    fun getAllBudgets(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)

    @Update
    suspend fun updateBudget(budget: BudgetEntity)

    @Query("DELETE FROM pm_budget WHERE id = :id")
    suspend fun deleteBudgetById(id: Int)
}
