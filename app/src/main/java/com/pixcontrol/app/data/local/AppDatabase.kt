package com.pixcontrol.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pixcontrol.app.data.local.dao.DebtDao
import com.pixcontrol.app.data.local.dao.MonitoredBankDao
import com.pixcontrol.app.data.local.dao.PixTransactionDao
import com.pixcontrol.app.data.local.entity.DebtEntity
import com.pixcontrol.app.data.local.entity.DefaultBanks
import com.pixcontrol.app.data.local.entity.MonitoredBankEntity
import com.pixcontrol.app.data.local.entity.PixTransactionEntity
import com.pixcontrol.app.data.local.entity.PixType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter
    fun fromPixType(value: PixType): String = value.name

    @TypeConverter
    fun toPixType(value: String): PixType = PixType.valueOf(value)
}

@Database(
    entities = [
        PixTransactionEntity::class,
        DebtEntity::class,
        MonitoredBankEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pixTransactionDao(): PixTransactionDao
    abstract fun debtDao(): DebtDao
    abstract fun monitoredBankDao(): MonitoredBankDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "pix_control.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).monitoredBankDao().insertAll(DefaultBanks.list)
                        }
                    }
                })
                .build()
        }
    }
}
