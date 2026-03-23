package com.cameratest

import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext

class CameraPreviewViewManager : SimpleViewManager<CameraPreviewView>() {
  override fun getName(): String = "CameraPreviewView"

  override fun createViewInstance(reactContext: ThemedReactContext): CameraPreviewView {
    return CameraPreviewView(reactContext)
  }
}
