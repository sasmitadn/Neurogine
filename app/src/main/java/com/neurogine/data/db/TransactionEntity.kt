package com.neurogine.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaction_table",
    indices = [Index(value = ["id"], unique = true)]
)
data class TransactionEntity (
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id") val id: Int = 0,
    @ColumnInfo(name = "name") val name: String? = "",
    @ColumnInfo(name = "notes") val notes: String? = "",
    @ColumnInfo(name = "type") val type: String? = "", // INCOME | EXPENSE
    @ColumnInfo(name = "amount") val amount: String? = "",
    @ColumnInfo(name = "datetime") val datetime: String? = "",
)