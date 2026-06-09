package com.neurogine.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(data: List<TransactionEntity>)

    @Transaction
    suspend fun upsertInChunks(data: List<TransactionEntity>) {
        data.chunked(1000).forEach { insertAll(it) }
    }

    @Query("SELECT * FROM transaction_table WHERE id = :id")
    suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transaction_table")
    fun getAll(): Flow<List<TransactionEntity>>

    @Delete
    suspend fun deleteItem(item: TransactionEntity)

    @Query("DELETE FROM transaction_table")
    suspend fun clearTable()
}