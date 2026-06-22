package com.mak1m.managermax.domain.model

enum class Priority(val value: Int) {
    NONE(0),
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    URGENT(4);

    companion object {
        fun fromValue(value: Int): Priority {
            return entries.find { it.value == value } ?: NONE
        }
    }
}
