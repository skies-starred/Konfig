package foo.starred.konfig.ui.constraint

import foo.starred.cascade.constraints.base.ISizeConstraint
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement

class StackSizeConstraint(private val width0: Float, private val padding: Float = 0f) : ISizeConstraint {
    override fun _width(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
        return width0
    }

    override fun _height(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
        var total = 0f

        for (child in element.children) {
            if (!child.visible) continue

            child.constrain(element)
            total += child.height
        }

        return total + padding
    }
}
