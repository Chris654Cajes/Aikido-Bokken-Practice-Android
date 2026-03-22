package com.aikido.bokken.`data`.database

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class PracticeSessionDao_Impl(
  __db: RoomDatabase,
) : PracticeSessionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPracticeSession: EntityInsertAdapter<PracticeSession>
  init {
    this.__db = __db
    this.__insertAdapterOfPracticeSession = object : EntityInsertAdapter<PracticeSession>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `practice_sessions` (`id`,`techniqueName`,`techniqueCategory`,`isCorrect`,`confidenceScore`,`timestamp`,`durationMillis`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PracticeSession) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.techniqueName)
        statement.bindText(3, entity.techniqueCategory)
        val _tmp: Int = if (entity.isCorrect) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindDouble(5, entity.confidenceScore.toDouble())
        statement.bindLong(6, entity.timestamp)
        statement.bindLong(7, entity.durationMillis)
      }
    }
  }

  public override suspend fun insertSession(session: PracticeSession): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfPracticeSession.insertAndReturnId(_connection, session)
    _result
  }

  public override fun getAllSessions(): Flow<List<PracticeSession>> {
    val _sql: String = "SELECT * FROM practice_sessions ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("practice_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTechniqueName: Int = getColumnIndexOrThrow(_stmt, "techniqueName")
        val _columnIndexOfTechniqueCategory: Int = getColumnIndexOrThrow(_stmt, "techniqueCategory")
        val _columnIndexOfIsCorrect: Int = getColumnIndexOrThrow(_stmt, "isCorrect")
        val _columnIndexOfConfidenceScore: Int = getColumnIndexOrThrow(_stmt, "confidenceScore")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfDurationMillis: Int = getColumnIndexOrThrow(_stmt, "durationMillis")
        val _result: MutableList<PracticeSession> = mutableListOf()
        while (_stmt.step()) {
          val _item: PracticeSession
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTechniqueName: String
          _tmpTechniqueName = _stmt.getText(_columnIndexOfTechniqueName)
          val _tmpTechniqueCategory: String
          _tmpTechniqueCategory = _stmt.getText(_columnIndexOfTechniqueCategory)
          val _tmpIsCorrect: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCorrect).toInt()
          _tmpIsCorrect = _tmp != 0
          val _tmpConfidenceScore: Float
          _tmpConfidenceScore = _stmt.getDouble(_columnIndexOfConfidenceScore).toFloat()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpDurationMillis: Long
          _tmpDurationMillis = _stmt.getLong(_columnIndexOfDurationMillis)
          _item =
              PracticeSession(_tmpId,_tmpTechniqueName,_tmpTechniqueCategory,_tmpIsCorrect,_tmpConfidenceScore,_tmpTimestamp,_tmpDurationMillis)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getRecentSessions(limit: Int): Flow<List<PracticeSession>> {
    val _sql: String = "SELECT * FROM practice_sessions ORDER BY timestamp DESC LIMIT ?"
    return createFlow(__db, false, arrayOf("practice_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTechniqueName: Int = getColumnIndexOrThrow(_stmt, "techniqueName")
        val _columnIndexOfTechniqueCategory: Int = getColumnIndexOrThrow(_stmt, "techniqueCategory")
        val _columnIndexOfIsCorrect: Int = getColumnIndexOrThrow(_stmt, "isCorrect")
        val _columnIndexOfConfidenceScore: Int = getColumnIndexOrThrow(_stmt, "confidenceScore")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfDurationMillis: Int = getColumnIndexOrThrow(_stmt, "durationMillis")
        val _result: MutableList<PracticeSession> = mutableListOf()
        while (_stmt.step()) {
          val _item: PracticeSession
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTechniqueName: String
          _tmpTechniqueName = _stmt.getText(_columnIndexOfTechniqueName)
          val _tmpTechniqueCategory: String
          _tmpTechniqueCategory = _stmt.getText(_columnIndexOfTechniqueCategory)
          val _tmpIsCorrect: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCorrect).toInt()
          _tmpIsCorrect = _tmp != 0
          val _tmpConfidenceScore: Float
          _tmpConfidenceScore = _stmt.getDouble(_columnIndexOfConfidenceScore).toFloat()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpDurationMillis: Long
          _tmpDurationMillis = _stmt.getLong(_columnIndexOfDurationMillis)
          _item =
              PracticeSession(_tmpId,_tmpTechniqueName,_tmpTechniqueCategory,_tmpIsCorrect,_tmpConfidenceScore,_tmpTimestamp,_tmpDurationMillis)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTotalCorrectCount(): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM practice_sessions WHERE isCorrect = 1"
    return createFlow(__db, false, arrayOf("practice_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTotalSessionCount(): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM practice_sessions"
    return createFlow(__db, false, arrayOf("practice_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTechniqueBreakdown(): Flow<List<TechniqueBreakdown>> {
    val _sql: String =
        "SELECT techniqueName, COUNT(*) as totalAttempts, SUM(CASE WHEN isCorrect = 1 THEN 1 ELSE 0 END) as correctCount FROM practice_sessions GROUP BY techniqueName"
    return createFlow(__db, false, arrayOf("practice_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfTechniqueName: Int = 0
        val _columnIndexOfTotalAttempts: Int = 1
        val _columnIndexOfCorrectCount: Int = 2
        val _result: MutableList<TechniqueBreakdown> = mutableListOf()
        while (_stmt.step()) {
          val _item: TechniqueBreakdown
          val _tmpTechniqueName: String
          _tmpTechniqueName = _stmt.getText(_columnIndexOfTechniqueName)
          val _tmpTotalAttempts: Int
          _tmpTotalAttempts = _stmt.getLong(_columnIndexOfTotalAttempts).toInt()
          val _tmpCorrectCount: Int
          _tmpCorrectCount = _stmt.getLong(_columnIndexOfCorrectCount).toInt()
          _item = TechniqueBreakdown(_tmpTechniqueName,_tmpTotalAttempts,_tmpCorrectCount)
          _result.add(_item)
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
