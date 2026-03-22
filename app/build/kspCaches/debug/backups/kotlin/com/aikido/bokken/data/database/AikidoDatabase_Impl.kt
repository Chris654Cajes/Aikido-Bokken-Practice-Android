package com.aikido.bokken.`data`.database

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AikidoDatabase_Impl : AikidoDatabase() {
  private val _practiceSessionDao: Lazy<PracticeSessionDao> = lazy {
    PracticeSessionDao_Impl(this)
  }

  private val _techniqueStatsDao: Lazy<TechniqueStatsDao> = lazy {
    TechniqueStatsDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "2f6c844988b89f6816295f78c08826d5", "e892d50c5d803fd53994e79c280734c2") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `practice_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `techniqueName` TEXT NOT NULL, `techniqueCategory` TEXT NOT NULL, `isCorrect` INTEGER NOT NULL, `confidenceScore` REAL NOT NULL, `timestamp` INTEGER NOT NULL, `durationMillis` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `technique_stats` (`techniqueName` TEXT NOT NULL, `totalAttempts` INTEGER NOT NULL, `correctAttempts` INTEGER NOT NULL, `lastPracticed` INTEGER NOT NULL, `bestStreak` INTEGER NOT NULL, `currentStreak` INTEGER NOT NULL, PRIMARY KEY(`techniqueName`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '2f6c844988b89f6816295f78c08826d5')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `practice_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `technique_stats`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsPracticeSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPracticeSessions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeSessions.put("techniqueName", TableInfo.Column("techniqueName", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeSessions.put("techniqueCategory", TableInfo.Column("techniqueCategory",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeSessions.put("isCorrect", TableInfo.Column("isCorrect", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeSessions.put("confidenceScore", TableInfo.Column("confidenceScore", "REAL",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeSessions.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeSessions.put("durationMillis", TableInfo.Column("durationMillis", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPracticeSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPracticeSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPracticeSessions: TableInfo = TableInfo("practice_sessions",
            _columnsPracticeSessions, _foreignKeysPracticeSessions, _indicesPracticeSessions)
        val _existingPracticeSessions: TableInfo = read(connection, "practice_sessions")
        if (!_infoPracticeSessions.equals(_existingPracticeSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |practice_sessions(com.aikido.bokken.data.database.PracticeSession).
              | Expected:
              |""".trimMargin() + _infoPracticeSessions + """
              |
              | Found:
              |""".trimMargin() + _existingPracticeSessions)
        }
        val _columnsTechniqueStats: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTechniqueStats.put("techniqueName", TableInfo.Column("techniqueName", "TEXT", true,
            1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTechniqueStats.put("totalAttempts", TableInfo.Column("totalAttempts", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTechniqueStats.put("correctAttempts", TableInfo.Column("correctAttempts", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTechniqueStats.put("lastPracticed", TableInfo.Column("lastPracticed", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTechniqueStats.put("bestStreak", TableInfo.Column("bestStreak", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTechniqueStats.put("currentStreak", TableInfo.Column("currentStreak", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTechniqueStats: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTechniqueStats: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTechniqueStats: TableInfo = TableInfo("technique_stats", _columnsTechniqueStats,
            _foreignKeysTechniqueStats, _indicesTechniqueStats)
        val _existingTechniqueStats: TableInfo = read(connection, "technique_stats")
        if (!_infoTechniqueStats.equals(_existingTechniqueStats)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |technique_stats(com.aikido.bokken.data.database.TechniqueStats).
              | Expected:
              |""".trimMargin() + _infoTechniqueStats + """
              |
              | Found:
              |""".trimMargin() + _existingTechniqueStats)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "practice_sessions",
        "technique_stats")
  }

  public override fun clearAllTables() {
    super.performClear(false, "practice_sessions", "technique_stats")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(PracticeSessionDao::class,
        PracticeSessionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(TechniqueStatsDao::class, TechniqueStatsDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun practiceSessionDao(): PracticeSessionDao = _practiceSessionDao.value

  public override fun techniqueStatsDao(): TechniqueStatsDao = _techniqueStatsDao.value
}
