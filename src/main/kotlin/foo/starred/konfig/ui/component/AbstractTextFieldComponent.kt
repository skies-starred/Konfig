package foo.starred.konfig.ui.component

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.KeyEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.extensions.rectangle.solid.rectangle
import foo.starred.cascade.graphics.extensions.scissor.scissor
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.base.interfaces.IPrimitiveTypable
import foo.starred.konfig.theme.data.KonfigThemeData
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.abstraction.input.impl.KeyboardInputState
import foo.starred.kontext.api.format.extension.color.alpha
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

open class AbstractTextFieldComponent(theme: KonfigThemeData = KonfigThemeData()) : IPrimitiveElement<AbstractTextFieldComponent>(), IPrimitiveTypable {
    private var initial: String = ""
    private var blink: Long = System.currentTimeMillis()

    private var scroll0: Float = 0f
    private var _cursor: Float = 0f
    private var _selection0: Float = 0f
    private var _selection1: Float = 0f
    private var _width: Float = 0f
    private var _hint: Float = 0f

    private var _change: ((String) -> Unit)? = null
    private var _commit: ((String) -> Unit)? = null
    private var _filter: ((Char) -> Boolean)? = null

    override var x: Float = 0f
    override var y: Float = 0f
    override var width: Float = 0f
    override var height: Float = 0f
    override var color: CascadeGeometricColor = CascadeGeometricColor.WHITE

    var color0: Int = theme.text.argb
    var color1: Int = theme.subtext0.argb
    var color2: Int = theme.accent.argb

    var centered: Boolean = false
    var limit: Int = Int.MAX_VALUE

    var textSize: Float = 10f
        set(next) {
            if (field == next) return
            field = next
            measure()
        }

    var placeholder: String = ""
        set(next) {
            if (field == next) return
            field = next
            measure()
        }

    var value: String = ""
        set(next) {
            if (field == next) return
            field = next
            measure()
            _change?.invoke(field)
        }

    var block: Int = 0
        set(next) {
            val clamped = next.coerceIn(0, value.length)
            if (field == clamped) return
            field = clamped
            selection()
        }

    var anchor: Int = -1
        set(next) {
            if (field == next) return
            field = next
            selection()
        }

    var range: Pair<Int, Int> = 0 to 0
        private set

    var selected: Boolean = false
        private set

    var editing: Boolean = false
        private set

    init {
        on<FocusEvent.Lose> {
            if (!editing) return@on
            finish()
        }

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            cancel()

            val active = editing
            if (!editing) {
                initial = value
                editing = true
                root.focused = self
            }

            blink = System.currentTimeMillis()
            if (!active) {
                block = value.length
                anchor = -1
                return@on
            }

            val font = CascadeFonts.sans
            val x0 = if (centered) this@AbstractTextFieldComponent.x + (width - _width) / 2f else this@AbstractTextFieldComponent.x - scroll0
            val offset = this.x.toFloat() - x0
            var best = 0
            var dist = Float.MAX_VALUE

            for (index in 0..value.length) {
                val delta = abs(font.width(value.substring(0, index), textSize) - offset)
                if (delta >= dist) continue
                dist = delta
                best = index
            }

            anchor = if (KeyboardInputState.States.shift()) anchor.takeIf { it != -1 } ?: block else -1
            block = best
        }

