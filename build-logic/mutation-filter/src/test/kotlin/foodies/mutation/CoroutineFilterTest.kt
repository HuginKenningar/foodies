package foodies.mutation

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CoroutineFilterTest {
    private val nullReturn = "org.pitest.mutationtest.engine.gregor.mutators.returns.NullReturnValsMutator"
    private val negate = "org.pitest.mutationtest.engine.gregor.mutators.NegateConditionalsMutator"
    private val suspending = "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;"

    @Test
    fun `filters inlined flows and the result of suspend functions`() {
        assertTrue(isGeneratedForCoroutines("Model\$\$inlined\$map\$1", "emit", "()V", negate))
        assertTrue(isGeneratedForCoroutines("Model", "load", suspending, nullReturn))
        assertTrue(isGeneratedForCoroutines("Model\$load\$1", "invokeSuspend", "()V", nullReturn))
    }

    @Test
    fun `keeps the rest of the code`() {
        assertFalse(isGeneratedForCoroutines("Model", "load", suspending, negate))
        assertFalse(isGeneratedForCoroutines("Model", "name", "()Ljava/lang/String;", nullReturn))
    }
}
