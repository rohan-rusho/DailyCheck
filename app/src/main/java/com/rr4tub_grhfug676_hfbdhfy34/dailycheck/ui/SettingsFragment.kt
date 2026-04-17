package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.FragmentSettingsBinding
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.viewmodel.TaskViewModel

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnResetData.setOnClickListener {
            showResetConfirmationDialog()
        }

        binding.swHaptic.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                performHapticFeedback()
            }
        }
    }

    private fun performHapticFeedback() {
        val view = binding.swHaptic
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
    }

    private fun showResetConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Reset All Data")
            .setMessage("Are you sure you want to delete all tasks and history? This action cannot be undone.")
            .setPositiveButton("Reset") { _, _ ->
                viewModel.deleteAllTasks()
                Toast.makeText(requireContext(), "All data has been cleared", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
