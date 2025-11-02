package com.ballabotond.wearosfinances.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ballabotond.wearosfinances.data.dao.AccountDao
import com.ballabotond.wearosfinances.data.dao.TransactionDao
import com.ballabotond.wearosfinances.data.model.Account
import com.ballabotond.wearosfinances.data.model.Transaction

@Database(
    entities = [Account::class, Transaction::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance_database"
                )
                    .fallbackToDestructiveMigration() // For development, recreate DB on schema changes
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
