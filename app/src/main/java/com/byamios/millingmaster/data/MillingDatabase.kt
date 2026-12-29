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
    val notes: String = ""
)

@Entity(tableName = "operation_records")
data class OperationRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAtEpochMillis: Long,
    val machineId: Long? = null,
    val toolId: Long? = null,
    val workMaterialId: Long? = null,
    val operationName: String = "",
    val notes: String = ""
)

@Dao
interface MachineDao {
    @Query("SELECT * FROM machines ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<MachineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(machine: MachineEntity): Long

    @Update
    suspend fun update(machine: MachineEntity)

    @Query("DELETE FROM machines WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ToolDao {
    @Query("SELECT * FROM tools ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<ToolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tool: ToolEntity): Long

    @Update
    suspend fun update(tool: ToolEntity)

    @Query("DELETE FROM tools WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WorkMaterialDao {
    @Query("SELECT * FROM work_materials ORDER BY groupName COLLATE NOCASE, name COLLATE NOCASE")
    fun observeAll(): Flow<List<WorkMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(material: WorkMaterialEntity): Long

    @Update
    suspend fun update(material: WorkMaterialEntity)

    @Query("DELETE FROM work_materials WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface OperationRecordDao {
    @Query("SELECT * FROM operation_records ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<OperationRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: OperationRecordEntity): Long

    @Query("DELETE FROM operation_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [
        MachineEntity::class,
        ToolEntity::class,
        WorkMaterialEntity::class,
        OperationRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MillingDatabase : RoomDatabase() {
    abstract fun machineDao(): MachineDao
    abstract fun toolDao(): ToolDao
    abstract fun workMaterialDao(): WorkMaterialDao
    abstract fun operationRecordDao(): OperationRecordDao
}
