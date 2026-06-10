package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "operation_logs")
data class OperationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val logType: String, // "LOGISTICS" or "FISCAL"
    val hubFrom: String = "",
    val hubTo: String = "",
    val cargoType: String = "",
    val seasonality: String = "",
    val description: String = "",
    val complianceStatus: String = "COMPLIANT", // "COMPLIANT" or "RISK"
    val complianceRuleMatched: String = "",
    val nif: String = "",
    val nis: String = "",
    val rc: String = "",
    val articleImposition: String = "",
    val subtotal: Double = 0.0,
    val tvaRate: Double = 0.0,
    val tvaAmount: Double = 0.0,
    val totalTtc: Double = 0.0,
    val systemRoleConfirmation: String = ""
)
