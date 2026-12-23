package com.example.agenda.data.local

import java.util.Calendar

object SeedData {

    fun generate(referenceMillis: Long): List<AppointmentEntity> {
        fun day(offsetDays: Int, hour: Int, minute: Int): Long {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = referenceMillis
            calendar.add(Calendar.DAY_OF_MONTH, offsetDays)
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            return calendar.timeInMillis
        }

        return listOf(
            AppointmentEntity(
                clientName = "María López",
                phone = "5551 2345",
                address = "Avenida Las Américas 123, Zona 10",
                description = "Limpieza profunda de cocina y baños (visita técnica)",
                dateTimeMillis = day(0, 9, 0),
                price = 350.0,
                status = AppointmentStatus.Completed
            ),
            AppointmentEntity(
                clientName = "Carlos Méndez",
                phone = "5556 7890",
                address = "Residencial Las Flores, casa 45, Mixco",
                description = "Reparación de grifo fugando y revisión de tuberías",
                dateTimeMillis = day(0, 14, 30),
                price = 180.0,
                status = AppointmentStatus.Pending
            ),
            AppointmentEntity(
                clientName = "Ana Torres",
                phone = "5551 1223",
                address = "Condado Real, manzana 8, lote 12",
                description = "Instalación de ventilador de techo en la sala",
                dateTimeMillis = day(0, 17, 0),
                price = 220.0,
                status = AppointmentStatus.Pending
            ),
            AppointmentEntity(
                clientName = "Luis García",
                phone = "5554 4332",
                address = "Vista Hermosa 2, calle principal",
                description = "Pintura de habitación principal y pasillo",
                dateTimeMillis = day(1, 8, 0),
                price = 650.0,
                status = AppointmentStatus.Pending
            ),
            AppointmentEntity(
                clientName = "Sofía Ramírez",
                phone = "5559 9887",
                address = "Praderas de la Villa, condominio Las Brisas",
                description = "Desinfección y lavado de alfombras a domicilio",
                dateTimeMillis = day(1, 11, 30),
                price = 290.0,
                status = AppointmentStatus.Pending
            ),
            AppointmentEntity(
                clientName = "Roberto Castro",
                phone = "5553 3445",
                address = "Zona 14, condominio San Jorge",
                description = "Cambio de cerradura principal de acceso",
                dateTimeMillis = day(2, 10, 0),
                price = 410.0,
                status = AppointmentStatus.Pending
            ),
            AppointmentEntity(
                clientName = "Jorge Pineda",
                phone = "5550 0112",
                address = "Petapa, colonia San Rafael",
                description = "Instalación de calentador de gas",
                dateTimeMillis = day(3, 16, 0),
                price = 520.0,
                status = AppointmentStatus.Pending
            ),
            AppointmentEntity(
                clientName = "Elena Ruiz",
                phone = "5557 7665",
                address = "Colonia San Martín, casa 102",
                description = "Revisión eléctrica general y cambio de interruptores",
                dateTimeMillis = day(3, 9, 0),
                price = 270.0,
                status = AppointmentStatus.Cancelled
            ),
            AppointmentEntity(
                clientName = "Lucía Herrera",
                phone = "5558 8990",
                address = "Carretera a El Salvador, km 18",
                description = "Lava y plancha a domicilio (carga semanal)",
                dateTimeMillis = day(5, 7, 30),
                price = 150.0,
                status = AppointmentStatus.Pending
            ),
            AppointmentEntity(
                clientName = "Diego Morales",
                phone = "5552 2441",
                address = "Zona 11, colonia Landívar",
                description = "Desatasco de desagüe principal de cocina",
                dateTimeMillis = day(-1, 12, 0),
                price = 190.0,
                status = AppointmentStatus.Completed
            )
        )
    }
}
