package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

@DrawableRes
fun resolveSipPortDrawable(imageKey: String): Int {
    return when (imageKey) {
        "banner_coffee" -> R.drawable.img_banner_coffee_1798042672696
        "banner_slush" -> R.drawable.img_banner_slush_smoothie_1798042673655
        "shawarma_feast" -> R.drawable.img_shawarma_feast_1798042672401
        "milkshake_tea" -> R.drawable.img_milkshake_tea_1798042671864
        "prod_coffee" -> R.drawable.img_prod_coffee
        "prod_slush" -> R.drawable.img_prod_slush
        "prod_smoothie" -> R.drawable.img_prod_smoothie
        "prod_juice" -> R.drawable.img_prod_juice
        "prod_milkshake" -> R.drawable.img_prod_milkshake
        "prod_iced_tea" -> R.drawable.img_prod_iced_tea
        else -> R.drawable.img_banner_coffee_1798042672696
    }
}
