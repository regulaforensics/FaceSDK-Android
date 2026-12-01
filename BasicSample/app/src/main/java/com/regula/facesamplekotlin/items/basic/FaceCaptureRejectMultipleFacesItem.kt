package com.regula.facesamplekotlin.items.basic

import android.content.Context
import com.regula.facesamplekotlin.category.CategoryItem
import com.regula.facesamplekotlin.util.FaceCaptureResponseUtil
import com.regula.facesdk.FaceSDK
import com.regula.facesdk.configuration.FaceCaptureConfiguration

class FaceCaptureRejectMultipleFacesItem : CategoryItem() {

    override fun onItemSelected(context: Context) {
        val config = FaceCaptureConfiguration.Builder()
            .setRejectMultipleFaces(true)
            .build()
        FaceSDK.Instance().presentFaceCaptureActivity(context, config) { response ->
            // ... check response.image for capture result
            FaceCaptureResponseUtil.response(context, response)
        }
    }

    override val title: String
    get() = "Face Capture (Single Person)"

    override val description: String
    get() = "Reject multiple faces in the captured image"

}