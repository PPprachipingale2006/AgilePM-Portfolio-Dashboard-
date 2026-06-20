package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pm_tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val owner: String,
    val status: String, // "Not Started", "In Progress", "Blocked", "Completed"
    val priority: String, // "High", "Medium", "Low"
    val startDate: String, // "YYYY-MM-DD"
    val deadline: String, // "YYYY-MM-DD"
    val durationDays: Int,
    val progressPercent: Int, // 0 to 100
    val sprint: String // "Sprint 1", "Sprint 2", "Backlog"
)

@Entity(tableName = "pm_risks")
data class RiskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val riskDescription: String,
    val impact: String, // "High", "Medium", "Low"
    val probability: String, // "High", "Medium", "Low"
    val mitigationPlan: String
)

@Entity(tableName = "pm_budget")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val plannedCost: Double,
    val actualCost: Double
)
