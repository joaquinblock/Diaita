package com.diaita.alimentos

import androidx.room.ColumnInfo
import androidx.room.DatabaseView
import androidx.room.Embedded
import java.time.LocalDate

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
