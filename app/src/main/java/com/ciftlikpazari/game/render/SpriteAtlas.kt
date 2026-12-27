package com.ciftlikpazari.game.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.ciftlikpazari.game.R
import com.ciftlikpazari.game.model.ProductType

/**
 * Loads and caches all pre-rendered 3D-stylized cartoon PNG sprites from drawable-nodpi.
 */
class SpriteAtlas(context: Context) {
    private val res = context.resources
    private val opts = BitmapFactory.Options().apply {
        inScaled = false
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    val barn: Bitmap = load(R.drawable.spr_barn)
    val coop: Bitmap = load(R.drawable.spr_coop)
    val eggMachine: Bitmap = load(R.drawable.spr_egg_machine)
    val bakery: Bitmap = load(R.drawable.spr_bakery)
    val dairy: Bitmap = load(R.drawable.spr_dairy)
    val patisserie: Bitmap = load(R.drawable.spr_patisserie)

    val playerFemale: Bitmap = load(R.drawable.spr_player_female)
    val playerMale: Bitmap = load(R.drawable.spr_player_male)
    val workerAli: Bitmap = load(R.drawable.spr_worker_ali)
    val workerZeynep: Bitmap = load(R.drawable.spr_worker_zeynep)
    val cashier: Bitmap = load(R.drawable.spr_cashier)

    val customer1: Bitmap = load(R.drawable.spr_customer_1)
    val customer2: Bitmap = load(R.drawable.spr_customer_2)
    val customer3: Bitmap = load(R.drawable.spr_customer_3)
    val customerVip: Bitmap = load(R.drawable.spr_customer_vip)

    val chicken: Bitmap = load(R.drawable.spr_chicken)
    val cow: Bitmap = load(R.drawable.spr_cow)
    val tractor: Bitmap = load(R.drawable.spr_tractor)
    val tree: Bitmap = load(R.drawable.spr_tree)
    val haybale: Bitmap = load(R.drawable.spr_haybale)
    val cashStack: Bitmap = load(R.drawable.spr_cash_stack)

    private val productMap: Map<ProductType, Bitmap> = mapOf(
        ProductType.EGG to load(R.drawable.spr_prod_egg),
        ProductType.WHEAT to load(R.drawable.spr_prod_wheat),
        ProductType.MILK to load(R.drawable.spr_prod_milk),
        ProductType.BREAD to load(R.drawable.spr_prod_bread),
        ProductType.CHEESE to load(R.drawable.spr_prod_cheese),
        ProductType.CAKE to load(R.drawable.spr_prod_cake)
    )

    val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val dstRect = RectF()

    fun productBitmap(type: ProductType): Bitmap = productMap.getValue(type)

    fun customerBitmap(customerId: Int, isVip: Boolean): Bitmap {
        if (isVip) return customerVip
        return when (customerId % 3) {
            0 -> customer1
            1 -> customer2
            else -> customer3
        }
    }

    /**
     * Draws a sprite anchored at (anchorX, anchorY) bottom-center with optional flip,
     * squash-and-stretch, and gentle rotation for lively game feel.
     */
    fun drawAnchored(
        canvas: Canvas,
        bmp: Bitmap,
        anchorX: Float,
        anchorY: Float,
        targetWidth: Float,
        anchorYRatio: Float = 0.92f,
        flipX: Boolean = false,
        scaleX: Float = 1f,
        scaleY: Float = 1f,
        rotationDeg: Float = 0f,
        alpha: Int = 255
    ) {
        val aspect = bmp.height.toFloat() / bmp.width.toFloat().coerceAtLeast(1f)
        val w = targetWidth * scaleX
        val h = targetWidth * aspect * scaleY

        bitmapPaint.alpha = alpha
        canvas.save()
        canvas.translate(anchorX, anchorY)
        if (rotationDeg != 0f) canvas.rotate(rotationDeg)
        if (flipX) canvas.scale(-1f, 1f)
        dstRect.set(-w * 0.5f, -h * anchorYRatio, w * 0.5f, h * (1f - anchorYRatio))
        canvas.drawBitmap(bmp, null, dstRect, bitmapPaint)
        canvas.restore()
        bitmapPaint.alpha = 255
    }

    private fun load(resId: Int): Bitmap =
        BitmapFactory.decodeResource(res, resId, opts)
            ?: Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
}
