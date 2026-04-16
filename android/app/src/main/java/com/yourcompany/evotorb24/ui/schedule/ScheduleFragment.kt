package com.yourcompany.evotorb24.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.yourcompany.evotorb24.databinding.FragmentScheduleBinding
import java.text.SimpleDateFormat
import java.util.*

class ScheduleFragment : Fragment() {
    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ScheduleViewModel by viewModels()
    private val dateFormat = SimpleDateFormat("EEE, d MMMM yyyy", Locale("ru"))

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnPrevDay.setOnClickListener { viewModel.prevDay() }
        binding.btnNextDay.setOnClickListener { viewModel.nextDay() }
        binding.fabNewAppointment.setOnClickListener {
            findNavController().navigate(
                ScheduleFragmentDirections.actionScheduleToNewAppointment()
            )
        }

        viewModel.selectedDate.observe(viewLifecycleOwner) { timestamp ->
            binding.tvDate.text = dateFormat.format(Date(timestamp))
        }

        viewModel.resources.observe(viewLifecycleOwner) { resources ->
            viewModel.appointments.observe(viewLifecycleOwner) { appointments ->
                binding.scheduleGrid.update(resources, appointments) { resourceId, timeSlot ->
                    val action = ScheduleFragmentDirections.actionScheduleToNewAppointment(
                        resourceId = resourceId,
                        startTime = timeSlot
                    )
                    findNavController().navigate(action)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
