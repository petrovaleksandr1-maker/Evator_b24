package com.yourcompany.evotorb24.ui.schedule

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import com.yourcompany.evotorb24.data.db.entities.AppointmentEntity
import com.yourcompany.evotorb24.data.db.entities.ResourceEntity
import java.util.Calendar

/**
 * Кастомный View для отображения расписания в виде сетки:
 * строки = временные слоты (каждые 30 мин), столбцы = ресурсы.
 */
class ScheduleGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paintHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5F5F5")
    }
    private val paintHeaderText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#333333")
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }
    private val paintTimeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#888888")
        textSize = 24f
        textAlign = Paint.Align.RIGHT
    }
    private val paintGrid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0E0E0")
        strokeWidth = 1f
    }
    private val paintAppointment = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1976D2")
    }
    private val paintAppointmentText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 22f
    }

    private val timeColWidth = 120f
    private val headerHeight = 80f
    private val slotHeight = 60f
    private val startHour = 8
    private val endHour = 21
    private val slotsPerHour = 2 // каждые 30 мин

    private var resources: List<ResourceEntity> = emptyList()
    private var appointments: List<AppointmentEntity> = emptyList()
    private var onSlotClick: ((resourceId: Long, startTime: Long) -> Unit)? = null

    private val gestureDetector = GestureDetector(context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                handleTap(e.x, e.y)
                return true
            }
        })

    fun update(
        resources: List<ResourceEntity>,
        appointments: List<AppointmentEntity>,
        onSlotClick: (resourceId: Long, startTime: Long) -> Unit
    ) {
        this.resources = resources
        this.appointments = appointments
        this.onSlotClick = onSlotClick
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val totalSlots = (endHour - startHour) * slotsPerHour
        val desiredHeight = (headerHeight + totalSlots * slotHeight).toInt()
        setMeasuredDimension(
            MeasureSpec.getSize(widthMeasureSpec),
            desiredHeight
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (resources.isEmpty()) return

        val colWidth = (width - timeColWidth) / resources.size

        // Заголовки ресурсов
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, paintHeader)
        resources.forEachIndexed { i, res ->
            val x = timeColWidth + i * colWidth + colWidth / 2
            canvas.drawText(res.name, x, headerHeight - 24f, paintHeaderText)
        }

        // Временные слоты
        val totalSlots = (endHour - startHour) * slotsPerHour
        for (slot in 0 until totalSlots) {
            val y = headerHeight + slot * slotHeight
            val hour = startHour + slot / slotsPerHour
            val min = if (slot % slotsPerHour == 0) "00" else "30"
            canvas.drawText("%02d:%s".format(hour, min), timeColWidth - 8f, y + slotHeight / 2 + 8f, paintTimeText)
            canvas.drawLine(timeColWidth, y, width.toFloat(), y, paintGrid)
        }

        // Вертикальные линии
        for (i in 0..resources.size) {
            val x = timeColWidth + i * colWidth
            canvas.drawLine(x, headerHeight, x, height.toFloat(), paintGrid)
        }

        // Записи
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, startHour); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        appointments.forEach { appt ->
            val resIdx = resources.indexOfFirst { it.id == appt.resourceId }
            if (resIdx < 0) return@forEach

            val startOffsetMs = appt.startTime - today.timeInMillis
            val endOffsetMs = appt.endTime - today.timeInMillis
            val startSlot = startOffsetMs / (30 * 60 * 1000f)
            val endSlot = endOffsetMs / (30 * 60 * 1000f)

            val left = timeColWidth + resIdx * colWidth + 4f
            val top = headerHeight + startSlot * slotHeight + 2f
            val right = timeColWidth + (resIdx + 1) * colWidth - 4f
            val bottom = headerHeight + endSlot * slotHeight - 2f

            if (bottom > top) {
                canvas.drawRoundRect(RectF(left, top, right, bottom), 8f, 8f, paintAppointment)
                canvas.drawText(
                    appt.notes.ifEmpty { "Запись" },
                    left + 8f, top + 28f, paintAppointmentText
                )
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(event)
        return true
    }

    private fun handleTap(x: Float, y: Float) {
        if (resources.isEmpty() || y < headerHeight) return
        val colWidth = (width - timeColWidth) / resources.size
        val colIdx = ((x - timeColWidth) / colWidth).toInt()
        if (colIdx < 0 || colIdx >= resources.size) return

        val slot = ((y - headerHeight) / slotHeight).toInt()
        val hour = startHour + slot / slotsPerHour
        val min = if (slot % slotsPerHour == 0) 0 else 30

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        onSlotClick?.invoke(resources[colIdx].id, cal.timeInMillis)
    }
}
