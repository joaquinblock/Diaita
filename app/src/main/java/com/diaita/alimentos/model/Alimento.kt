package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.diaita.alimentos.enums.Categoria
import com.diaita.alimentos.enums.UnidadBase
import com.diaita.alimentos.utils.requerirNutriente

/** Los nutrientes son los de `cantidadReferencia`, por ejemplo 100 g. En `null` están pendientes, no en 0. */
@Entity(tableName = "alimento", indices = [Index("slug", unique = true)])
data class Alimento(
    @PrimaryKey @ColumnInfo(name = "id_alimento") val idAlimento: Int,
    val slug: String,
    val nombre: String,
    val categoria: Categoria,
    val descripcion: String?,
    @ColumnInfo(name = "cantidad_referencia") val cantidadReferencia: Double,
    @ColumnInfo(name = "unidad_base") val unidadBase: UnidadBase,
    @ColumnInfo(name = "base_referencia") val baseReferencia: String?,
    @ColumnInfo(name = "calorias_kcal") val caloriasKcal: Double?,
    @ColumnInfo(name = "proteinas_g") val proteinasG: Double?,
    @ColumnInfo(name = "grasas_g") val grasasG: Double?,
    @ColumnInfo(name = "carbohidratos_disponibles_g") val carbohidratosDisponiblesG: Double?,
    @ColumnInfo(name = "azucares_g") val azucaresG: Double?,
    @ColumnInfo(name = "fibra_g") val fibraG: Double?,
    val fuente: String?,
    @ColumnInfo(name = "fuente_ref") val fuenteRef: String?,
) {
    // Room no tiene CHECK: los rangos se revisan al crear el objeto.
    init {
        require(cantidadReferencia > 0) { "cantidad_referencia tiene que ser mayor que 0: $cantidadReferencia" }
        requerirNutriente("calorias_kcal", caloriasKcal)
        requerirNutriente("proteinas_g", proteinasG)
        requerirNutriente("grasas_g", grasasG)
        requerirNutriente("carbohidratos_disponibles_g", carbohidratosDisponiblesG)
        requerirNutriente("azucares_g", azucaresG)
        requerirNutriente("fibra_g", fibraG)
    }
}
