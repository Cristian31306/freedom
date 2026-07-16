package com.sakthisaran.freedon.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.sakthisaran.freedon.ble.BleFeatures
import com.sakthisaran.freedon.ble.GlobalVar
import com.sakthisaran.freedon.databinding.FragmentConnectionBinding
import com.sakthisaran.freedon.interfaces.BleConnectionCallback
import timber.log.Timber

class ConnectionFragment : Fragment(), BleConnectionCallback {

    private var _binding: FragmentConnectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var deviceAdapter: DeviceAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentConnectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        BleFeatures.connectionCallback = this
        
        setupRecyclerView()
        
        binding.etTargetName.setText(GlobalVar.bleDeviceName)
        
        updateUi(GlobalVar.isBlueToothConnected)

        binding.btnConnect.setOnClickListener {
            val target = binding.etTargetName.text.toString()
            startScan(target)
        }

        binding.btnDisconnect.setOnClickListener {
            BleFeatures.stop(requireContext())
        }
        
        binding.btnLogs.setOnClickListener {
            startActivity(android.content.Intent(requireContext(), LogsActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        deviceAdapter = DeviceAdapter { device ->
            // When a device is clicked from the list, connect directly to it using its MAC address
            val hasConnectPermission = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                requireContext().checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else true
            
            @android.annotation.SuppressLint("MissingPermission")
            val name = if (hasConnectPermission) device.name ?: "Moto" else "Moto"
            
            GlobalVar.bleDeviceName = name
            GlobalVar.bleDeviceAddress = device.address
            binding.etTargetName.setText(name)
            
            val intent = android.content.Intent(requireContext(), com.sakthisaran.freedon.ble.BleService::class.java).apply {
                action = com.sakthisaran.freedon.ble.BleService.ACTION_CONNECT_DIRECT
                putExtra("address", device.address)
            }
            requireContext().startService(intent)
            
            Toast.makeText(context, "Conectando a $name...", Toast.LENGTH_SHORT).show()
        }
        binding.rvDevices.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            adapter = deviceAdapter
        }
    }

    private fun startScan(target: String) {
        deviceAdapter.clear()
        GlobalVar.bleDeviceName = target
        BleFeatures.init(requireContext())
        Toast.makeText(context, "Scanning for $target...", Toast.LENGTH_SHORT).show()
    }

    override fun onScanning(isScanning: Boolean) {
        activity?.runOnUiThread {
            _binding?.let {
                it.btnConnect.isEnabled = !isScanning
                it.btnConnect.text = if (isScanning) "BUSCANDO..." else "ESCANEAR VEHÍCULOS"
                it.lottieScanning.isVisible = isScanning
            }
        }
    }

    override fun onStateChange(isConnected: Boolean) {
        activity?.runOnUiThread {
            if (_binding != null) {
                updateUi(isConnected)
            }
        }
    }

    override fun onDeviceFound(device: android.bluetooth.BluetoothDevice, name: String?) {
        activity?.runOnUiThread {
            _binding?.let {
                deviceAdapter.addDevice(device, name)
            }
        }
    }

    private fun updateUi(isConnected: Boolean) {
        binding.tvDeviceName.text = if (isConnected) GlobalVar.bleDeviceName else "No Conectado"
        binding.tvStatus.text = if (isConnected) "Conectado" else "Desconectado"
        binding.tvStatus.setTextColor(if (isConnected) 0xFF00E5FF.toInt() else 0xFFFF4B4B.toInt())
        
        binding.lottieStatus.isVisible = isConnected

        binding.btnConnect.isVisible = !isConnected
        binding.btnDisconnect.isVisible = isConnected
        binding.tvNearbyTitle.isVisible = !isConnected
        binding.rvDevices.isVisible = !isConnected
        if (!isConnected) {
            binding.lottieScanning.isVisible = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        BleFeatures.connectionCallback = null
        _binding = null
    }
}
