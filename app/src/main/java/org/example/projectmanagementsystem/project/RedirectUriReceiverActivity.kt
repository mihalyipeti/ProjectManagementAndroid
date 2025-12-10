package org.example.projectmanagementsystem.project

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class RedirectUriReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val intentToMain = Intent(this, MainActivity::class.java).apply {
            data = intent.data
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NEW_TASK
        }

        startActivity(intentToMain)
        finish()
    }
}

