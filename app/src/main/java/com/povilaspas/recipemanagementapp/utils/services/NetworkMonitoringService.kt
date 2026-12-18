package com.povilaspas.recipemanagementapp.utils.services

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.datastore.core.Closeable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean

class NetworkMonitoringService(
    private val manager: ConnectivityManager
) : Closeable {
    private val _isConnected = MutableStateFlow(checkConnectivity())
    val isConnected = _isConnected.asStateFlow()

    private val closed = AtomicBoolean(false)

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            _isConnected.update {
                networkCapabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                )
            }
        }

        override fun onLost(network: Network) {
            _isConnected.update { false }
        }
    }

    init {
        manager.registerDefaultNetworkCallback(callback)
    }

    private fun checkConnectivity(): Boolean {
        return manager
            .getNetworkCapabilities(manager.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            manager.unregisterNetworkCallback(callback)
        }
    }

}