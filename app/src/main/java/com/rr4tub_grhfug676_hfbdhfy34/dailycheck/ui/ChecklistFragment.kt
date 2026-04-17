package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui

import android.content.Intent
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.DialogAddTaskBinding
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.FragmentChecklistBinding
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.adapter.TaskAdapter
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

class ChecklistFragment : Fragment() {

    private var _binding: FragmentChecklistBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChecklistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val sdf = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
        binding.tvDate.text = sdf.format(Date()).uppercase()

        val adapter = TaskAdapter(
            onTaskClick = { task ->
                val intent = Intent(requireContext(), TaskDetailActivity::class.java).apply {
                    putExtra("TASK_ID", task.id)
                }
                startActivity(intent)
            },
            onTaskCheckedChange = { task, isChecked ->
                viewModel.toggleTaskCompletion(task, isChecked)
            }
        )

        binding.rvTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTasks.adapter = adapter

        viewModel.tasksToday.observe(viewLifecycleOwner) { tasks ->
            adapter.submitList(tasks)
        }

        binding.fabAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun showAddTaskDialog() {
        val dialogBinding = DialogAddTaskBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext(), android.R.style.Theme_Material_Light_NoActionBar_Fullscreen)
            .setView(dialogBinding.root)
            .create()

        // Setup Categories
        val categories = arrayOf("Work", "Personal", "Health", "Study", "Shopping", "Others")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        dialogBinding.actvCategory.setAdapter(categoryAdapter)

        // Setup Time Picker
        dialogBinding.etTaskTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(requireContext(), { _, selectedHour, selectedMinute ->
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                val selectedTime = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, selectedHour)
                    set(Calendar.MINUTE, selectedMinute)
                }.time
                dialogBinding.etTaskTime.setText(timeFormat.format(selectedTime))
            }, hour, minute, false).show()
        }

        dialogBinding.toolbar.setNavigationOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSaveTask.setOnClickListener {
            val title = dialogBinding.etTaskTitle.text.toString()
            val time = dialogBinding.etTaskTime.text.toString()
            val category = dialogBinding.actvCategory.text.toString()
            
            if (title.isNotEmpty()) {
                viewModel.addTask(title, time, category)
                dialog.dismiss()
            } else {
                dialogBinding.etTaskTitle.error = "Title is required"
            }
        }

        dialog.show()
    }

    private fun showDeleteConfirmationDialog(task: com.rr4tub_grhfug676_hfbdhfy34.dailycheck.model.Task) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTask(task)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
