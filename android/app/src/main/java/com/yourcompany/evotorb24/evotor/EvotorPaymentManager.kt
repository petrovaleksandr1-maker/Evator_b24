package com.yourcompany.evotorb24.evotor

import android.content.Context
import android.content.Intent
import android.util.Log
import ru.evotor.framework.core.action.command.open_receipt_command.OpenSellReceiptCommand
import ru.evotor.framework.receipt.Position
import ru.evotor.framework.receipt.TaxNumber
import java.math.BigDecimal
import java.util.UUID

/**
 * Менеджер оплаты через Evotor SDK.
 * Инициирует продажу/возврат через кассовое приложение Эватор.
 */
class EvotorPaymentManager(private val context: Context) {

    companion object {
        private const val TAG = "EvotorPaymentManager"
        const val REQUEST_CODE_PAYMENT = 1001
        const val REQUEST_CODE_REFUND = 1002
    }

    /**
     * Запускает оплату через кассу Эватор.
     * @param amount сумма в рублях
     * @param serviceName название услуги для чека
     * @param onSuccess callback с номером чека
     * @param onError callback с сообщением об ошибке
     */
    fun pay(
        amount: Double,
        serviceName: String,
        onSuccess: (receiptId: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        try {
            val position = Position.Builder.newInstance(
                UUID.randomUUID().toString(),
                null,
                serviceName,
                "шт",
                0,
                BigDecimal.valueOf(amount),
                BigDecimal.ONE
            )
                .setTaxNumber(TaxNumber.VAT_NO_VAT)
                .build()

            val command = OpenSellReceiptCommand(listOf(position), emptyList())
            command.process(context) { commandResult ->
                if (commandResult.data != null) {
                    val receiptId = commandResult.data?.getStringExtra("receiptUuid")
                        ?: UUID.randomUUID().toString()
                    onSuccess(receiptId)
                } else {
                    onError(commandResult.errorDescription ?: "Неизвестная ошибка")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка оплаты", e)
            onError(e.message ?: "Ошибка инициализации оплаты")
        }
    }

    /**
     * Запускает возврат через кассу Эватор.
     * @param receiptId UUID чека для возврата
     * @param amount сумма возврата
     * @param onSuccess callback при успехе
     * @param onError callback с сообщением об ошибке
     */
    fun refund(
        receiptId: String,
        amount: Double,
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit
    ) {
        try {
            // Открываем чек возврата через Intent Эватор
            val intent = Intent("ru.evotor.intent.action.SELL").apply {
                putExtra("receiptUuid", receiptId)
                putExtra("isRefund", true)
                putExtra("amount", amount)
            }
            context.startActivity(intent)
            onSuccess()
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка возврата", e)
            onError(e.message ?: "Ошибка инициализации возврата")
        }
    }
}
