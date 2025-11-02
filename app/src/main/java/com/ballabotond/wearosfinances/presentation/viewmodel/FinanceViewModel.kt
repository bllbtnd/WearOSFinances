package com.ballabotond.wearosfinances.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ballabotond.wearosfinances.data.database.AppDatabase
import com.ballabotond.wearosfinances.data.model.Account
import com.ballabotond.wearosfinances.data.model.Currency
import com.ballabotond.wearosfinances.data.model.Transaction
import com.ballabotond.wearosfinances.data.model.TransactionType
import com.ballabotond.wearosfinances.data.preferences.PreferencesManager
import com.ballabotond.wearosfinances.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

enum class TimePeriod {
    DAY, WEEK, MONTH
}

data class FinanceStats(
    val netWorth: Double = 0.0,
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val timePeriod: TimePeriod = TimePeriod.DAY
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = FinanceRepository(
        database.accountDao(),
        database.transactionDao()
    )
    private val preferencesManager = PreferencesManager(application)
    
    // Accounts
    val accounts: Flow<List<Account>> = repository.getAllAccounts()
    
    // Main account
    val mainAccount: Flow<Account?> = repository.getMainAccount()
    
    // Currency
    val currencyCode: Flow<String> = preferencesManager.currencyCode
    val currency: StateFlow<Currency> = currencyCode.map { code ->
        Currency.findByCode(code)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Currency.findByCode("USD")
    )
    
    // Current time period selection
    private val _selectedTimePeriod = MutableStateFlow(TimePeriod.DAY)
    val selectedTimePeriod: StateFlow<TimePeriod> = _selectedTimePeriod.asStateFlow()
    
    // Finance stats
    val financeStats: StateFlow<FinanceStats> = combine(
        _selectedTimePeriod,
        accounts
    ) { period, _ ->
        calculateStats(period)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceStats()
    )
    
    // Account balances cache
    private val _accountBalances = MutableStateFlow<Map<Long, Double>>(emptyMap())
    val accountBalances: StateFlow<Map<Long, Double>> = _accountBalances.asStateFlow()
    
    init {
        // Update account balances when accounts change
        viewModelScope.launch {
            accounts.collect { accountList ->
                val balances = mutableMapOf<Long, Double>()
                accountList.forEach { account ->
                    balances[account.id] = repository.getAccountBalance(account.id)
                }
                _accountBalances.value = balances
            }
        }
    }
    
    fun setTimePeriod(period: TimePeriod) {
        _selectedTimePeriod.value = period
    }
    
    private suspend fun calculateStats(period: TimePeriod): FinanceStats {
        val startTime = getStartTimeForPeriod(period)
        val netWorth = repository.getTotalNetWorth()
        val income = repository.getIncomeSince(startTime)
        val expenses = repository.getExpensesSince(startTime)
        
        return FinanceStats(
            netWorth = netWorth,
            income = income,
            expenses = expenses,
            timePeriod = period
        )
    }
    
    private fun getStartTimeForPeriod(period: TimePeriod): Long {
        val now = System.currentTimeMillis()
        return when (period) {
            TimePeriod.DAY -> now - TimeUnit.DAYS.toMillis(1)
            TimePeriod.WEEK -> now - TimeUnit.DAYS.toMillis(7)
            TimePeriod.MONTH -> now - TimeUnit.DAYS.toMillis(30)
        }
    }
    
    // Account operations
    fun addAccount(name: String, initialBalance: Double, color: Long) {
        viewModelScope.launch {
            val account = Account(
                name = name,
                initialBalance = initialBalance,
                color = color
            )
            repository.insertAccount(account)
        }
    }
    
    fun updateAccount(account: Account) {
        viewModelScope.launch {
            repository.updateAccount(account)
        }
    }
    
    fun deleteAccount(account: Account) {
        viewModelScope.launch {
            repository.deleteAccount(account)
        }
    }
    
    fun setMainAccount(accountId: Long) {
        viewModelScope.launch {
            repository.setMainAccount(accountId)
        }
    }
    
    fun getAccountById(accountId: Long): Flow<Account?> {
        return repository.getAccountByIdFlow(accountId)
    }
    
    suspend fun getAccountBalance(accountId: Long): Double {
        return repository.getAccountBalance(accountId)
    }
    
    // Transaction operations
    fun addIncome(accountId: Long, amount: Double, description: String = "") {
        viewModelScope.launch {
            val transaction = Transaction(
                accountId = accountId,
                type = TransactionType.INCOME,
                amount = amount,
                description = description
            )
            repository.insertTransaction(transaction)
        }
    }
    
    fun addExpense(accountId: Long, amount: Double, description: String = "") {
        viewModelScope.launch {
            val transaction = Transaction(
                accountId = accountId,
                type = TransactionType.EXPENSE,
                amount = amount,
                description = description
            )
            repository.insertTransaction(transaction)
        }
    }
    
    fun transferMoney(fromAccountId: Long, toAccountId: Long, amount: Double, description: String = "") {
        viewModelScope.launch {
            repository.transferMoney(fromAccountId, toAccountId, amount, description)
        }
    }
    
    fun getTransactionsByAccount(accountId: Long): Flow<List<Transaction>> {
        return repository.getTransactionsByAccount(accountId)
    }
    
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
    
    // Settings
    fun setCurrency(currencyCode: String) {
        viewModelScope.launch {
            preferencesManager.setCurrencyCode(currencyCode)
        }
    }
}
