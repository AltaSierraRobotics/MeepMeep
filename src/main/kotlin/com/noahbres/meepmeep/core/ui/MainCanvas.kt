package com.noahbres.meepmeep.core.ui

import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import javax.swing.JPanel

/**
 * Drawing surface for the field. The render loop draws each frame into an offscreen image
 * (beginFrame/endFrame) and Swing paints the last finished frame, so resizing never exposes a
 * blank or half-drawn surface.
 */
class MainCanvas(private var internalWidth: Int, private var internalHeight: Int) : JPanel() {
    private val lock = Any()

    private var front: BufferedImage? = null
    private var back: BufferedImage? = null

    init {
        isOpaque = true
        isFocusable = true
        layout = null
        applySize()
    }

    private fun applySize() {
        val size = Dimension(internalWidth, internalHeight)
        preferredSize = size
        minimumSize = size
        maximumSize = size
    }

    /** Sets the requested canvas size; the layout applies it on the next pass. */
    fun setCanvasSize(width: Int, height: Int) {
        if (width == internalWidth && height == internalHeight) return
        internalWidth = width
        internalHeight = height
        applySize()
        revalidate()
    }

    fun start() {
        requestFocus()
    }

    /** Starts a frame: returns a graphics context for an offscreen image matching the canvas size. */
    fun beginFrame(): Graphics2D {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)

        var image = back
        if (image == null || image.width != w || image.height != h) {
            image = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
            back = image
        }

        val g = image.createGraphics()
        g.color = background
        g.fillRect(0, 0, w, h)
        return g
    }

    /** Publishes the frame started by [beginFrame] and schedules it to be painted. */
    fun endFrame() {
        synchronized(lock) {
            val finished = back
            back = front
            front = finished
        }
        repaint()
    }

    override fun paintComponent(g: Graphics) {
        // Fill first so any area the last frame doesn't cover matches the theme instead of flashing
        g.color = background
        g.fillRect(0, 0, width, height)

        synchronized(lock) {
            front?.let { g.drawImage(it, 0, 0, null) }
        }
    }

    override fun getPreferredSize(): Dimension {
        return Dimension(internalWidth, internalHeight)
    }
}
