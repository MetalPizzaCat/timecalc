package com.metalpizzacat.timecalc

data class TimeEntry(
    val hours: Long? = null,
    val minutes: Long? = null,
    val seconds: Long? = null,
    val isNegative: Boolean = true
)
