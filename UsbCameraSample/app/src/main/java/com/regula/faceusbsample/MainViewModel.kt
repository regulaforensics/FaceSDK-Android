package com.regula.faceusbsample

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.regula.facesdk.FaceSDK
import com.regula.facesdk.configuration.FaceCaptureConfiguration
import com.regula.facesdk.configuration.LivenessConfiguration
import com.regula.facesdk.enums.LivenessType
import com.regula.facesdk.enums.ScreenOrientation
import com.regula.facesdk.exception.InitException
import com.regula.facesdk.model.results.FaceCaptureResponse
import com.regula.facesdk.model.results.LivenessResponse

class MainViewModel : ViewModel() {

    var flip: Boolean = false
    var portrait: Boolean = true
    var landscape: Boolean = false
    var angle: Int = 0
    var isLivenessMode: Boolean = true
    var livenessType: LivenessType = LivenessType.ACTIVE

    val livenessSuccessCompletion = MutableLiveData<LivenessResponse?>()
    val faceCaptureSuccessCompletion = MutableLiveData<FaceCaptureResponse?>()

    fun initFaceSdk(context: Context) {
        FaceSDK.Instance().initialize(context) { status: Boolean, e: InitException? ->
            if (!status) {
                Toast.makeText(
                    context,
                    "Init finished with error: " + (e?.message ?: ""),
                    Toast.LENGTH_LONG
                ).show()
                return@initialize
            }
            Log.d("MainActivity", "FaceSDK init completed successfully")
        }
    }

    fun start(context: Context, isUsbCamera: Boolean) {
        if (isLivenessMode) {
            startLiveness(context, isUsbCamera)
        } else {
            faceCapture(context, isUsbCamera)
        }
    }

    private fun screenOrientations(): Array<ScreenOrientation> {
        return when {
            portrait && landscape -> arrayOf(
                ScreenOrientation.PORTRAIT,
                ScreenOrientation.LANDSCAPE
            )
            landscape -> arrayOf(ScreenOrientation.LANDSCAPE)
            else -> arrayOf(ScreenOrientation.PORTRAIT)
        }
    }

    private fun startLiveness(context: Context, isUsbCamera: Boolean) {
        val builder = LivenessConfiguration.Builder()
            .setCameraSwitchEnabled(false)
            .setVibrateOnStep(true)
            .setUsbCamera(isUsbCamera)
            .setScreenOrientation(*screenOrientations())
            .setType(livenessType)
        if (isUsbCamera) {
            builder.setUsbCameraMirrorPreview(flip)
                .setCameraRotationAngle(angle)
        }
        val configuration = builder.build()

        FaceSDK.Instance().startLiveness(context, configuration) { response ->
            livenessSuccessCompletion.value = response
        }
    }

    private fun faceCapture(context: Context, isUsbCamera: Boolean) {
        val builder = FaceCaptureConfiguration.Builder()
            .setCameraSwitchEnabled(false)
            .setVibrateOnStep(true)
            .setUsbCamera(isUsbCamera)
            .setScreenOrientation(*screenOrientations())
        if (isUsbCamera) {
            builder.setUsbCameraMirrorPreview(flip)
                .setCameraRotationAngle(angle)
        }
        val configuration = builder.build()

        FaceSDK.Instance().presentFaceCaptureActivity(context, configuration) { response ->
            faceCaptureSuccessCompletion.value = response
        }
    }
}
