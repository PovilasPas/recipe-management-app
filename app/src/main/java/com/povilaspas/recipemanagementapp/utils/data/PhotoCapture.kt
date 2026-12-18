package com.povilaspas.recipemanagementapp.utils.data

sealed interface PhotoCapture {
    class Captured(val jpeg: ByteArray) : PhotoCapture
    data object Failed : PhotoCapture
}
