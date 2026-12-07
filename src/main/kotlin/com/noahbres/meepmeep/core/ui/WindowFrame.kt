package com.noahbres.meepmeep.core.ui

import java.awt.Dimension
import java.awt.GridBagLayout
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.BoxLayout
import javax.swing.JFrame
import javax.swing.JPanel
import kotlin.math.max
import kotlin.math.min
import kotlin.system.exitProcess

class WindowFrame(title: String, windowSize: Int) : JFrame() {
    companion object {
        private const val MIN_CANVAS_SIZE = 200
    }

    var internalWidth = windowSize
    var internalHeight = windowSize

    val canvas = MainCanvas(internalWidth, internalHeight)
    val canvasPanel = JPanel()

    init {
        setTitle(title)

        defaultCloseOperation = DO_NOTHING_ON_CLOSE
        addWindowListener(object : WindowAdapter() {
            override fun windowClosing(we: WindowEvent?) {
                super.windowClosing(we)

                dispose()
                exitProcess(0)
            }
        })

        setSize(internalWidth, internalHeight)
        setLocationRelativeTo(null)

        isResizable = true

        canvasPanel.layout = BoxLayout(canvasPanel, BoxLayout.Y_AXIS)
        canvasPanel.add(canvas)

        // GridBagLayout centers the canvas panel when the window is not square
        contentPane.layout = GridBagLayout()
        contentPane.add(canvasPanel)
        pack()

        // Keep the field square: the canvas takes the largest square that fits above the sliders
        contentPane.addComponentListener(object : ComponentAdapter() {
            override fun componentResized(e: ComponentEvent?) {
                fitCanvasToWindow()
            }
        })

        canvas.start()
    }

    /** Height used by everything in the canvas panel other than the canvas itself (the sliders). */
    private fun extraPanelHeight(): Int =
        max(0, canvasPanel.preferredSize.height - canvas.preferredSize.height)

    /**
     * Sizes the canvas to the largest square that fits. The window itself is never resized from
     * code (that causes flicker); any leftover space is centered around the square.
     */
    fun fitCanvasToWindow() {
        val contentWidth = contentPane.width
        val contentHeight = contentPane.height
        if (contentWidth <= 0 || contentHeight <= 0) return

        val side = max(MIN_CANVAS_SIZE, min(contentWidth, contentHeight - extraPanelHeight()))

        if (side != canvas.preferredSize.width || side != canvas.preferredSize.height) {
            internalWidth = side
            internalHeight = side
            canvas.setCanvasSize(side, side)
            contentPane.revalidate()
        }
    }

    override fun getMinimumSize(): Dimension {
        val insets = insets
        return Dimension(
            MIN_CANVAS_SIZE + insets.left + insets.right,
            MIN_CANVAS_SIZE + extraPanelHeight() + insets.top + insets.bottom
        )
    }
}
