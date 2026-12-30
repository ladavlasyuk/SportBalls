package com.sportballs.app.mkwsmz.entry

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sportballs.app.mkwsmz.MainActivity

class EntryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = RouteStorage(this)
        setContent {
            EntryScreen(
                settings = settings,
                showPage = ::showPage,
                enterTrail = {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            )
        }
    }
}
