package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.FragmentHistoryBinding
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.adapter.HistoryAdapter
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.adapter.HistoryItem
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = HistoryAdapter()
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter

        viewModel.allTasks.observe(viewLifecycleOwner) { tasks ->
            val groupedTasks = tasks.groupBy { it.date }
            val historyItems = groupedTasks.map { (date, tasksInDate) ->
                val total = tasksInDate.size
                val completed = tasksInDate.count { it.isCompleted }
                val percentage = if (total > 0) (completed * 100) / total else 0
                
                // Parse date for better display
                val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val sdfDate = SimpleDateFormat("MMM dd", Locale.getDefault())
                val sdfDay = SimpleDateFormat("EEEE", Locale.getDefault())
                
                val parsedDate = sdfInput.parse(date)
                val dateLabel = if (parsedDate != null) sdfDate.format(parsedDate) else date
                val dayLabel = if (parsedDate != null) sdfDay.format(parsedDate).uppercase() else ""

                val status = when {
                    percentage == 100 -> "COMPLETED"
                    percentage >= 80 -> "EXCELLENT"
                    percentage >= 50 -> "GREAT PROGRESS"
                    else -> "HALFWAY"
                }

                val summary = "$completed of $total tasks completed"

                HistoryItem(dateLabel, dayLabel, percentage, status, summary)
            }
            // Sort by date descending (assuming YYYY-MM-DD format for keys)
            adapter.submitList(historyItems.sortedByDescending { it.date })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
