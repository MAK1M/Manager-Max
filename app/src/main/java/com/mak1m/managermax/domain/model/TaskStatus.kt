package com.mak1m.managermax.domain.model

enum class TaskStatus {
    TODO,         // В списке дел
    PENDING,      // Ожидает выполнения
    IN_PROGRESS,  // В работе
    PAUSED,       // Приостановлено
    COMPLETED     // Завершено
}
