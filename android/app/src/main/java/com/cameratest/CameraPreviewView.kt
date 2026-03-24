package com.cameratest

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.facebook.react.uimanager.ThemedReactContext
import java.util.concurrent.ExecutionException

class CameraPreviewView(private val reactContext: ThemedReactContext) : FrameLayout(reactContext) {

    private val previewView = PreviewView(reactContext)
    private var cameraProvider: ProcessCameraProvider? = null

    companion object {
        private const val TAG = "CameraPreviewView"
    }

    init {
        previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE

        addView(
            previewView,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )

    
        installHierarchyFitter(this)
    }

    private fun installHierarchyFitter(view: ViewGroup) {
        view.setOnHierarchyChangeListener(object : ViewGroup.OnHierarchyChangeListener {
            override fun onChildViewRemoved(parent: View?, child: View?) {
            
            }

            override fun onChildViewAdded(parent: View?, child: View?) {
                parent?.measure(
                    MeasureSpec.makeMeasureSpec(measuredWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(measuredHeight, MeasureSpec.EXACTLY)
                )
                parent?.layout(0, 0, parent.measuredWidth, parent.measuredHeight)
            }
        })
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post { startCamera() }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        try {
            cameraProvider?.unbindAll()
        } catch (e: Exception) {
            Log.e(TAG, "Error unbinding camera", e)
        }
    }


    override fun requestLayout() {
        super.requestLayout()
        post {
            measure(
                MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
            )
            layout(left, top, right, bottom)
        }
    }

    private fun startCamera() {
        val activity = reactContext.currentActivity
        val lifecycleOwner = activity as? LifecycleOwner ?: run {
            Log.e(TAG, "Activity is null or not a LifecycleOwner")
            return
        }

        if (lifecycleOwner.lifecycle.currentState == Lifecycle.State.DESTROYED) {
            return
        }

        val hasPermission = ContextCompat.checkSelfPermission(
            reactContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            Log.e(TAG, "Camera permission not granted")
            return
        }

        val providerFuture = ProcessCameraProvider.getInstance(reactContext.applicationContext)

        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                provider.unbindAll()

                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.INITIALIZED)) {
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview
                    )
                    Log.d(TAG, "Camera bound successfully")
                }
            } catch (e: ExecutionException) {
                Log.e(TAG, "Camera initialization failed", e.cause)
            } catch (e: InterruptedException) {
                Log.e(TAG, "Camera initialization interrupted", e)
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error binding camera", e)
            }
        }, ContextCompat.getMainExecutor(reactContext))
    }
}