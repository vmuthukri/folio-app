package com.foliox.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.foliox.app.ui.pages.SettingsScreen
import com.foliox.app.ui.theme.FolioXTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This replaces "setContentView(R.layout.activity_main)"
        setContent {
            // You simply call your Composable function here!
            val db = Room.databaseBuilder(this, AppDatabase::class.java, "database.db").build()
            val viewModel = FamilyViewModel(db.familyDao())

            SettingsScreen(viewModel)
        }
    }
}
