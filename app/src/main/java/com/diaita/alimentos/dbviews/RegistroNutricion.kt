package com.diaita.alimentos.dbviews

import androidx.room.ColumnInfo
import androidx.room.DatabaseView
import androidx.room.Embedded
import com.diaita.alimentos.model.Nutrientes

/** La suma de lo que se comió en un registro, no de su plato. Sin medidas, no aparece. */
@DatabaseView(
    viewName = "v_registro_nutricion",
    value = """
        SELECT
          rm.id_registro,
          SUM(rm.cantidad * v.calorias_kcal) AS calorias_kcal,
          SUM(rm.cantidad * v.proteinas_g) AS proteinas_g,
          SUM(rm.cantidad * v.grasas_g) AS grasas_g,
          SUM(rm.cantidad * v.carbohidratos_disponibles_g) AS carbohidratos_disponibles_g,
          SUM(rm.cantidad * v.azucares_g) AS azucares_g,
          SUM(rm.cantidad * v.fibra_g) AS fibra_g
        FROM registro_medida rm
        JOIN v_medida_nutricion v USING (id_medida)
        GROUP BY rm.id_registro
    """,
)
data class RegistroNutricion(
    @ColumnInfo(name = "id_registro") val idRegistro: Int,
    @Embedded val nutrientes: Nutrientes,
)
