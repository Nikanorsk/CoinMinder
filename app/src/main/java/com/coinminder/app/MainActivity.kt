package com.coinminder.app

import android.app.Activity
import android.graphics.Outline
import android.os.Bundle
import android.view.View
import android.view.ViewOutlineProvider

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val coin = findViewById<View>(R.id.coin)
        coin.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        coin.clipToOutline = false
        coin.elevation = 16f * resources.displayMetrics.density
    }
}
