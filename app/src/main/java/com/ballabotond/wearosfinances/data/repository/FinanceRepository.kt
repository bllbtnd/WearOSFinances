package com.ballabotond.wearosfinances.data.repository

import com.ballabotond.wearosfinances.data.dao.AccountDao
import com.ballabotond.wearosfinances.data.dao.TransactionDao
import com.ballabotond.wearosfinances.data.model.Account
import com.ballabotond.wearosfinances.data.model.Transaction
import com.ballabotond.wearosfinances.data.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FinanceRepository(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao
) {
    // Account operations
    fun getAllAccounts(): Flow<List<Account>> = accountDao.getAllAccounts()
    
    suspend fun getAccountById(accountId: Long): Account? = accountDao.getAccountById(accountId)
    
    fun getAccountByIdFlow(accountId: Long): Flow<Account?> = accountDao.getAccountByIdFlow(accountId)
    
    fun getMainAccount(): Flow<Account?> = accountDao.getMainAccount()
    
    suspend fun getMainAccountSync(): Account? = accountDao.getMainAccountSync()
    
    suspend fun insertAccount(account: Account): Long = accountDao.insertAccount(account)
    
    suspend fun updateAccount(account: Account) = accountDao.updateAccount(account)
    
    suspend fun setMainAccount(accountId: Long) {
        accountDao.clearMainAccount()
        val account = accountDao.getAccountById(accountId)
        account?.let {
            accountDao.updateAccount(it.copy(isMainAccount = true))
        }
    }
    
    suspend fun deleteAccount(account: Account) = accountDao.deleteAccount(account)
    
    suspend fun deleteAccountById(accountId: Long) = accountDao.deleteAccountById(accountId)
    
    // Transaction operations
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()
    
    fun getTransactionsByAccount(accountId: Long): Flow<List<Transaction>> = 
        transactionDao.getTransactionsByAccount(accountId)
    
    fun getTransactionsSince(startTime: Long): Flow<List<Transaction>> = 
        transactionDao.getTransactionsSince(startTime)
    
    suspend fun insertTransaction(transaction: Transaction): Long = 
        transactionDao.insertTransaction(transaction)
    
    suspend fun deleteTransaction(transaction: Transaction) = 
        transactionDao.deleteTransaction(transaction)
    
    // Calculate current balance for an account
    suspend fun getAccountBalance(accountId: Long): Double {
        val account = accountDao.getAccountById(accountId) ?: return 0.0
        val transactions = transactionDao.getTransactionsByAccount(accountId).first()
        
        var balance = account.initialBalance
        
        transactions.forEach { transaction ->
            when (transaction.type) {
                TransactionType.INCOME -> {
                    if (transaction.accountId == accountId) {
                        balance += transaction.amount
                    }
                }
                TransactionType.EXPENSE -> {
                    if (transaction.accountId == accountId) {
                        balance -= transaction.amount
                    }
                }
                TransactionType.TRANSFER -> {
                    if (transaction.accountId == accountId) {
                        balance -= transaction.amount
                    } else if (transaction.toAccountId == accountId) {
                        balance += transaction.amount
                    }
                }
            }
        }
        
        return balance
    }
    
    // Calculate total net worth
    suspend fun getTotalNetWorth(): Double {
        val accounts = accountDao.getAllAccounts().first()
        var total = 0.0
        
        accounts.forEach { account ->
            total += getAccountBalance(account.id)
        }
        
        return total
    }
    
    // Get income for a time period
    suspend fun getIncomeSince(startTime: Long): Double {
        val transactions = transactionDao.getTransactionsSince(startTime).first()
        return transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
    }
    
    // Get expenses for a time period
    suspend fun getExpensesSince(startTime: Long): Double {
        val transactions = transactionDao.getTransactionsSince(startTime).first()
        return transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
    }
    
    // Transfer money between accounts
    suspend fun transferMoney(fromAccountId: Long, toAccountId: Long, amount: Double, description: String = "") {
        val transaction = Transaction(
            accountId = fromAccountId,
            type = TransactionType.TRANSFER,
            amount = amount,
            description = description,
            toAccountId = toAccountId
        )
        transactionDao.insertTransaction(transaction)
    }
}
