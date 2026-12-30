package com.diaita.base.database

import androidx.room.Room
import androidx.room.execSQL
import androidx.room.useWriterConnection
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.robolectric.RuntimeEnvironment

const val FK_ROTA = "FOREIGN KEY constraint failed"

/** Una base real y vacía para cada test. Necesita `RobolectricTestRunner`. */
fun crearBaseEnMemoria(): DiaitaDatabase = Room
    .inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), DiaitaDatabase::class.java)
    .setDriver(BundledSQLiteDriver())
    .build()

/** Para lo que ningún DAO ofrece, por ejemplo borrar un alimento. */
fun DiaitaDatabase.ejecutar(sql: String) = runBlocking { useWriterConnection { it.execSQL(sql) } }

/** En `accion` va solo lo que se prueba: la preparación, afuera, para no confundir su error con el esperado. */
fun verificarRechazo(mensaje: String, accion: () -> Unit) {
    val error = assertThrows(SQLiteException::class.java) { accion() }

    assertTrue("el error fue: ${error.message}", error.message.orEmpty().contains(mensaje))
}
