package com.aikido.bokken.`data`.database

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class TechniqueStatsDao_Impl(
  __db: RoomDatabase,
) : TechniqueStatsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTechniqueStats: EntityInsertAdapter<TechniqueStats>
  init {
    this.__db = __db
    this.__insertAdapterOfTechniqueStats = object : EntityInsertAdapter<TechniqueStats>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `technique_stats` (`techniqueName`,`totalAttempts`,`correctAttempts`,`lastPracticed`,`bestStreak`,`currentStreak`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TechniqueStats) {
        statement.bindText(1, entity.techniqueName)
        statement.bindLong(2, entity.totalAttempts.toLong())
        statement.bindLong(3, entity.correctAttempts.toLong())
        statement.bindLong(4, entity.lastPracticed)
        statement.bindLong(5, entity.bestStreak.toLong())
        statement.bindLong(6, entity.currentStreak.toLong())
      }
    }
  }

  public override suspend fun upsertStats(stats: TechniqueStats): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfTechniqueStats.insert(_connection, stats)
  }

  public override suspend fun getStatsForTechnique(name: String): TechniqueStats? {
    val _sql: String = "SELECT * FROM technique_stats WHERE techniqueName = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _columnIndexOfTechniqueName: Int = getColumnIndexOrThrow(_stmt, "techniqueName")
        val _columnIndexOfTotalAttempts: Int = getColumnIndexOrThrow(_stmt, "totalAttempts")
        val _columnIndexOfCorrectAttempts: Int = getColumnIndexOrThrow(_stmt, "correctAttempts")
        val _columnIndexOfLastPracticed: Int = getColumnIndexOrThrow(_stmt, "lastPracticed")
        val _columnIndexOfBestStreak: Int = getColumnIndexOrThrow(_stmt, "bestStreak")
        val _columnIndexOfCurrentStreak: Int = getColumnIndexOrThrow(_stmt, "currentStreak")
        val _result: TechniqueStats?
        if (_stmt.step()) {
          val _tmpTechniqueName: String
          _tmpTechniqueName = _stmt.getText(_columnIndexOfTechniqueName)
          val _tmpTotalAttempts: Int
          _tmpTotalAttempts = _stmt.getLong(_columnIndexOfTotalAttempts).toInt()
          val _tmpCorrectAttempts: Int
          _tmpCorrectAttempts = _stmt.getLong(_columnIndexOfCorrectAttempts).toInt()
          val _tmpLastPracticed: Long
          _tmpLastPracticed = _stmt.getLong(_columnIndexOfLastPracticed)
          val _tmpBestStreak: Int
          _tmpBestStreak = _stmt.getLong(_columnIndexOfBestStreak).toInt()
          val _tmpCurrentStreak: Int
          _tmpCurrentStreak = _stmt.getLong(_columnIndexOfCurrentStreak).toInt()
          _result =
              TechniqueStats(_tmpTechniqueName,_tmpTotalAttempts,_tmpCorrectAttempts,_tmpLastPracticed,_tmpBestStreak,_tmpCurrentStreak)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
