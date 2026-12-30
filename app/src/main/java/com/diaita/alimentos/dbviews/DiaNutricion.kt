package com.diaita.alimentos.dbviews

import androidx.room.DatabaseView
import androidx.room.Embedded
import com.diaita.alimentos.model.Nutrientes
import java.time.LocalDate

/** La suma de los registros de una fecha. Un día sin registros no aparece: no es un día de 0 kcal. */
@DatabaseView(
    viewName = "v_dia_nutricion",
    value = """
        SELECT
          r.fecha,
          SUM(v.calorias_kcal) AS calorias_kcal,
          SUM(v.proteinas_g) AS proteinas_g,
          SUM(v.grasas_g) AS grasas_g,
          SUM(v.carbohidratos_disponibles_g) AS carbohidratos_disponibles_g,
          SUM(v.azucares_g) AS azucares_g,
          SUM(v.fibra_g) AS fibra_g
        FROM registro r
        JOIN v_registro_nutricion v USING (id_registro)
        GROUP BY r.fecha
    """,
)
data class DiaNutricion(
    val fecha: LocalDate,
    @Embedded val nutrientes: Nutrientes,
)
