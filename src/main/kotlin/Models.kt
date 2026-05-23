package com.example

import kotlinx.serialization.Serializable

@Serializable
data class ComputeRequest(
    val matrixA: List<List<Double>>,
    val matrixB: List<List<Double>>
)

@Serializable
data class ComputeResponse(val id: String)

@Serializable
data class ResultResponse(
    val id: String,
    val result: List<List<Double>>? = null,
    val status: String // "processing" или "completed"
)