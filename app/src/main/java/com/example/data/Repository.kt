package com.example.data

import kotlinx.coroutines.flow.Flow

class LogRepository(private val operationLogDao: OperationLogDao) {
    val allLogs: Flow<List<OperationLog>> = operationLogDao.getAllLogs()

    suspend fun insertLog(log: OperationLog) {
        operationLogDao.insertLog(log)
    }

    suspend fun deleteLogById(id: Int) {
        operationLogDao.deleteLogById(id)
    }

    suspend fun clearLogs() {
        operationLogDao.clearAllLogs()
    }
}
