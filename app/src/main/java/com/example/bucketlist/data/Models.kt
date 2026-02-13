package com.example.bucketlist.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(
    tableName = "bucket_items",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId")]
)
data class BucketItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val title: String,
    val subcategory: String = "",
    val notes: String = "",
    val photoUri: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val hashtags: String = "",
    val progress: Int = 0,
    val completed: Boolean = false
)

enum class Priority {
    LOW,
    MEDIUM,
    HIGH
}
