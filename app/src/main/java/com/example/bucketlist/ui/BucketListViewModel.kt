package com.example.bucketlist.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bucketlist.data.BucketDatabase
import com.example.bucketlist.data.BucketItemEntity
import com.example.bucketlist.data.CategoryEntity
import com.example.bucketlist.data.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BucketUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val items: List<BucketItemEntity> = emptyList(),
    val selectedCategoryId: Long? = null,
    val searchQuery: String = "",
    val showCompleted: Boolean = true
)

class BucketListViewModel(private val db: BucketDatabase) : ViewModel() {
    private val selectedCategoryId = MutableStateFlow<Long?>(null)
    private val searchQuery = MutableStateFlow("")
    private val showCompleted = MutableStateFlow(true)

    private val categories = db.dao().observeCategories()
    private val itemFilters = combine(selectedCategoryId, showCompleted, searchQuery) { categoryId, completed, query ->
        Triple(categoryId, completed, query)
    }
    private val items = itemFilters.flatMapLatest { (categoryId, completed, query) ->
        db.dao().observeItems(categoryId, completed, query)
    }

    val uiState: StateFlow<BucketUiState> = combine(
        categories,
        items,
        selectedCategoryId,
        searchQuery,
        showCompleted
    ) { categoryList, itemList, selected, query, completed ->
        BucketUiState(
            categories = categoryList,
            items = itemList,
            selectedCategoryId = selected,
            searchQuery = query,
            showCompleted = completed
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BucketUiState())

    init {
        viewModelScope.launch {
            if (db.dao().observeCategories().first().isEmpty()) {
                val travel = db.dao().insertCategory(CategoryEntity(name = "Traveling"))
                db.dao().insertCategory(CategoryEntity(name = "Learning"))
                db.dao().insertItem(
                    BucketItemEntity(
                        categoryId = travel,
                        title = "Visit Kyoto in spring",
                        subcategory = "Japan",
                        notes = "See cherry blossoms and traditional districts.",
                        priority = Priority.HIGH,
                        hashtags = "#travel #dream",
                        progress = 15
                    )
                )
            }
        }
    }

    fun setCategory(categoryId: Long?) {
        selectedCategoryId.value = categoryId
    }

    fun setSearch(query: String) {
        searchQuery.value = query
    }

    fun toggleCompleted() {
        showCompleted.value = !showCompleted.value
    }

    fun addCategory(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            db.dao().insertCategory(CategoryEntity(name = name.trim()))
        }
    }

    fun addItem(
        title: String,
        categoryId: Long,
        subcategory: String,
        notes: String,
        photoUri: String?,
        priority: Priority,
        hashtags: String,
        progress: Int
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            db.dao().insertItem(
                BucketItemEntity(
                    categoryId = categoryId,
                    title = title.trim(),
                    subcategory = subcategory.trim(),
                    notes = notes.trim(),
                    photoUri = photoUri,
                    priority = priority,
                    hashtags = hashtags.trim(),
                    progress = progress.coerceIn(0, 100)
                )
            )
        }
    }

    fun toggleComplete(item: BucketItemEntity) {
        viewModelScope.launch {
            db.dao().updateItem(item.copy(completed = !item.completed))
        }
    }

    fun deleteItem(item: BucketItemEntity) {
        viewModelScope.launch {
            db.dao().deleteItem(item)
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BucketListViewModel(BucketDatabase.get(context)) as T
            }
        }
    }
}
