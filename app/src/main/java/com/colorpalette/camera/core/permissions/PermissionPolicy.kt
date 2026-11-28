package com.colorpalette.camera.core.permissions
import android.Manifest
import android.os.Build
/**
 * Central permission policy. Runtime requests are deferred until the relevant
 * feature is implemented; Phase 1 does not request unused permissions.
 */
object PermissionPolicy {
    fun camera(): Array<String> = arrayOf(Manifest.permission.CAMERA)
    fun videoRecording(): Array<String> = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
    fun legacyReadExternalStorage(): String? =
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) Manifest.permission.READ_EXTERNAL_STORAGE else null
}
