package com.weicijia.studyenglish

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class StudyEnglishApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(this)
    }
}
