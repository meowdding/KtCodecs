package me.owdding.ktcodecs

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec

@GenerateCodec
object TestObject

data class Complex(val namespace: String, val path: String) {

    companion object {

        @IncludedCodec(keyable = true)
        val CODEC = Codec.STRING.xmap(
            { Complex(it.split(":").first(), it.split(":").lastOrNull() ?: "") },
            { "${it.namespace}:${it.path}" }
        )

        @IncludedCodec(named = "cumulative_long_list")
        val CUMULATIVE_LONG_LIST: Codec<List<Long>> =
            Codec.LONG.listOf().xmap(
                { it.runningFold(0, Long::plus).distinct() },
                { it.reversed().runningFold(0, Long::minus).reversed() },
            )
    }
}

enum class TestEnum {
    A, B, C
}

@GenerateCodec
data class TestData(
    val name: String,
    @FieldName("t") val thing: Map<String, String>,
    @NamedCodec("cumulative_long_list") val cumLong: List<Long>,
    @Compact val list: MutableList<String>,
    @Lenient val nullable: String = "",
    @Inline val complex: Complex,
    val complexMap: Map<Complex, Int>,
    val enumKeyMap: MutableMap<TestEnum, Int>,
    val either: Either<String, Int>,
) {

    companion object {

    }
}

@NamedCodec("test")
@GenerateCodec(generateLazy = true)
data class NotComplex(
    val test1: String = "",
    val complex2: Lazy<Complex2>,
    val test6: String = "",
)

@GenerateCodec(createCodecMethod = true, generateLazy = true)
data class Complex2(
    val test1: String = "",
    val test2: String = "",
    val test3: String = "",
    val test4: String = "",
    val test5: String = "",
    val test: Set<String> = emptySet()
)

@GenerateCodec
data class Generic1<T>(val string: String) {
    companion object {
        @IncludedCodec
        val CODEC = Codec.STRING.xmap({ Generic1<Any>(it) }, Generic1<*>::string)
    }
}