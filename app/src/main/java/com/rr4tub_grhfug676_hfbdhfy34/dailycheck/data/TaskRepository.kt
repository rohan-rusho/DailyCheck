package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.data

import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.model.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun getTasksByDate(date: String): Flow<List<Task>> = taskDao.getTasksByDate(date)

    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun insertTask(task: Task) = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun deleteAllTasks() = taskDao.deleteAllTasks()

    suspend fun getTaskById(taskId: Int): Task? = taskDao.getTaskById(taskId)
}
