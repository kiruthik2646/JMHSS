package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log

/**
 * Utility to check and observe network connectivity for offline/online sync.
 */
object NetworkConnectivityHelper {

  fun isOnline(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      ?: return false
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
  }

  fun registerNetworkCallback(context: Context, onNetworkAvailable: () -> Unit, onNetworkLost: () -> Unit) {
    try {
      val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return
      val request = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .build()

      connectivityManager.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
          Log.d("NetworkHelper", "Network available - triggering online sync")
          onNetworkAvailable()
        }

        override fun onLost(network: Network) {
          Log.d("NetworkHelper", "Network lost - switching to local Room caching")
          onNetworkLost()
        }
      })
    } catch (e: Exception) {
      Log.w("NetworkHelper", "Could not register network callback: ${e.message}")
    }
  }
}
