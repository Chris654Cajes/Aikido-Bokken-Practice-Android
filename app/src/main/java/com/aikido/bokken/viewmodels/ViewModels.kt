package com.aikido.bokken.viewmodels

import android.app.Application
import androidx.lifecycle.*
import com.aikido.bokken.data.database.*
import com.aikido.bokken.data.models.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AikidoDatabase.getDatabase(application)
    private val sessionDao = db.practiceSessionDao()

    val totalSessions = sessionDao.getTotalSessionCount().asLiveData()
    val totalCorrect  = sessionDao.getTotalCorrectCount().asLiveData()
    val techniqueBreakdown = sessionDao.getTechniqueBreakdown().asLiveData()

    val overallAccuracy: LiveData<Int> = MediatorLiveData<Int>().apply {
        var sessions = 0; var correct = 0
        fun update() { value = if (sessions == 0) 0 else (correct * 100 / sessions) }
        addSource(totalSessions) { sessions = it ?: 0; update() }
        addSource(totalCorrect)  { correct  = it ?: 0; update() }
    }
}

class PracticeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AikidoDatabase.getDatabase(application)
    private val sessionDao = db.practiceSessionDao()
    private val statsDao   = db.techniqueStatsDao()

    private val _poseResult = MutableLiveData<PoseResult?>()
    val poseResult: LiveData<PoseResult?> = _poseResult

    private val _correctCount  = MutableLiveData(0)
    private val _attemptCount  = MutableLiveData(0)
    val correctCount: LiveData<Int>  = _correctCount
    val attemptCount: LiveData<Int>  = _attemptCount

    private var sessionStart = 0L
    var currentTechnique: Technique? = null

    fun startSession(technique: Technique) {
        currentTechnique = technique
        sessionStart = System.currentTimeMillis()
        _correctCount.value = 0
        _attemptCount.value = 0
    }

    fun updatePose(result: PoseResult) { _poseResult.value = result }

    fun recordAttempt(isCorrect: Boolean, confidence: Float) {
        val technique = currentTechnique ?: return
        _attemptCount.value = (_attemptCount.value ?: 0) + 1
        if (isCorrect) _correctCount.value = (_correctCount.value ?: 0) + 1
        viewModelScope.launch {
            sessionDao.insertSession(PracticeSession(
                techniqueName     = technique.name,
                techniqueCategory = technique.category.name,
                isCorrect         = isCorrect,
                confidenceScore   = confidence,
                durationMillis    = System.currentTimeMillis() - sessionStart
            ))
            val existing = statsDao.getStatsForTechnique(technique.name)
            val streak   = if (isCorrect) (existing?.currentStreak ?: 0) + 1 else 0
            statsDao.upsertStats(TechniqueStats(
                techniqueName   = technique.name,
                totalAttempts   = (existing?.totalAttempts ?: 0) + 1,
                correctAttempts = (existing?.correctAttempts ?: 0) + if (isCorrect) 1 else 0,
                lastPracticed   = System.currentTimeMillis(),
                bestStreak      = maxOf(existing?.bestStreak ?: 0, streak),
                currentStreak   = streak
            ))
        }
    }

    fun getAccuracy(): Int {
        val total   = _attemptCount.value ?: 0
        val correct = _correctCount.value ?: 0
        return if (total == 0) 0 else correct * 100 / total
    }
}

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AikidoDatabase.getDatabase(application)
    private val sessionDao = db.practiceSessionDao()

    val recentSessions     = sessionDao.getRecentSessions(50).asLiveData()
    val totalSessions      = sessionDao.getTotalSessionCount().asLiveData()
    val totalCorrect       = sessionDao.getTotalCorrectCount().asLiveData()
    val techniqueBreakdown = sessionDao.getTechniqueBreakdown().asLiveData()

    val overallAccuracy: LiveData<Int> = MediatorLiveData<Int>().apply {
        var sessions = 0; var correct = 0
        fun update() { value = if (sessions == 0) 0 else (correct * 100 / sessions) }
        addSource(totalSessions) { sessions = it ?: 0; update() }
        addSource(totalCorrect)  { correct  = it ?: 0; update() }
    }
}
