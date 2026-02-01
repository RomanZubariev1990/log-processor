package stringmodulation.dto

/**
 * Request for log analysis containing a batch of log lines
 */
data class LogAnalysisRequest(
    val logs: List<String>
)

/**
 * Response containing the hierarchical cluster tree
 */
data class LogAnalysisResponse(
    val root: ClusterNode
)

/**
 * Represents a node in the hierarchical cluster tree.
 * Contains only patterns, no original log lines.
 */
data class ClusterNode(
    val pattern: String,
    val children: List<ClusterNode> = emptyList()
)
