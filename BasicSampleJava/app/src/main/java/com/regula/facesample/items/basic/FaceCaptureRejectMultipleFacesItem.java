package com.regula.facesample.items.basic;

import android.content.Context;

import com.regula.facesample.items.CategoryItem;
import com.regula.facesample.util.FaceCaptureResponseUtil;
import com.regula.facesdk.FaceSDK;
import com.regula.facesdk.configuration.FaceCaptureConfiguration;

public class FaceCaptureRejectMultipleFacesItem extends CategoryItem {

    @Override
    public void onItemSelected(Context context) {
        FaceCaptureConfiguration config = new FaceCaptureConfiguration.Builder()
                .setRejectMultipleFaces(true)
                .build();
        FaceSDK.Instance().presentFaceCaptureActivity(context, config,
                faceCaptureResponse -> FaceCaptureResponseUtil.response(context, faceCaptureResponse));
    }

    @Override
    public String getTitle() {
        return "Face Capture (Single Person)";
    }

    @Override
    public String getDescription() {
        return "Reject multiple faces in the captured image";
    }
}