        on<KeyEvent.Press> {
            if (!editing) return@on

            val shift = KeyboardInputState.States.shift()
            val ctrl = KeyboardInputState.States.control()
            blink = System.currentTimeMillis()

            when (key) {
                InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
                    finish()
                    cancel()
                    return@on
                }

                InputConstants.KEY_ESCAPE -> {
                    editing = false
                    root.focused = null
                    anchor = -1
                    value = initial
                    cancel()
                    return@on
                }

                InputConstants.KEY_LEFT -> {
                    if (shift && anchor == -1) anchor = block
                    if (!shift && selected) {
                        block = range.first
                        anchor = -1
                        cancel()
                        return@on
                    }
                    block = max(0, block - 1)
                    cancel()
                    return@on
                }

                InputConstants.KEY_RIGHT -> {
                    if (shift && anchor == -1) anchor = block
                    if (!shift && selected) {
                        block = range.second
                        anchor = -1
                        cancel()
                        return@on
                    }
                    block = min(value.length, block + 1)
                    cancel()
                    return@on
                }

                InputConstants.KEY_BACKSPACE -> {
                    if (erase()) {
                        cancel()
                        return@on
                    }
                    if (block > 0) {
                        value = value.removeRange(block - 1, block)
                        block--
                    }
                    cancel()
                    return@on
                }

                InputConstants.KEY_DELETE -> {
                    if (erase()) {
                        cancel()
                        return@on
                    }
                    if (block < value.length) {
                        value = value.removeRange(block, block + 1)
                    }
                    cancel()
                    return@on
                }

                InputConstants.KEY_A -> {
                    if (!ctrl) return@on
                    anchor = 0
                    block = value.length
                    cancel()
                    return@on
                }

                InputConstants.KEY_C -> {
                    if (!ctrl) return@on
                    if (!selected) return@on
                    MinecraftClient.clipboard = value.substring(range.first, range.second)
                    cancel()
                    return@on
                }

                InputConstants.KEY_X -> {
                    if (!ctrl) return@on
                    if (!selected) return@on
                    MinecraftClient.clipboard = value.substring(range.first, range.second)
                    erase()
                    cancel()
                    return@on
                }

                InputConstants.KEY_V -> {
                    if (!ctrl) return@on
                    val clip = MinecraftClient.clipboard
                    val filtered = _filter?.let { predicate -> clip.filter(predicate) } ?: clip
                    if (filtered.isEmpty()) return@on
                    erase()
                    val room = limit - value.length
                    if (room <= 0) return@on
                    val piece = filtered.take(room)
                    value = value.substring(0, block) + piece + value.substring(block)
                    block += piece.length
                    cancel()
                }
            }
        }

        on<KeyEvent.Type> {
            if (!editing) return@on
            if (char.code < 32) return@on
            if (char.code == 127) return@on
            if (_filter?.invoke(char) == false) return@on
            if (!selected && value.length >= limit) return@on

            erase()
            if (value.length >= limit) return@on

            value = value.substring(0, block) + char + value.substring(block)
            block++
            blink = System.currentTimeMillis()
            cancel()
        }
    }

    fun change(listener: (String) -> Unit) {
        _change = listener
    }

    fun commit(listener: (String) -> Unit) {
        _commit = listener
    }

    fun filter(listener: (Char) -> Boolean) {
        _filter = listener
    }

    fun sync(next: String) {
        initial = next
        anchor = -1
        value = next
        block = next.length
    }

    override fun draw(graphics: GuiGraphicsExtractor) {
        graphics.scissor(x, y - 1f, width, height + 2f) {
            val empty = value.isEmpty() && !editing
            val shown = if (empty) placeholder else value
            val ink = if (empty) color1 else color0
            val width0 = if (empty) _hint else _width

            if (!centered) {
                val scroll1 = if (empty) 0f else max(0f, _width - width + 2f)
                if (_cursor - scroll0 > width - 2f) scroll0 = _cursor - width + 2f
                if (_cursor - scroll0 < 0f) scroll0 = _cursor

                scroll0 = scroll0.coerceIn(0f, scroll1)
            } else {
                scroll0 = 0f
            }

            val x0 = if (centered) x + (width - width0) / 2f else x - scroll0
            val y0 = y + (height - textSize) / 2f

            if (editing && selected) {
                val i0 = min(_selection0, _selection1)
                val i1 = max(_selection0, _selection1)
                graphics.rectangle(x0 + i0, y0 - 0.5f, i1 - i0, textSize + 1f, color2.alpha(0.3f))
            }

            CascadeFonts.sans.extract(graphics, shown, x0, y0, ink, false, textSize)

            if (!editing) return@scissor

            val now = System.currentTimeMillis()
            if (now - blink < 500) {
                graphics.rectangle(x0 + _cursor + 0.5f, y0 - 0.5f, 1f, textSize + 1f, color0)
            }

            if (now - blink > 1000) {
                blink = now
            }
        }
    }

    private fun finish() {
        editing = false
        root.focused = null
        anchor = -1
        _commit?.invoke(value)
    }

    private fun selection() {
        selected = anchor != -1 && anchor != block
        range = if (anchor == -1) block to block else min(anchor, block) to max(anchor, block)
        measure()
    }

    private fun measure() {
        val font = CascadeFonts.sans
        _width = font.width(value, textSize)
        _hint = font.width(placeholder, textSize)
        _cursor = font.width(value.substring(0, min(block, value.length)), textSize)
        if (!selected) return

        _selection0 = font.width(value.substring(0, min(range.first, value.length)), textSize)
        _selection1 = font.width(value.substring(0, min(range.second, value.length)), textSize)
    }

    private fun erase(): Boolean {
        if (!selected) return false

        value = value.substring(0, range.first) + value.substring(range.second)
        block = range.first
        anchor = -1
        return true
    }

    companion object {
        fun field(theme: KonfigThemeData = KonfigThemeData(), block: AbstractTextFieldComponent.() -> Unit): AbstractTextFieldComponent {
            return AbstractTextFieldComponent(theme).apply(block)
        }
    }
}
