package me.owdding.ktcodecs.utils

import com.google.devtools.ksp.symbol.KSClassDeclaration

internal data class GenerateCodecData(
    val declaration: KSClassDeclaration,
    val generateLazy: Boolean,
    val generateDefault: Boolean,
    val createCodecMethod: Boolean,
    val includeInLookup: Boolean,
    val isGeneric: Boolean,
)