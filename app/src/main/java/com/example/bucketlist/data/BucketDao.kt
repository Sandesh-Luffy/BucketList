package com.example.bucketlist.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BucketDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query(
        """
        SELECT * FROM bucket_items
        WHERE (:categoryId IS NULL OR categoryId = :categoryId)
          AND (:showCompleted = 1 OR completed = 0)
          AND (:query = '' OR title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' OR hashtags LIKE '%' || :query || '%')
        ORDER BY completed ASC, priority DESC, id DESC
        """
    )
    fun observeItems(categoryId: Long?, showCompleted: Boolean, query: String): Flow<List<BucketItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: BucketItemEntity): Long

    @Update
    suspend fun updateItem(item: BucketItemEntity)

    @Delete
    suspend fun deleteItem(item: BucketItemEntity)
}
