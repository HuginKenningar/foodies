package foodies.mutation

import kotlin.test.Test
import kotlin.test.assertEquals
import org.objectweb.asm.ClassReader
import org.objectweb.asm.tree.ClassNode

class AccessorFilterTest {
    @Suppress("unused")
    private class Sample(val plain: Int, val text: String) {
        val computed: Int get() = plain + 1

        fun action() = text.length
    }

    @Test
    fun `recognises only generated accessors`() {
        val node = ClassNode()
        ClassReader(Sample::class.java.name).accept(node, 0)
        val accessors = node.methods.filter(::isAccessor).map { it.name }
        assertEquals(setOf("getPlain", "getText"), accessors.toSet())
    }
}
