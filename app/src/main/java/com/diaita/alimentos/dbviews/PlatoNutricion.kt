package com.diaita.alimentos.dbviews

import androidx.room.ColumnInfo
import androidx.room.DatabaseView
import androidx.room.Embedded
import com.diaita.alimentos.model.Nutrientes

/** La suma de las medidas de un plato, sin redondear. Un plato sin medidas no aparece. */
// SUM ignora los NULL: si un alimento tiene un nutriente pendiente, el total es un mínimo.
@DatabaseView(
    viewName = "v_plato_nutricion",
    value = """
        SELECT
          pm.id_plato,
          SUM(pm.cantidad * v.peso_neto) AS peso_neto,
          SUM(pm.cantidad * v.calorias_kcal) AS calorias_kcal,
          SUM(pm.cantidad * v.proteinas_g) AS proteinas_g,
          SUM(pm.cantidad * v.grasas_g) AS grasas_g,
          SUM(pm.cantidad * v.carbohidratos_disponibles_g) AS carbohidratos_disponibles_g,
          SUM(pm.cantidad * v.azucares_g) AS azucares_g,
          SUM(pm.cantidad * v.fibra_g) AS fibra_g
        FROM plato_medida pm
        JOIN v_medida_nutricion v USING (id_medida)
        GROUP BY pm.id_plato
    """,
)
data class PlatoNutricion(
    @ColumnInfo(name = "id_plato") val idPlato: Int,
    @ColumnInfo(name = "peso_neto") val pesoNeto: Double,
    @Embedded val nutrientes: Nutrientes,
)
