package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.data.AppDatabase
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.data.TaskRepository
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.model.Task
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository
    private val currentDate: String

    init {
        val taskDao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(taskDao)
        currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    val tasksToday: LiveData<List<Task>> = repository.getTasksByDate(currentDate).asLiveData()
    val allTasks: LiveData<List<Task>> = repository.getAllTasks().asLiveData()

    fun addTask(title: String, time: String, category: String) {
        viewModelScope.launch {
            val newTask = Task(
                title = title,
                time = time,
                category = category,
                date = currentDate
            )
            repository.insertTask(newTask)
        }
    }

    fun toggleTaskCompletion(task: Task, isCompleted: Boolean) {
        viewModelScope.launch {
            val updatedTask = task.copy(
                isCompleted = isCompleted,
                completedAt = if (isCompleted) System.currentTimeMillis() else null
            )
            repository.updateTask(updatedTask)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun deleteAllTasks() {
        viewModelScope.launch {
            repository.deleteAllTasks()
        }
    }
}
