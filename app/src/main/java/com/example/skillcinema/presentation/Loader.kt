package com.example.skillcinema.presentation

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import com.bumptech.glide.Glide
import com.example.skillcinema.R

class Loader(
    context: Context,
    attrs: AttributeSet
): LinearLayout(context, attrs){

    init {
        inflate(context, R.layout.view_loader, this)

        Glide
            .with(context)
            .load(R.raw.onboarding1)
            .into(findViewById(R.id.loader_image))
    }

}