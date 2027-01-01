package foodies.mutation

import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.MethodNode
import org.pitest.bytecode.analysis.ClassTree
import org.pitest.mutationtest.build.InterceptorParameters
import org.pitest.mutationtest.build.InterceptorType
import org.pitest.mutationtest.build.MutationInterceptor
import org.pitest.mutationtest.build.MutationInterceptorFactory
import org.pitest.mutationtest.engine.Location
import org.pitest.mutationtest.engine.Mutater
import org.pitest.mutationtest.engine.MutationDetails
import org.pitest.plugin.Feature

class AccessorFilterFactory : MutationInterceptorFactory {
    override fun createInterceptor(parameters: InterceptorParameters): MutationInterceptor = AccessorFilter()

    override fun provides(): Feature = Feature.named("KACCESSOR").withOnByDefault(true).withDescription(description())

    override fun description() = "Filters mutations in generated property accessors"
}

private class AccessorFilter : MutationInterceptor {
    private var accessors = emptySet<Location>()

    override fun type(): InterceptorType = InterceptorType.FILTER

    override fun begin(tree: ClassTree) {
        accessors = tree.methods().filter { isAccessor(it.rawNode()) }.map { it.asLocation() }.toSet()
    }

    override fun intercept(mutations: Collection<MutationDetails>, mutater: Mutater): Collection<MutationDetails> =
        mutations.filterNot { it.id.location in accessors }

    override fun end() {
        accessors = emptySet()
    }
}

internal fun isAccessor(method: MethodNode): Boolean {
    val opcodes = method.instructions.map { it.opcode }.filter { it >= 0 }
    return opcodes.size == 3 && opcodes[0] == Opcodes.ALOAD && opcodes[1] == Opcodes.GETFIELD &&
        opcodes[2] in Opcodes.IRETURN..Opcodes.ARETURN
}
