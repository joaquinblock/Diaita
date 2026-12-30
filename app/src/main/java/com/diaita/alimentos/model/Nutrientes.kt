package com.diaita.alimentos.model

import androidx.room.ColumnInfo

/** Lo que suma una vista. Un nutriente en `null` está pendiente en todas las partes, no en 0. */
data class Nutrientes(
    @ColumnInfo(name = "calorias_kcal") val caloriasKcal: Double?,
    @ColumnInfo(name = "proteinas_g") val proteinasG: Double?,
    @ColumnInfo(name = "grasas_g") val grasasG: Double?,
    @ColumnInfo(name = "carbohidratos_disponibles_g") val carbohidratosDisponiblesG: Double?,
    @ColumnInfo(name = "azucares_g") val azucaresG: Double?,
    @ColumnInfo(name = "fibra_g") val fibraG: Double?,
)
