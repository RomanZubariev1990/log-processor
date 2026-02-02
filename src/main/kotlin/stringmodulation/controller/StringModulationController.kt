package stringmodulation.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import stringmodulation.dto.LogAnalysisRequest
import stringmodulation.dto.LogAnalysisResponse
import stringmodulation.service.LogMineService

private const val MAX_BATCH_SIZE = 10_000
private const val MAX_DISTANCE = "0.5"
private const val MAX_DEPTH = "3"
private const val SUPPORT_THRESHOLD = "2"
private const val MERGE_THRESHOLD = "0.7"

@RestController
@RequestMapping("/processing")
class StringModulationController(private val logMineService: LogMineService) {

    @PostMapping
    fun process(
        @RequestBody request: LogAnalysisRequest,
        @RequestParam(defaultValue = MAX_DISTANCE) maxDistance: Double,
        @RequestParam(defaultValue = SUPPORT_THRESHOLD) supportThreshold: Int,
        @RequestParam(defaultValue = MERGE_THRESHOLD) mergeThreshold: Double,
        @RequestParam(defaultValue = MAX_DEPTH) maxDepth: Int
    ): LogAnalysisResponse {
        validateBatchSize(request.logs.size)
        validateParameters(maxDistance, supportThreshold, mergeThreshold, maxDepth)

        return analyzeAndRespond(request.logs, maxDistance, supportThreshold, mergeThreshold, maxDepth)
    }

    @PostMapping("/single-text")
    fun processSingleText(
        @RequestBody logsText: String,
        @RequestParam(defaultValue = MAX_DISTANCE) maxDistance: Double,
        @RequestParam(defaultValue = SUPPORT_THRESHOLD) supportThreshold: Int,
        @RequestParam(defaultValue = MERGE_THRESHOLD) mergeThreshold: Double,
        @RequestParam(defaultValue = MAX_DEPTH) maxDepth: Int
    ): LogAnalysisResponse {
        val logLines = logsText.lines().filter { it.isNotBlank() }

        validateBatchSize(logLines.size)
        validateParameters(maxDistance, supportThreshold, mergeThreshold, maxDepth)

        return analyzeAndRespond(logLines, maxDistance, supportThreshold, mergeThreshold, maxDepth)
    }

    private fun analyzeAndRespond(
        logLines: List<String>,
        maxDistance: Double,
        supportThreshold: Int,
        mergeThreshold: Double,
        maxDepth: Int
    ): LogAnalysisResponse {
        val rootNode = logMineService.analyze(
            logLines = logLines,
            maxDistance = maxDistance,
            supportThreshold = supportThreshold,
            mergeThreshold = mergeThreshold,
            maxDepth = maxDepth
        )
        return LogAnalysisResponse(root = rootNode)
    }

    private fun validateBatchSize(size: Int) {
        require(size <= MAX_BATCH_SIZE) {
            "Batch size exceeds maximum limit of $MAX_BATCH_SIZE log lines. Received: $size"
        }
    }

    private fun validateParameters(
        maxDistance: Double,
        supportThreshold: Int,
        mergeThreshold: Double,
        maxDepth: Int
    ) {
        validateRange(maxDistance, "maxDistance", 0.0, 1.0)
        validateRange(mergeThreshold, "mergeThreshold", 0.0, 1.0)
        validateMinimum(supportThreshold, "supportThreshold", 1)
        validateMinimum(maxDepth, "maxDepth", 1)
    }

    private fun validateRange(value: Double, paramName: String, min: Double, max: Double) {
        if (value !in min..max) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "$paramName must be between $min and $max. Received: $value"
            )
        }
    }

    private fun validateMinimum(value: Int, paramName: String, min: Int) {
        if (value < min) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "$paramName must be at least $min. Received: $value"
            )
        }
    }
}
