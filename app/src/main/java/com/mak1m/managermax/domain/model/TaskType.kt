package com.mak1m.managermax.domain.model

enum class TaskType {
    STANDARD,        // Обычная задача
    QUICK_REMINDER,  // Просто напоминание в указанное время
    PERFORMED,       // Выполняемая задача с отслеживанием времени
    COMBINED,        // Напоминание + отслеживание времени
    POMODORO,        // Задача с техникой Помодоро
    GTD_INBOX,       // GTD: входящие
    GTD_NEXT_ACTION, // GTD: следующие действия
    GTD_SOMEDAY,     // GTD: когда-нибудь/может быть
    GTD_REFERENCE    // GTD: справочные материалы
}
