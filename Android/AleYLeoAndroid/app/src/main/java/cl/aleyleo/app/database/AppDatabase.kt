package cl.aleyleo.app.database

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.aleyleo.app.dao.TiendaDao
import cl.aleyleo.app.model.*

@Database(
    entities =
        [
            Usuario::class,
            Categoria::class,
            Producto::class,
            Favorito::class,
            ItemCarrito::class,
            IntentoCompra::class,
            Pedido::class,
            DetallePedido::class,
        ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tiendaDao(): TiendaDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        private val migracion1a2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS intentos_compra " +
                        "(email TEXT NOT NULL PRIMARY KEY, clave TEXT NOT NULL, solicitud TEXT NOT NULL)"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase =
            instance
                ?: synchronized(this) {
                    instance
                        ?: Room.databaseBuilder(
                                context.applicationContext,
                                AppDatabase::class.java,
                                "ale_y_leo.db",
                            )
                            .addMigrations(migracion1a2)
                            .build()
                            .also { instance = it }
                }
    }
}
