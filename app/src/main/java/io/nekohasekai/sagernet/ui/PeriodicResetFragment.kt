package io.nekohasekai.sagernet.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.google.android.material.snackbar.Snackbar
import io.nekohasekai.sagernet.Action
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.databinding.LayoutPeriodicResetBinding
import io.nekohasekai.sagernet.ktx.app

class PeriodicResetFragment : NamedFragment(R.layout.layout_periodic_reset) {

    override fun name0() = app.getString(R.string.tools_auto_reset)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = LayoutPeriodicResetBinding.bind(view)
        binding.autoStartReset.isChecked =
            DataStore.configurationStore.getString("periodicResetAutoStart") != "false"
        binding.autoStartReset.setOnCheckedChangeListener { _, checked ->
            val interval = binding.resetInterval.text.toString().toLongOrNull()
            val duration = binding.resetDuration.text.toString().toLongOrNull()
            if (interval != null && interval in 1L..3600L &&
                duration != null && duration in 1L..525600L
            ) {
                DataStore.configurationStore.putString("periodicResetIntervalSeconds", interval.toString())
                DataStore.configurationStore.putString("periodicResetDurationMinutes", duration.toString())
            }
            DataStore.configurationStore.putString("periodicResetAutoStart", checked.toString())
        }
        binding.resetInterval.setText(
            DataStore.configurationStore.getString("periodicResetIntervalSeconds") ?: "10"
        )
        binding.resetDuration.setText(
            DataStore.configurationStore.getString("periodicResetDurationMinutes") ?: "5"
        )

        binding.startReset.setOnClickListener {
            val interval = binding.resetInterval.text.toString().toLongOrNull()
            val duration = binding.resetDuration.text.toString().toLongOrNull()
            if (interval == null || interval !in 1L..3600L ||
                duration == null || duration !in 1L..525600L
            ) {
                Snackbar.make(binding.root, R.string.periodic_reset_invalid, Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (!DataStore.serviceState.connected) {
                Snackbar.make(binding.root, R.string.periodic_reset_connect_first, Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            DataStore.configurationStore.putString("periodicResetIntervalSeconds", interval.toString())
            DataStore.configurationStore.putString("periodicResetDurationMinutes", duration.toString())
            val intent = Intent(Action.START_PERIODIC_RESET)
                .setPackage(requireContext().packageName)
                .putExtra(Action.EXTRA_RESET_INTERVAL_SECONDS, interval)
                .putExtra(Action.EXTRA_RESET_DURATION_MINUTES, duration)
            requireContext().sendBroadcast(intent, "${requireContext().packageName}.SERVICE")
            Snackbar.make(binding.root, R.string.periodic_reset_started, Snackbar.LENGTH_SHORT).show()
        }

        binding.stopReset.setOnClickListener {
            val intent = Intent(Action.STOP_PERIODIC_RESET).setPackage(requireContext().packageName)
            requireContext().sendBroadcast(intent, "${requireContext().packageName}.SERVICE")
            Snackbar.make(binding.root, R.string.periodic_reset_stopped, Snackbar.LENGTH_SHORT).show()
        }
    }
}