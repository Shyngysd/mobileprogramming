package com.example.mobileprogramming

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileprogramming.navigation.QueueNavigation
import com.example.mobileprogramming.ui.details.QueueTicketViewModel
import com.example.mobileprogramming.ui.explore.ExploreViewModel
import com.example.mobileprogramming.ui.home.HomeViewModel
import com.example.mobileprogramming.ui.profile.ProfileViewModel
import com.example.mobileprogramming.ui.theme.MobileprogrammingTheme
import com.example.mobileprogramming.ui.tickets.MyTicketsViewModel
import com.example.mobileprogramming.work.createQueueNotificationChannel

class MainActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by viewModels {
        AppContainer.serviceViewModelFactory(::HomeViewModel)
    }

    private val exploreViewModel: ExploreViewModel by viewModels {
        ExploreViewModel.Factory
    }

    private val ticketViewModel: QueueTicketViewModel by viewModels {
        QueueTicketViewModel.Factory
    }

    private val myTicketsViewModel: MyTicketsViewModel by viewModels {
        MyTicketsViewModel.Factory
    }

    private val profileViewModel: ProfileViewModel by viewModels {
        ProfileViewModel.Factory
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppContainer.init(applicationContext)
        AppContainer.queueWorkScheduler.start()
        createQueueNotificationChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val isDarkTheme by profileViewModel.isDarkTheme.collectAsStateWithLifecycle()
            MobileprogrammingTheme(darkTheme = isDarkTheme) {
                QueueNavigation(
                    homeViewModel = homeViewModel,
                    exploreViewModel = exploreViewModel,
                    ticketViewModel = ticketViewModel,
                    myTicketsViewModel = myTicketsViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}