package com.yourcompany.evotorb24.ui.payment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.yourcompany.evotorb24.databinding.FragmentPaymentBinding
import com.yourcompany.evotorb24.evotor.EvotorPaymentManager
import java.text.SimpleDateFormat
import java.util.*

class PaymentFragment : Fragment() {
    private var _binding: FragmentPaymentBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PaymentViewModel by viewModels()
    private val args: PaymentFragmentArgs by navArgs()
    private val dtFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru"))
    private lateinit var paymentManager: EvotorPaymentManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        paymentManager = EvotorPaymentManager(requireContext())
        viewModel.load(args.appointmentId)
        observeViewModel()
        setupButtons()
    }

    private fun observeViewModel() {
        viewModel.appointment.observe(viewLifecycleOwner) { appt ->
            appt ?: return@observe
            binding.tvAmount.text = "%.2f ₽".format(appt.totalAmount)
            binding.tvTime.text = dtFormat.format(Date(appt.startTime))
            binding.tvStatus.text = when (appt.paymentStatus) {
                "paid" -> "Оплачено"
                "refunded" -> "Возврат"
                else -> "Не оплачено"
            }
            binding.btnPay.isEnabled = appt.paymentStatus == "unpaid"
            binding.btnRefund.isEnabled = appt.paymentStatus == "paid"
        }

        viewModel.client.observe(viewLifecycleOwner) { client ->
            binding.tvClient.text = client?.let { "${it.name}\n${it.phone}" } ?: "—"
        }

        viewModel.service.observe(viewLifecycleOwner) { service ->
            binding.tvService.text = service?.name ?: "—"
        }

        viewModel.paymentDone.observe(viewLifecycleOwner) { done ->
            if (done) {
                Snackbar.make(binding.root, "Оплата проведена", Snackbar.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun setupButtons() {
        binding.btnPay.setOnClickListener {
            val appt = viewModel.appointment.value ?: return@setOnClickListener
            val service = viewModel.service.value ?: return@setOnClickListener
            paymentManager.pay(
                amount = appt.totalAmount,
                serviceName = service.name,
                onSuccess = { receiptId ->
                    viewModel.markPaid(appt.id, receiptId)
                },
                onError = { msg ->
                    Snackbar.make(binding.root, "Ошибка оплаты: $msg", Snackbar.LENGTH_LONG).show()
                }
            )
        }

        binding.btnRefund.setOnClickListener {
            val appt = viewModel.appointment.value ?: return@setOnClickListener
            paymentManager.refund(
                receiptId = appt.evotorReceiptId,
                amount = appt.totalAmount,
                onSuccess = {
                    viewModel.markPaid(appt.id, "")
                    Snackbar.make(binding.root, "Возврат выполнен", Snackbar.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                },
                onError = { msg ->
                    Snackbar.make(binding.root, "Ошибка возврата: $msg", Snackbar.LENGTH_LONG).show()
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
