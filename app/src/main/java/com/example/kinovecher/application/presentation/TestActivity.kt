package com.example.kinovecher.application.presentation


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kinovecher.R
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class TestActivity: AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test)

    }
}