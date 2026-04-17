package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.FragmentDashboardBinding
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.adapter.TaskAdapter
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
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
        binding.rvRecentTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentTasks.adapter = adapter

        viewModel.tasksToday.observe(viewLifecycleOwner) { tasks ->
            val total = tasks.size
            val completed = tasks.count { it.isCompleted }
            
            val percentage = if (total > 0) (completed * 100) / total else 0
            binding.tvPercentage.text = "$percentage%"
            binding.tvProgressDetails.text = "$completed of $total tasks completed"
            binding.progressBar.progress = percentage

            // Show only first 3 tasks as "recent"
            adapter.submitList(tasks.take(3))
        }

        binding.btnGoToChecklist.setOnClickListener {
            (activity as? com.rr4tub_grhfug676_hfbdhfy34.dailycheck.MainActivity)?.let { mainActivity ->
                try {
                    val viewPager = mainActivity.findViewById<androidx.viewpager2.widget.ViewPager2>(com.rr4tub_grhfug676_hfbdhfy34.dailycheck.R.id.viewPager)
                    viewPager.currentItem = 1
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }

        binding.ivLeaf.setOnClickListener {
            (activity as? com.rr4tub_grhfug676_hfbdhfy34.dailycheck.MainActivity)?.openDrawer()
        }

        binding.ivAvatar.setOnClickListener {
            // Navigate to Settings/Profile
            (activity as? com.rr4tub_grhfug676_hfbdhfy34.dailycheck.MainActivity)?.let { mainActivity ->
                try {
                    val viewPager = mainActivity.findViewById<androidx.viewpager2.widget.ViewPager2>(com.rr4tub_grhfug676_hfbdhfy34.dailycheck.R.id.viewPager)
                    viewPager.currentItem = 3
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
