package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.data.NetworkTernakRepository
import com.example.ucp2pam.ui.LocalNetworkGate
import com.example.ucp2pam.ui.TernakApp
import com.example.ucp2pam.ui.TernakViewModel
import com.example.ucp2pam.ui.theme.Ucp2pamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(TernakViewModel::class.java))
                return TernakViewModel(
                    NetworkTernakRepository(getString(R.string.api_base_url))
                ) as T
            }
        }
        setContent {
            Ucp2pamTheme {
                LocalNetworkGate(getString(R.string.api_base_url)) {
                    TernakApp(viewModel(factory = factory))
                }
            }
        }
    }
}
