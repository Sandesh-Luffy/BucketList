package com.example.bucketlist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bucketlist.ui.BucketListApp
import com.example.bucketlist.ui.BucketListViewModel
import com.example.bucketlist.ui.theme.BucketListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BucketListTheme {
                val vm: BucketListViewModel = viewModel(factory = BucketListViewModel.factory(applicationContext))
                BucketListApp(viewModel = vm)
            }
        }
    }
}
