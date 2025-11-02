package com.ballabotond.wearosfinances.data.dao

import androidx.room.*
import com.ballabotond.wearosfinances.data.model.Transaction
import com.ballabotond.wearosfinances.data.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE accountId = :accountId OR toAccountId = :accountId ORDER BY timestamp DESC")
    fun getTransactionsByAccount(accountId: Long): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    fun getTransactionsSince(startTime: Long): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE (accountId = :accountId OR toAccountId = :accountId) AND timestamp >= :startTime ORDER BY timestamp DESC")
    fun getTransactionsByAccountSince(accountId: Long, startTime: Long): Flow<List<Transaction>>
    
    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND timestamp >= :startTime")
    suspend fun getSumByTypeSince(type: TransactionType, startTime: Long): Double?
    
    @Query("SELECT SUM(amount) FROM transactions WHERE accountId = :accountId AND type != 'TRANSFER' AND timestamp >= :startTime")
    suspend fun getAccountBalanceChangeSince(accountId: Long, startTime: Long): Double?
    
    @Insert
    suspend fun insertTransaction(transaction: Transaction): Long
    
    @Update
    suspend fun updateTransaction(transaction: Transaction)
    
    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
    
    @Query("DELETE FROM transactions WHERE id = :transactionId")
    suspend fun deleteTransactionById(transactionId: Long)
}
