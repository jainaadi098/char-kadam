package com.charkadam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charkadam.data.local.CharKadamDatabase
import com.charkadam.data.repository.StudyRepository
import com.charkadam.ui.navigation.CharKadamApp
import com.charkadam.ui.theme.CharKadamTheme
import com.charkadam.viewmodel.StudyViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = CharKadamDatabase.getInstance(applicationContext)
        val repository = StudyRepository(database.studyDao())

        setContent {
            CharKadamTheme {
                val studyViewModel: StudyViewModel = viewModel(
                    factory = StudyViewModel.factory(repository)
                )
                CharKadamApp(viewModel = studyViewModel)
            }
        }
    }
}
