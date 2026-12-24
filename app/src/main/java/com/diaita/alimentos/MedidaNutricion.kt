package com.diaita.alimentos

import androidx.room.ColumnInfo
import androidx.room.DatabaseView
import androidx.room.Embedded

/** Lo que suma una vista. Un nutriente en `null` está pendiente en todas las partes, no en 0. */
data class Nutrientes(
    @ColumnInfo(name = "calorias_kcal") val caloriasKcal: Double?,
    @ColumnInfo(name = "proteinas_g") val proteinasG: Double?,
    @ColumnInfo(name = "grasas_g") val grasasG: Double?,
    @ColumnInfo(name = "carbohidratos_disponibles_g") val carbohidratosDisponiblesG: Double?,
    @ColumnInfo(name = "azucares_g") val azucaresG: Double?,
    @ColumnInfo(name = "fibra_g") val fibraG: Double?,
)

/** Lo que aporta una medida: un huevo grande son 80 g × 0,88 = 70,4 g netos y 100,7 kcal. */
@DatabaseView(
    viewName = "v_medida_nutricion",
    value = """
        WITH medida_neta AS (
          SELECT id_medida, id_alimento, cantidad * factor_comestible AS peso_neto
          FROM medida
        )
        SELECT
          m.id_medida,
          m.peso_neto,
          a.calorias_kcal * m.peso_neto / a.cantidad_referencia AS calorias_kcal,
          a.proteinas_g * m.peso_neto / a.cantidad_referencia AS proteinas_g,
          a.grasas_g * m.peso_neto / a.cantidad_referencia AS grasas_g,
          a.carbohidratos_disponibles_g * m.peso_neto / a.cantidad_referencia AS carbohidratos_disponibles_g,
          a.azucares_g * m.peso_neto / a.cantidad_referencia AS azucares_g,
          a.fibra_g * m.peso_neto / a.cantidad_referencia AS fibra_g
        FROM medida_neta m
        JOIN alimento a USING (id_alimento)
    """,
)
data class MedidaNutricion(
    @ColumnInfo(name = "id_medida") val idMedida: Int,
    // En la unidad del alimento: g o ml.
    @ColumnInfo(name = "peso_neto") val pesoNeto: Double,
    // Embedded: las columnas de Nutrientes van en la misma fila, sin otra tabla.
    @Embedded val nutrientes: Nutrientes,
)
