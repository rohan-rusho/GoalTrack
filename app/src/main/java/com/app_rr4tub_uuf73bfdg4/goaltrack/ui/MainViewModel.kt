package com.app_rr4tub_uuf73bfdg4.goaltrack.ui

import android.app.Application
import androidx.lifecycle.*
import com.app_rr4tub_uuf73bfdg4.goaltrack.data.AppDatabase
import com.app_rr4tub_uuf73bfdg4.goaltrack.data.Goal
import com.app_rr4tub_uuf73bfdg4.goaltrack.data.GoalDao
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val goalDao: GoalDao = AppDatabase.getDatabase(application).goalDao()
    val allGoals: LiveData<List<Goal>> = goalDao.getAllGoals().asLiveData()

    fun insert(goal: Goal) = viewModelScope.launch {
        goalDao.insertGoal(goal)
    }

    fun update(goal: Goal) = viewModelScope.launch {
        goalDao.updateGoal(goal)
    }

    fun delete(goal: Goal) = viewModelScope.launch {
        goalDao.deleteGoal(goal)
    }
}
