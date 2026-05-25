package com.AkiQwer.postgetmen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.AkiQwer.postgetmen.databinding.ActivityMainBinding
import com.AkiQwer.postgetmen.ui.history.HistoryFragment
import com.AkiQwer.postgetmen.ui.ping.PingFragment
import com.AkiQwer.postgetmen.ui.request.RequestFragment
import com.AkiQwer.postgetmen.ui.ssh.SshFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* ignore result */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            switchTo(RequestFragment())
            binding.bottomNav.selectedItemId = R.id.nav_request
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_request -> RequestFragment()
                R.id.nav_history -> HistoryFragment()
                R.id.nav_ping    -> PingFragment()
                R.id.nav_ssh     -> SshFragment()   // SSH tab
                else -> return@setOnItemSelectedListener false
            }
            switchTo(fragment)
            true
        }

        requestNotificationPermissionIfNeeded()
    }

    private fun switchTo(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
