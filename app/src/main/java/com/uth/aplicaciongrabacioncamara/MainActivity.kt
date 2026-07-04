package com.uth.aplicaciongrabacioncamara

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var videoView: VideoView
    private lateinit var btnGrabar: Button
    private lateinit var btnSalvar: Button
    private lateinit var layoutPlaceholder: LinearLayout
    private lateinit var rvGallery: RecyclerView
    private lateinit var adapter: VideoGalleryAdapter
    
    private var videoUri: Uri? = null
    private lateinit var dbHelper: VideoDbHelper

    private val recordVideoLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            videoUri = result.data?.data
            showVideoPreview(videoUri)
            Toast.makeText(this, "Video capturado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        videoView = findViewById(R.id.videoView)
        btnGrabar = findViewById(R.id.btnGrabar)
        btnSalvar = findViewById(R.id.btnSalvar)
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder)
        rvGallery = findViewById(R.id.rvGallery)
        
        dbHelper = VideoDbHelper(this)

        setupGallery()
        loadLastRecordedVideo()

        val mediaController = MediaController(this)
        mediaController.setAnchorView(videoView)
        videoView.setMediaController(mediaController)

        btnGrabar.setOnClickListener {
            if (checkPermissions()) {
                val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
                recordVideoLauncher.launch(intent)
            } else {
                requestPermissions()
            }
        }

        btnSalvar.setOnClickListener {
            videoUri?.let { uri ->
                val rowId = dbHelper.insertVideoPath(uri.toString())
                if (rowId != -1L) {
                    Toast.makeText(this, "Guardado en SQLite (ID: $rowId)", Toast.LENGTH_SHORT).show()
                    resetUI()
                    refreshGallery()
                } else {
                    Toast.makeText(this, "Error al guardar en SQLite", Toast.LENGTH_SHORT).show()
                }
            } ?: run {
                Toast.makeText(this, "Primero graba un video", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupGallery() {
        val allVideos = dbHelper.getAllVideoPaths()
        adapter = VideoGalleryAdapter(
            allVideos,
            onItemClick = { path ->
                showVideoPreview(Uri.parse(path))
            },
            onItemLongClick = { path ->
                showDeleteConfirmationDialog(path)
            }
        )
        rvGallery.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false)
        rvGallery.adapter = adapter
    }

    private fun showDeleteConfirmationDialog(path: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Eliminar Video")
            .setMessage("¿Estás seguro de que quieres eliminar este video de la galería?")
            .setPositiveButton("Eliminar") { _, _ ->
                val deletedRows = dbHelper.deleteVideoByPath(path)
                if (deletedRows > 0) {
                    Toast.makeText(this, "Video eliminado", Toast.LENGTH_SHORT).show()
                    refreshGallery()
                    // Si el video eliminado es el que se está previsualizando, limpiar UI
                    if (videoUri?.toString() == path) {
                        resetUI()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun refreshGallery() {
        adapter.updateData(dbHelper.getAllVideoPaths())
    }

    private fun showVideoPreview(uri: Uri?) {
        uri?.let {
            videoUri = it
            layoutPlaceholder.visibility = View.GONE
            videoView.setVideoURI(it)
            videoView.start()
        }
    }

    private fun resetUI() {
        videoUri = null
        videoView.stopPlayback()
        videoView.setVideoURI(null)
        layoutPlaceholder.visibility = View.VISIBLE
    }

    private fun loadLastRecordedVideo() {
        val allVideos = dbHelper.getAllVideoPaths()
        if (allVideos.isNotEmpty()) {
            val lastVideoPath = allVideos.last()
            showVideoPreview(Uri.parse(lastVideoPath))
            videoView.pause() // Solo cargar, no auto-reproducir
            videoView.seekTo(1)
        }
    }

    private fun checkPermissions(): Boolean {
        val cameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        val storagePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        return cameraPermission == PackageManager.PERMISSION_GRANTED &&
                storagePermission == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE),
            100
        )
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
                recordVideoLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Permisos denegados", Toast.LENGTH_SHORT).show()
            }
        }
    }
}