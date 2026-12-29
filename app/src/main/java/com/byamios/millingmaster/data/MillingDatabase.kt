package com.byamios.millingmaster.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "machines")
data class MachineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val model: String = "",
    val notes: String = ""
)

@Entity(tableName = "tools")
data class ToolEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val toolType: String,
    val toolMaterial: String = "",
    val diameterMm: Double? = null,
    val cuttingEdges: Int? = null,
    val insertCount: Int? = null,
    val insertGrade: String = "",
    val holderOrShank: String = "",
    val notes: String = ""
)

@Entity(tableName = "work_materials")
data class WorkMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val grade: String = "",
    val groupName: String = "",
    val notes: String = "",
    val hardnessHB: Int? = null
)

@Dao
interface MachineDao {
    @Query("SELECT * FROM machines ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<MachineEntity>>

    @Query("SELECT * FROM machines")
    suspend fun getAllForBackup(): List<MachineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(machine: MachineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MachineEntity>)

    @Update
    suspend fun update(machine: MachineEntity)

    @Query("DELETE FROM machines")
    suspend fun deleteAll()

    @Query("DELETE FROM machines WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ToolDao {
    @Query("SELECT * FROM tools ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<ToolEntity>>

    @Query("SELECT * FROM tools")
    suspend fun getAllForBackup(): List<ToolEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tool: ToolEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ToolEntity>)

    @Update
    suspend fun update(tool: ToolEntity)

    @Query("DELETE FROM tools")
    suspend fun deleteAll()

    @Query("DELETE FROM tools WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WorkMaterialDao {
    @Query("SELECT * FROM work_materials ORDER BY groupName COLLATE NOCASE, name COLLATE NOCASE")
    fun observeAll(): Flow<List<WorkMaterialEntity>>

    @Query("SELECT * FROM work_materials")
    suspend fun getAllForBackup(): List<WorkMaterialEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(material: WorkMaterialEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WorkMaterialEntity>)

    @Update
    suspend fun update(material: WorkMaterialEntity)

    @Query("DELETE FROM work_materials")
    suspend fun deleteAll()

    @Query("DELETE FROM work_materials WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [
        MachineEntity::class,
        ToolEntity::class,
        WorkMaterialEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MillingDatabase : RoomDatabase() {
    abstract fun machineDao(): MachineDao
    abstract fun toolDao(): ToolDao
    abstract fun workMaterialDao(): WorkMaterialDao
}
