package com.ballabotond.wearosfinances.data.database

import androidx.room.TypeConverter
import com.ballabotond.wearosfinances.data.model.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }
    
    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }
}
