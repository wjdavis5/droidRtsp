package com.wjdavis5.droidrtsp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.wjdavis5.droidrtsp.databinding.ActivityMainBinding
import java.net.NetworkInterface
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var cameraExecutor: ExecutorService
    private var isServerRunning = false
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            startCamera()
        } else {
            Toast.makeText(this, R.string.permission_required, Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        cameraExecutor = Executors.newSingleThreadExecutor()
        
        setupUI()
        checkPermissions()
    }
    
    private fun setupUI() {
        // Setup quality spinner
        val qualities = arrayOf(
            getString(R.string.quality_low),
            getString(R.string.quality_medium),
            getString(R.string.quality_high)
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, qualities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.qualitySpinner.adapter = adapter
        binding.qualitySpinner.setSelection(1) // Default to medium
        
        // Setup toggle button
        binding.toggleButton.setOnClickListener {
            if (isServerRunning) {
                stopServer()
            } else {
                startServer()
            }
        }
        
        // Camera selection listener
        binding.cameraRadioGroup.setOnCheckedChangeListener { _, _ ->
            if (allPermissionsGranted()) {
                startCamera()
            }
        }
        
        updateStatus()
    }
    
    private fun checkPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.CAMERA
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }
    
    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        this, Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
    
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.previewView.surfaceProvider)
                }
            
            val cameraSelector = if (binding.backCameraRadio.isChecked) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }
            
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview
                )
            } catch (exc: Exception) {
                Toast.makeText(this, "Camera binding failed: ${exc.message}", 
                    Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }
    
    private fun startServer() {
        if (!allPermissionsGranted()) {
            Toast.makeText(this, R.string.permission_required, Toast.LENGTH_SHORT).show()
            return
        }
        
        val portText = binding.portInput.text.toString()
        val port = portText.toIntOrNull() ?: 8554
        
        val cameraId = if (binding.backCameraRadio.isChecked) "0" else "1"
        val quality = when (binding.qualitySpinner.selectedItemPosition) {
            0 -> RtspService.Quality.LOW
            1 -> RtspService.Quality.MEDIUM
            2 -> RtspService.Quality.HIGH
            else -> RtspService.Quality.MEDIUM
        }
        
        val intent = Intent(this, RtspService::class.java).apply {
            action = RtspService.ACTION_START
            putExtra(RtspService.EXTRA_PORT, port)
            putExtra(RtspService.EXTRA_CAMERA_ID, cameraId)
            putExtra(RtspService.EXTRA_QUALITY, quality.ordinal)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        
        isServerRunning = true
        updateStatus()
        
        // Disable configuration while running
        binding.portInput.isEnabled = false
        binding.cameraRadioGroup.isEnabled = false
        binding.backCameraRadio.isEnabled = false
        binding.frontCameraRadio.isEnabled = false
        binding.qualitySpinner.isEnabled = false
    }
    
    private fun stopServer() {
        val intent = Intent(this, RtspService::class.java).apply {
            action = RtspService.ACTION_STOP
        }
        startService(intent)
        
        isServerRunning = false
        updateStatus()
        
        // Re-enable configuration
        binding.portInput.isEnabled = true
        binding.cameraRadioGroup.isEnabled = true
        binding.backCameraRadio.isEnabled = true
        binding.frontCameraRadio.isEnabled = true
        binding.qualitySpinner.isEnabled = true
    }
    
    private fun updateStatus() {
        if (isServerRunning) {
            binding.statusText.text = getString(R.string.status_running)
            binding.toggleButton.text = getString(R.string.stop_server)
            
            val ipAddress = getIPAddress()
            binding.ipAddressText.text = getString(R.string.ip_address, ipAddress)
            
            val port = binding.portInput.text.toString().toIntOrNull() ?: 8554
            val url = "rtsp://$ipAddress:$port/live"
            binding.urlText.text = getString(R.string.server_url, url)
        } else {
            binding.statusText.text = getString(R.string.status_stopped)
            binding.toggleButton.text = getString(R.string.start_server)
            binding.ipAddressText.text = getString(R.string.not_available)
            binding.urlText.text = getString(R.string.not_available)
        }
    }
    
    private fun getIPAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (!addr.isLoopbackAddress && addr.address.size == 4) {
                        return addr.hostAddress ?: "N/A"
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return "N/A"
    }
    
    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
