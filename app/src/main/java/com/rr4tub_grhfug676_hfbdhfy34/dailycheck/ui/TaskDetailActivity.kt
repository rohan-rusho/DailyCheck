package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.ActivityTaskDetailBinding
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.model.Task
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding
    private val viewModel: TaskViewModel by viewModels()
    private var currentTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val taskId = intent.getIntExtra("TASK_ID", -1)
        if (taskId == -1) {
            finish()
            return
        }

        setupUI()
        observeTask(taskId)
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Setup Categories
        val categories = arrayOf("Work", "Personal", "Health", "Study", "Shopping", "Others")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(categoryAdapter)

        // Setup Time Picker
        binding.etTaskTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(this, { _, selectedHour, selectedMinute ->
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                val selectedTime = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, selectedHour)
                    set(Calendar.MINUTE, selectedMinute)
                }.time
                binding.etTaskTime.setText(timeFormat.format(selectedTime))
            }, hour, minute, false).show()
        }

        binding.btnSaveTask.setOnClickListener {
            saveChanges()
        }

        binding.btnMarkComplete.setOnClickListener {
            currentTask?.let {
                viewModel.toggleTaskCompletion(it, !it.isCompleted)
                Toast.makeText(this, if (!it.isCompleted) "Task completed!" else "Task uncompleted", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnDeleteTask.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun observeTask(taskId: Int) {
        viewModel.allTasks.observe(this) { tasks ->
            val task = tasks.find { it.id == taskId }
            if (task != null) {
                currentTask = task
                displayTask(task)
            } else {
                // Task might have been deleted
                if (currentTask != null) finish()
            }
        }
    }

    private fun displayTask(task: Task) {
        binding.etTaskTitle.setText(task.title)
        binding.actvCategory.setText(task.category, false)
        binding.etTaskTime.setText(task.time)
        binding.btnMarkComplete.text = if (task.isCompleted) "Mark as Incomplete" else "Mark as Complete"
    }

    private fun saveChanges() {
        val title = binding.etTaskTitle.text.toString()
        val time = binding.etTaskTime.text.toString()
        val category = binding.actvCategory.text.toString()

        if (title.isNotEmpty()) {
            currentTask?.let {
                val updatedTask = it.copy(title = title, time = time, category = category)
                viewModel.updateTask(updatedTask)
                Toast.makeText(this, "Changes saved", Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            binding.etTaskTitle.error = "Title is required"
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task?")
            .setPositiveButton("Delete") { _, _ ->
                currentTask?.let {
                    viewModel.deleteTask(it)
                    finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
