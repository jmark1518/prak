package com.example

import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap

class ComputationEngine {
    private val results = ConcurrentHashMap<String, ResultResponse>()
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    fun submit(request: ComputeRequest): String {
        val id = java.util.UUID.randomUUID().toString()
        results[id] = ResultResponse(id = id, status = "processing")
        scope.launch {
            val result = multiplyMatrices(request.matrixA, request.matrixB)
            results[id] = ResultResponse(id = id, result = result, status = "completed")
        }
        return id
    }

    fun getResult(id: String): ResultResponse? = results[id]

    private suspend fun multiplyMatrices(
        a: List<List<Double>>,
        b: List<List<Double>>
    ): List<List<Double>> = withContext(Dispatchers.Default) {
        val n = a.size
        val m = b[0].size
        val p = b.size
        List(n) { i ->
            List(m) { j ->
                var sum = 0.0
                for (k in 0 until p) {
                    sum += a[i][k] * b[k][j]
                }
                sum
            }
        }
    }
}