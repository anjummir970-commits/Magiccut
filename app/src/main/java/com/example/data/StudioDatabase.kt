package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.StudioProject
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "studio_projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val jsonPayload: String,
    val isAutosaveDraft: Boolean,
    val updatedAtMs: Long
)

@Entity(tableName = "exported_assets")
data class ExportRecordEntity(
    @PrimaryKey val id: String,
    val fileName: String,
    val displayPath: String,
    val shareUriString: String,
    val mimeType: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val createdAtMs: Long
)

@Dao
interface StudioProjectDao {
    @Query("SELECT * FROM studio_projects ORDER BY updatedAtMs DESC")
    fun observeAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM studio_projects WHERE isAutosaveDraft = 1 ORDER BY updatedAtMs DESC LIMIT 1")
    suspend fun getLatestAutosaveDraft(): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(entity: ProjectEntity)

    @Query("DELETE FROM studio_projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)
}

@Dao
interface ExportRecordDao {
    @Query("SELECT * FROM exported_assets ORDER BY createdAtMs DESC")
    fun observeExports(): Flow<List<ExportRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExport(record: ExportRecordEntity)

    @Query("DELETE FROM exported_assets WHERE id = :id")
    suspend fun deleteExportById(id: String)
}

@Database(
    entities = [ProjectEntity::class, ExportRecordEntity::class],
    version = 2,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun studioProjectDao(): StudioProjectDao
    abstract fun exportRecordDao(): ExportRecordDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS exported_assets (
                        id TEXT NOT NULL PRIMARY KEY,
                        fileName TEXT NOT NULL,
                        displayPath TEXT NOT NULL,
                        shareUriString TEXT NOT NULL,
                        mimeType TEXT NOT NULL,
                        width INTEGER NOT NULL,
                        height INTEGER NOT NULL,
                        sizeBytes INTEGER NOT NULL,
                        createdAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): StudioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "magiccut_pro_studio.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class StudioRepository(
    private val dao: StudioProjectDao,
    private val exportDao: ExportRecordDao
) {
    val allProjects: Flow<List<ProjectEntity>> = dao.observeAllProjects()
    val allExports: Flow<List<ExportRecordEntity>> = exportDao.observeExports()

    suspend fun saveAutosaveDraft(project: StudioProject) {
        val json = ProjectJsonSerializer.toJson(project)
        dao.upsertProject(
            ProjectEntity(
                id = "autosave_${project.id}",
                name = "${project.name} (Recovery)",
                jsonPayload = json,
                isAutosaveDraft = true,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveProject(project: StudioProject) {
        val json = ProjectJsonSerializer.toJson(project)
        dao.upsertProject(
            ProjectEntity(
                id = project.id,
                name = project.name,
                jsonPayload = json,
                isAutosaveDraft = false,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun getLatestRecoveryDraft(): StudioProject? {
        val entity = dao.getLatestAutosaveDraft() ?: return null
        return runCatching { ProjectJsonSerializer.fromJson(entity.jsonPayload) }.getOrNull()
    }

    suspend fun deleteProject(id: String) {
        dao.deleteProjectById(id)
    }

    suspend fun recordExport(record: ExportRecordEntity) {
        exportDao.insertExport(record)
    }

    suspend fun deleteExport(id: String) {
        exportDao.deleteExportById(id)
    }
}
