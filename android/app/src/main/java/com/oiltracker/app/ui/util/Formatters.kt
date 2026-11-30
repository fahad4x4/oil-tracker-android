package com.oiltracker.app.ui.util

import java.time.LocalDate
import java.time.format.DateTimeFormatterBuilder
import java.time.format.DecimalStyle
import java.util.Locale

object Formatters {

    private val arabic = Locale("ar", "SA")

    private val fullDateFormatter = DateTimeFormatterBuilder()
        .appendPattern("d MMMM yyyy")
        .toFormatter(arabic)
        .withDecimalStyle(DecimalStyle.STANDARD)

    private val shortDateFormatter = DateTimeFormatterBuilder()
        .appendPattern("d MMM yyyy")
        .toFormatter(arabic)
        .withDecimalStyle(DecimalStyle.STANDARD)

    private val weekdayDateFormatter = DateTimeFormatterBuilder()
        .appendPattern("EEEE، d MMMM")
        .toFormatter(arabic)
        .withDecimalStyle(DecimalStyle.STANDARD)

    fun number(value: Int): String = String.format(Locale.US, "%,d", value)

    fun number(value: Long): String = String.format(Locale.US, "%,d", value)

    fun money(value: Double): String =
        if (value % 1.0 == 0.0) number(value.toLong())
        else String.format(Locale.US, "%,.2f", value)

    fun decimal(value: Double, digits: Int = 3): String =
        String.format(Locale.US, "%.${digits}f", value)

    fun percent(value: Float): String = String.format(Locale.US, "%d%%", (value * 100).toInt())

    fun date(date: LocalDate): String = date.format(fullDateFormatter)

    fun shortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun weekdayDate(date: LocalDate): String = date.format(weekdayDateFormatter)

    fun chartMonth(date: LocalDate): String =
        String.format(Locale.US, "%02d/%02d", date.monthValue, date.year % 100)

}
