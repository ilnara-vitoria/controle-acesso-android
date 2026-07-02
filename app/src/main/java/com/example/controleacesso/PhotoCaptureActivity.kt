package com.example.controleacesso

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PhotoCaptureActivity : AppCompatActivity() {
    private lateinit var previewCamera: PreviewView
    private lateinit var btnTirarFoto: Button
    private lateinit var btnCancelarFoto: Button
    private var imageCapture: ImageCapture? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_photo_capture)

        previewCamera = findViewById(R.id.previewCamera)
        btnTirarFoto = findViewById(R.id.btnTirarFoto)
        btnCancelarFoto = findViewById(R.id.btnCancelarFoto)

        btnCancelarFoto.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        btnTirarFoto.setOnClickListener {
            capturarFoto()
        }

        iniciarCamera()
    }

    private fun iniciarCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener(
            {
                val cameraProvider = cameraProviderFuture.get()
                if (!vincularCamera(cameraProvider, CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    val fallbackOk = vincularCamera(cameraProvider, CameraSelector.DEFAULT_BACK_CAMERA)
                    if (!fallbackOk) {
                        Toast.makeText(this, R.string.camera_open_error, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            },
            ContextCompat.getMainExecutor(this)
        )
    }

    private fun vincularCamera(
        cameraProvider: ProcessCameraProvider,
        cameraSelector: CameraSelector
    ): Boolean {
        return try {
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewCamera.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder().build()

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                this,
                cameraSelector,
                preview,
                imageCapture
            )
            true
        } catch (exception: Exception) {
            false
        }
    }

    private fun capturarFoto() {
        val capture = imageCapture ?: run {
            Toast.makeText(this, R.string.camera_open_error, Toast.LENGTH_SHORT).show()
            return
        }

        val photoFile = criarArquivoFoto()
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        btnTirarFoto.isEnabled = false
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val result = Intent().putExtra(EXTRA_PHOTO_URI, Uri.fromFile(photoFile).toString())
                    setResult(RESULT_OK, result)
                    finish()
                }

                override fun onError(exception: ImageCaptureException) {
                    btnTirarFoto.isEnabled = true
                    Toast.makeText(
                        this@PhotoCaptureActivity,
                        R.string.camera_capture_error,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    private fun criarArquivoFoto(): File {
        val baseDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
        val photoDir = File(baseDir, "visitantes").apply { mkdirs() }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(photoDir, "visitante_$timestamp.jpg")
    }

    companion object {
        const val EXTRA_PHOTO_URI = "extra_photo_uri"
    }
}
