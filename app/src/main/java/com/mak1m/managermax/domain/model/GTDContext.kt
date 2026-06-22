package com.mak1m.managermax.domain.model

enum class GTDContext(val displayName: String) {
    HOME("@дом"),
    OFFICE("@офис"),
    PHONE("@телефон"),
    COMPUTER("@компьютер"),
    ERRANDS("@поручения");

    companion object {
        fun fromString(value: String?): GTDContext? {
            return entries.find { it.name == value || it.displayName == value }
        }

        fun getAllContexts(): List<String> = entries.map { it.displayName }
    }
}
