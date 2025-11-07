package com.kapoue.transfertapp.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.VectorDrawable
import android.util.Log

/**
 * Utilitaires pour la conversion des Drawable en Bitmap
 * Améliore la gestion des icônes d'applications
 */
object DrawableUtils {
    
    private const val TAG = "TransfertApp_DrawableUtils"
    
    /**
     * Convertit un Drawable en Bitmap avec support pour différents types
     * @param drawable Le drawable à convertir
     * @param size Taille souhaitée pour le bitmap (défaut: taille intrinsèque)
     * @return Bitmap ou null si la conversion échoue
     */
    fun drawableToBitmap(drawable: Drawable?, size: Int = 0): Bitmap? {
        if (drawable == null) {
            Log.w(TAG, "Drawable null fourni")
            return null
        }
        
        return try {
            when (drawable) {
                is BitmapDrawable -> {
                    Log.d(TAG, "Conversion BitmapDrawable")
                    drawable.bitmap
                }
                is VectorDrawable -> {
                    Log.d(TAG, "Conversion VectorDrawable")
                    convertVectorDrawableToBitmap(drawable, size)
                }
                else -> {
                    Log.d(TAG, "Conversion Drawable générique: ${drawable::class.simpleName}")
                    convertGenericDrawableToBitmap(drawable, size)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la conversion Drawable->Bitmap", e)
            null
        }
    }
    
    /**
     * Convertit un VectorDrawable en Bitmap
     */
    private fun convertVectorDrawableToBitmap(vectorDrawable: VectorDrawable, size: Int): Bitmap? {
        val width = if (size > 0) size else vectorDrawable.intrinsicWidth
        val height = if (size > 0) size else vectorDrawable.intrinsicHeight
        
        if (width <= 0 || height <= 0) {
            Log.w(TAG, "Dimensions invalides pour VectorDrawable: ${width}x${height}")
            return null
        }
        
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        vectorDrawable.setBounds(0, 0, canvas.width, canvas.height)
        vectorDrawable.draw(canvas)
        
        return bitmap
    }
    
    /**
     * Convertit un Drawable générique en Bitmap
     */
    private fun convertGenericDrawableToBitmap(drawable: Drawable, size: Int): Bitmap? {
        val width = if (size > 0) size else drawable.intrinsicWidth
        val height = if (size > 0) size else drawable.intrinsicHeight
        
        if (width <= 0 || height <= 0) {
            Log.w(TAG, "Dimensions invalides pour Drawable: ${width}x${height}")
            return null
        }
        
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        
        return bitmap
    }
}