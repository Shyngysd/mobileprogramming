package com.example.mobileprogramming

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobileprogramming.data.local.DataStorePreferencesRepository
import com.example.mobileprogramming.data.local.QueueDatabase
import com.example.mobileprogramming.data.local.dataStore
import com.example.mobileprogramming.data.remote.PlacesApi
import com.example.mobileprogramming.data.repository.NetworkServiceRepository
import com.example.mobileprogramming.data.repository.OfflineTicketRepository
import com.example.mobileprogramming.data.repository.ServiceRepository
import com.example.mobileprogramming.data.repository.TicketRepository
import com.example.mobileprogramming.data.repository.UserPreferencesRepository
import com.example.mobileprogramming.work.QueueWorkScheduler
object AppContainer {
    val serviceRepository: ServiceRepository = NetworkServiceRepository(PlacesApi.retrofitService)

    lateinit var ticketRepository: TicketRepository
        private set

    lateinit var userPreferencesRepository: UserPreferencesRepository
        private set

    lateinit var queueWorkScheduler: QueueWorkScheduler
        private set
    fun init(context: Context) {
        if (!::ticketRepository.isInitialized) {
            val database = QueueDatabase.getDatabase(context.applicationContext)
            ticketRepository = OfflineTicketRepository(database.ticketDao())
        }
        if (!::userPreferencesRepository.isInitialized) {
            userPreferencesRepository = DataStorePreferencesRepository(context.applicationContext.dataStore)
        }
        if (!::queueWorkScheduler.isInitialized) {
            queueWorkScheduler = QueueWorkScheduler(context.applicationContext)
        }
    }

    inline fun <reified VM : ViewModel> serviceViewModelFactory(
        crossinline create: (ServiceRepository) -> VM
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer { create(serviceRepository) }
    }

    inline fun <reified VM : ViewModel> serviceViewModelFactory(
        crossinline create: (ServiceRepository, SavedStateHandle) -> VM
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer { create(serviceRepository, createSavedStateHandle()) }
    }
}