package com.quirozrodriguez.carwashmanagement.data.local.enumclass

enum class EstadoCita(val label: String) {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada"),
    NO_ASISTIO("No asistió")
}