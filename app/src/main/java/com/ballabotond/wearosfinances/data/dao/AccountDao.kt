package com.ballabotond.wearosfinances.data.dao

import androidx.room.*
import com.ballabotond.wearosfinances.data.model.Account
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY name ASC")
    fun getAllAccounts(): Flow<List<Account>>
    
    @Query("SELECT * FROM accounts WHERE id = :accountId")
    suspend fun getAccountById(accountId: Long): Account?
    
    @Query("SELECT * FROM accounts WHERE id = :accountId")
    fun getAccountByIdFlow(accountId: Long): Flow<Account?>
    
    @Query("SELECT * FROM accounts WHERE isMainAccount = 1 LIMIT 1")
    fun getMainAccount(): Flow<Account?>
    
    @Query("SELECT * FROM accounts WHERE isMainAccount = 1 LIMIT 1")
    suspend fun getMainAccountSync(): Account?
    
    @Insert
    suspend fun insertAccount(account: Account): Long
    
    @Update
    suspend fun updateAccount(account: Account)
    
    @Delete
    suspend fun deleteAccount(account: Account)
    
    @Query("DELETE FROM accounts WHERE id = :accountId")
    suspend fun deleteAccountById(accountId: Long)
    
    @Query("UPDATE accounts SET isMainAccount = 0")
    suspend fun clearMainAccount()
}
