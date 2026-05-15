package com.example.ksheerasagara

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

class KsheeraSagaraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        val options = FirebaseOptions.Builder()
            .setApplicationId("1:119750369011:web:9044be43dcc826f177a186")
            .setApiKey("AIzaSyBpLmZ2rLxaNkw_Ma3lZX0RGSVowAbdcR8")
            .setProjectId("gen-lang-client-0505601097")
            .build()
            
        FirebaseApp.initializeApp(this, options)
    }
}
