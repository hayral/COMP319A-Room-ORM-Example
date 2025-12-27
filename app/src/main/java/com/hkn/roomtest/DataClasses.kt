package com.hkn.roomtest

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase


@Entity(tableName = "todo_items",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("categoryId"),
            onUpdate = ForeignKey.CASCADE,
            onDelete = ForeignKey.CASCADE   // <-- if category is deleted all todoitems belonging to that vategory will also be deleted
        )
    ])

data class TodoItem(
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo() val description: String?,
    @ColumnInfo() val categoryId: Int?
)


@Entity(tableName = "categories",)
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo() val name: String?,
)

@Dao
interface TodoDao {
    @Insert
    fun insertAll(vararg todoItems: TodoItem)

    @Delete
    fun delete(todoItem: TodoItem)

    @Query("SELECT * FROM todo_items")
    fun getAll(): List<TodoItem>

    @Query("SELECT * FROM todo_items WHERE id=:categoryId ")
    fun getByCategoryId(categoryId: Int): List<TodoItem>
}

@Dao
interface CategoryDao {
    @Insert
    fun insertAll(vararg categories: Category)

    @Delete
    fun delete(category: Category)

    @Query("SELECT * FROM categories")
    fun getAll(): List<Category>

    @Query("SELECT * FROM categories WHERE id=:id ")
    fun getById(id: Int): Category
}

@Database(entities = [Category::class,TodoItem::class], version = 1)
abstract class LocalDB : RoomDatabase() {
    abstract fun todoDao() : TodoDao
    abstract fun categoryDao() : CategoryDao
}