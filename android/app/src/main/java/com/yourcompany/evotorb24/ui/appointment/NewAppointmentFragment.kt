package com.yourcompany.evotorb24.ui.appointment

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.yourcompany.evotorb24.databinding.FragmentNewAppointmentBinding
import com.yourcompany.evotorb24.data.db.entities.ResourceEntity
import com.yourcompany.evotorb24.data.db.entities.ServiceEntity
import java.text.SimpleDateFormat
import java.util.*

class NewAppointmentFragment : Fragment() {
    private var _binding: FragmentNewAppointmentBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewAppointmentViewModel by viewModels()
    private val args: NewAppointmentFragmentArgs by navArgs()
    private val dtFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru"))

    private var resourcesList: List<ResourceEntity> = emptyList()
    private var servicesList: List<ServiceEntity> = emptyList()
    private var selectedCalendar = Calendar.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNewAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Предзаполнение из аргументов навигации
        if (args.startTime > 0) {
            selectedCalendar.timeInMillis = args.startTime
            updateDateTimeDisplay()
        }

        setupClientSearch()
        setupResourceSpinner()
        setupServiceSpinner()
        setupDateTimePicker()
        setupSaveButton()
        observeViewModel()
    }

    private fun setupClientSearch() {
        binding.btnSelectClient.setOnClickListener {
            val query = binding.etClientSearch.text.toString()
            if (query.length < 2) return@setOnClickListener
            viewModel.searchClients(query) { clients ->
                if (clients.isEmpty()) {
                    Snackbar.make(binding.root, "Клиент не найден", Snackbar.LENGTH_SHORT).show()
                    return@searchClients
                }
                val names = clients.map { "${it.name} (${it.phone})" }.toTypedArray()
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Выберите клиента")
                    .setItems(names) { _, i -> viewModel.setClient(clients[i]) }
                    .show()
            }
        }
    }

    private fun setupResourceSpinner() {
        viewModel.resources.observe(viewLifecycleOwner) { resources ->
            resourcesList = resources
            val adapter = ArrayAdapter(requireContext(),
                android.R.layout.simple_spinner_item, resources.map { it.name })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerResource.adapter = adapter

            // Предвыбор из аргументов
            if (args.resourceId > 0) {
                val idx = resources.indexOfFirst { it.id == args.resourceId }
                if (idx >= 0) {
                    binding.spinnerResource.setSelection(idx)
                    viewModel.setResource(resources[idx])
                }
            }
        }
        binding.spinnerResource.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (resourcesList.isNotEmpty()) viewModel.setResource(resourcesList[pos])
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    private fun setupServiceSpinner() {
        viewModel.services.observe(viewLifecycleOwner) { services ->
            servicesList = services
            val adapter = ArrayAdapter(requireContext(),
                android.R.layout.simple_spinner_item,
                services.map { "${it.name} — ${it.price.toInt()} ₽ (${it.durationMinutes} мин)" })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerService.adapter = adapter
        }
        binding.spinnerService.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (servicesList.isNotEmpty()) viewModel.setService(servicesList[pos])
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    private fun setupDateTimePicker() {
        binding.btnPickDateTime.setOnClickListener {
            DatePickerDialog(requireContext(), { _, y, m, d ->
                selectedCalendar.set(y, m, d)
                TimePickerDialog(requireContext(), { _, h, min ->
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, h)
                    selectedCalendar.set(Calendar.MINUTE, min)
                    viewModel.setStartTime(selectedCalendar.timeInMillis)
                    updateDateTimeDisplay()
                }, selectedCalendar.get(Calendar.HOUR_OF_DAY), selectedCalendar.get(Calendar.MINUTE), true).show()
            }, selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun updateDateTimeDisplay() {
        binding.tvSelectedDateTime.text = dtFormat.format(selectedCalendar.time)
        viewModel.setStartTime(selectedCalendar.timeInMillis)
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            viewModel.save(binding.etNotes.text.toString())
        }
    }

    private fun observeViewModel() {
        viewModel.selectedClient.observe(viewLifecycleOwner) { client ->
            binding.tvSelectedClient.text = client?.let { "${it.name}\n${it.phone}" } ?: "Не выбран"
        }
        viewModel.saved.observe(viewLifecycleOwner) { id ->
            if (id > 0) findNavController().navigateUp()
        }
        viewModel.error.observe(viewLifecycleOwner) { msg ->
            Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
