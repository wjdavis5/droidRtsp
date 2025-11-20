package com.wjdavis5.droidrtsp

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.util.Size
import android.view.Surface
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

class RtspServer(
    private val context: Context,
    private val port: Int,
    private val cameraId: String,
    private val quality: RtspService.Quality
) {
    private var serverSocket: ServerSocket? = null
    private var isRunning = false
    private val clients = ConcurrentHashMap<String, RtspClient>()
    private var cameraDevice: CameraDevice? = null
    private var imageReader: ImageReader? = null
    private var captureSession: CameraCaptureSession? = null
    private var cameraThread: HandlerThread? = null
    private var cameraHandler: Handler? = null
    private var latestFrame: ByteArray? = null
    
    companion object {
        private const val TAG = "RtspServer"
    }
    
    fun start() {
        if (isRunning) return
        
        isRunning = true
        openCamera()
        
        thread {
            try {
                serverSocket = ServerSocket(port)
                Log.d(TAG, "RTSP Server started on port $port")
                
                while (isRunning) {
                    try {
                        val clientSocket = serverSocket?.accept()
                        clientSocket?.let {
                            Log.d(TAG, "Client connected: ${it.inetAddress.hostAddress}")
                            handleClient(it)
                        }
                    } catch (e: IOException) {
                        if (isRunning) {
                            Log.e(TAG, "Error accepting client", e)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error starting server", e)
            }
        }
    }
    
    fun stop() {
        isRunning = false
        
        clients.values.forEach { it.close() }
        clients.clear()
        
        try {
            serverSocket?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Error closing server socket", e)
        }
        
        closeCamera()
    }
    
    private fun openCamera() {
        cameraThread = HandlerThread("CameraThread").apply { start() }
        cameraHandler = Handler(cameraThread!!.looper)
        
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        
        try {
            val characteristics = manager.getCameraCharacteristics(cameraId)
            val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            val size = getPreferredSize(quality)
            
            imageReader = ImageReader.newInstance(size.width, size.height, ImageFormat.YUV_420_888, 2)
            imageReader?.setOnImageAvailableListener({ reader ->
                val image = reader.acquireLatestImage()
                image?.let {
                    processImage(it)
                    it.close()
                }
            }, cameraHandler)
            
            manager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    cameraDevice = camera
                    startPreview()
                }
                
                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                    cameraDevice = null
                }
                
                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                    cameraDevice = null
                    Log.e(TAG, "Camera error: $error")
                }
            }, cameraHandler)
            
        } catch (e: SecurityException) {
            Log.e(TAG, "Camera permission not granted", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error opening camera", e)
        }
    }
    
    private fun startPreview() {
        try {
            val surface = imageReader?.surface ?: return
            val captureRequestBuilder = cameraDevice?.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            captureRequestBuilder?.addTarget(surface)
            
            cameraDevice?.createCaptureSession(
                listOf(surface),
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        captureSession = session
                        captureRequestBuilder?.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO)
                        try {
                            session.setRepeatingRequest(captureRequestBuilder?.build()!!, null, cameraHandler)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error starting capture session", e)
                        }
                    }
                    
                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        Log.e(TAG, "Failed to configure camera")
                    }
                },
                cameraHandler
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error starting preview", e)
        }
    }
    
    private fun closeCamera() {
        captureSession?.close()
        captureSession = null
        
        cameraDevice?.close()
        cameraDevice = null
        
        imageReader?.close()
        imageReader = null
        
        cameraThread?.quitSafely()
        try {
            cameraThread?.join()
            cameraThread = null
            cameraHandler = null
        } catch (e: InterruptedException) {
            Log.e(TAG, "Error closing camera thread", e)
        }
    }
    
    private fun processImage(image: Image) {
        // Convert YUV to byte array (simplified - in production use proper encoding)
        try {
            val buffer = image.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)
            latestFrame = bytes
        } catch (e: Exception) {
            Log.e(TAG, "Error processing image", e)
        }
    }
    
    private fun getPreferredSize(quality: RtspService.Quality): Size {
        return when (quality) {
            RtspService.Quality.LOW -> Size(640, 480)
            RtspService.Quality.MEDIUM -> Size(1280, 720)
            RtspService.Quality.HIGH -> Size(1920, 1080)
        }
    }
    
    private fun handleClient(socket: Socket) {
        thread {
            val clientId = socket.inetAddress.hostAddress ?: "unknown"
            val client = RtspClient(socket)
            clients[clientId] = client
            
            try {
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                val writer = PrintWriter(OutputStreamWriter(socket.getOutputStream()), true)
                
                var line: String?
                while (socket.isConnected && reader.readLine().also { line = it } != null) {
                    line?.let { request ->
                        Log.d(TAG, "Received: $request")
                        
                        if (request.startsWith("OPTIONS")) {
                            handleOptions(writer, request)
                        } else if (request.startsWith("DESCRIBE")) {
                            handleDescribe(writer, request)
                        } else if (request.startsWith("SETUP")) {
                            handleSetup(writer, request)
                        } else if (request.startsWith("PLAY")) {
                            handlePlay(writer, request, client)
                        } else if (request.startsWith("TEARDOWN")) {
                            handleTeardown(writer, request)
                            break
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error handling client", e)
            } finally {
                client.close()
                clients.remove(clientId)
            }
        }
    }
    
    private fun handleOptions(writer: PrintWriter, request: String) {
        val cseq = extractCSeq(request)
        writer.println("RTSP/1.0 200 OK")
        writer.println("CSeq: $cseq")
        writer.println("Public: OPTIONS, DESCRIBE, SETUP, PLAY, TEARDOWN")
        writer.println()
        writer.flush()
    }
    
    private fun handleDescribe(writer: PrintWriter, request: String) {
        val cseq = extractCSeq(request)
        val sdp = """v=0
o=- 0 0 IN IP4 127.0.0.1
s=DroidRtsp Stream
c=IN IP4 0.0.0.0
t=0 0
m=video 0 RTP/AVP 96
a=rtpmap:96 H264/90000
a=control:track0
"""
        
        writer.println("RTSP/1.0 200 OK")
        writer.println("CSeq: $cseq")
        writer.println("Content-Type: application/sdp")
        writer.println("Content-Length: ${sdp.length}")
        writer.println()
        writer.print(sdp)
        writer.flush()
    }
    
    private fun handleSetup(writer: PrintWriter, request: String) {
        val cseq = extractCSeq(request)
        writer.println("RTSP/1.0 200 OK")
        writer.println("CSeq: $cseq")
        writer.println("Transport: RTP/AVP;unicast;client_port=0-0")
        writer.println("Session: 1234567890")
        writer.println()
        writer.flush()
    }
    
    private fun handlePlay(writer: PrintWriter, request: String, client: RtspClient) {
        val cseq = extractCSeq(request)
        writer.println("RTSP/1.0 200 OK")
        writer.println("CSeq: $cseq")
        writer.println("Session: 1234567890")
        writer.println("Range: npt=0.000-")
        writer.println()
        writer.flush()
        
        client.isPlaying = true
        startStreamingToClient(client)
    }
    
    private fun handleTeardown(writer: PrintWriter, request: String) {
        val cseq = extractCSeq(request)
        writer.println("RTSP/1.0 200 OK")
        writer.println("CSeq: $cseq")
        writer.println()
        writer.flush()
    }
    
    private fun extractCSeq(request: String): String {
        val lines = request.split("\r\n")
        for (line in lines) {
            if (line.startsWith("CSeq:", ignoreCase = true)) {
                return line.substring(5).trim()
            }
        }
        return "1"
    }
    
    private fun startStreamingToClient(client: RtspClient) {
        thread {
            while (client.isPlaying && client.socket.isConnected) {
                latestFrame?.let { frame ->
                    try {
                        // In a real implementation, encode and send RTP packets
                        // This is a simplified version
                        Thread.sleep(33) // ~30 fps
                    } catch (e: Exception) {
                        Log.e(TAG, "Error streaming to client", e)
                        client.isPlaying = false
                    }
                }
            }
        }
    }
    
    private class RtspClient(val socket: Socket) {
        var isPlaying = false
        
        fun close() {
            isPlaying = false
            try {
                socket.close()
            } catch (e: IOException) {
                Log.e(TAG, "Error closing client socket", e)
            }
        }
    }
}
