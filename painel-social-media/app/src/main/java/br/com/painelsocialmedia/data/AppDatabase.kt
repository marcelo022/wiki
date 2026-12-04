package br.com.painelsocialmedia.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Cliente::class, Ferramenta::class, TarefaFeita::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clienteDao(): ClienteDao
    abstract fun ferramentaDao(): FerramentaDao
    abstract fun tarefaDao(): TarefaDao

    companion object {
        /** Ferramentas cadastradas na primeira vez que o app abre. */
        val FERRAMENTAS_PADRAO = listOf(
            "ChatGPT Plus" to 99.99,
            "Canva Pro" to 34.90,
            "CapCut" to 0.0,
            "Meta Business Suite" to 0.0
        )

        fun criar(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "painel_social_media.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        FERRAMENTAS_PADRAO.forEach { (nome, custo) ->
                            db.execSQL(
                                "INSERT INTO ferramentas (nome, custo) VALUES (?, ?)",
                                arrayOf<Any>(nome, custo)
                            )
                        }
                    }
                })
                .build()
    }
}
