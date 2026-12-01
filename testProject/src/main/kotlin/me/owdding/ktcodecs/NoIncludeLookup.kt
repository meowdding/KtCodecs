package me.owdding.ktcodecs

import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import me.owdding.ktcodecs.generated.DispatchHelper
import me.owdding.ktcodecs.generated.TestProjectCodecs
import java.util.Optional
import kotlin.reflect.KClass

fun main() {
    val singleShort = JsonPrimitive(5.toShort())
    val parsedShort = parse<Meow>(singleShort)
    println("parsed single short: $parsedShort")

    val obj = JsonObject().apply {
        addProperty("type", "ma_mow")
        addProperty("bool", true)
    }

    val parsedObj = parse<Meow>(obj)
    println("parsed obj: $parsedObj")
}

@GenerateDispatchCodec(Meow::class, includeInLookup = false)
enum class MeowType(override val type: KClass<out Meow>) : DispatchHelper<Meow> {
    MA_MOW(MaMow::class),
    MRRP(Mrrp::class),
    MIAU(Miau::class),
    ;

    companion object {
        @IncludedCodec
        val CODEC: Codec<Meow> = Codec.withAlternative(
            TestProjectCodecs.MeowCodec.codec(),
            Codec.SHORT.flatXmap(
                { DataResult.success(Mrrp(it.toInt())) },
                { DataResult.success(it.int.toShort()) }
            )
        )

        fun getType(id: String): MeowType {
            return entries.find { it.id.equals(id, true) } ?: error("Unknown MeowType: $id")
        }
    }
}

@GenerateCodec(includeInLookup = false)
data class MaMow(val string: String) : Meow(MeowType.MA_MOW) {
    companion object {
        @IncludedCodec
        val CODEC: MapCodec<MaMow> = Codec.mapEither(
            TestProjectCodecs.MaMowCodec,
            RecordCodecBuilder.mapCodec {
                it.group(
                    Codec.BOOL.optionalFieldOf("bool").forGetter { Optional.empty() /* Empty because it should never encode here, always decode */ }
                ).apply(it) { a ->
                    MaMow(a.get().toString())
                }
            }
        ).xmap(Either<MaMow, MaMow>::unwrap, Either<MaMow, MaMow>::left)
    }
}

@GenerateCodec
data class Mrrp(val int: Int) : Meow(MeowType.MRRP)

@GenerateCodec
data class Miau(val hi: Long) : Meow(MeowType.MRRP)

abstract class Meow(val type: MeowType)