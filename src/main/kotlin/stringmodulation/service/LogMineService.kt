package stringmodulation.service

import org.springframework.stereotype.Service
import stringmodulation.dto.ClusterNode

@Service
class LogMineService(
    private val patternTokenizer: PatternTokenizer,
    private val distanceCalculator: DistanceCalculator
) {
    
    /**
     * Analyzes log lines using LogMine hierarchical clustering algorithm.
     * 
     * @param logLines List of raw log lines to analyze
     * @param maxDistance Maximum distance threshold for cluster assignment
     * @param supportThreshold Minimum number of logs required to form a cluster
     * @param mergeThreshold Similarity threshold for merging clusters (0.0-1.0)
     * @param maxDepth Maximum depth of hierarchical clustering
     * @return Root ClusterNode representing the hierarchical structure
     */
    fun analyze(
        logLines: List<String>,
        maxDistance: Double,
        supportThreshold: Int,
        mergeThreshold: Double,
        maxDepth: Int
    ): ClusterNode {
        if (logLines.isEmpty()) {
            return ClusterNode(pattern = "ROOT", children = emptyList())
        }
        
        // Step 1: Tokenize all log lines and group by pattern
        val patternGroups = logLines
            .groupBy { patternTokenizer.getPattern(it) }
            .filter { it.value.size >= supportThreshold }
        
        if (patternGroups.isEmpty()) {
            return ClusterNode(pattern = "ROOT", children = emptyList())
        }
        
        // Step 2: Create initial clusters from pattern groups
        var clusters = patternGroups.map { (pattern, _) ->
            Cluster(pattern = pattern, members = mutableListOf(pattern))
        }.toMutableList()
        
        // Step 3: Build hierarchical structure
        var currentDepth = 1
        while (currentDepth < maxDepth && clusters.size > 1) {
            clusters = mergeCloseClusters(clusters, mergeThreshold)
            currentDepth++
        }
        
        // Step 4: Convert to tree structure
        return buildTreeFromClusters(clusters)
    }
    
    /**
     * Merges clusters that are similar based on the merge threshold.
     */
    private fun mergeCloseClusters(
        clusters: MutableList<Cluster>,
        mergeThreshold: Double
    ): MutableList<Cluster> {
        if (clusters.size <= 1) return clusters
        
        val merged = mutableListOf<Cluster>()
        val used = mutableSetOf<Int>()
        
        for (i in clusters.indices) {
            if (i in used) continue
            
            val currentCluster = clusters[i]
            val similar = mutableListOf<Cluster>()
            similar.add(currentCluster)
            
            for (j in (i + 1) until clusters.size) {
                if (j in used) continue
                
                val distance = distanceCalculator.calculateDistance(
                    currentCluster.pattern,
                    clusters[j].pattern
                )
                
                // If distance is low (patterns are similar), merge them
                if ((1.0 - distance) >= mergeThreshold) {
                    similar.add(clusters[j])
                    used.add(j)
                }
            }
            
            used.add(i)
            
            // Create merged cluster
            if (similar.size > 1) {
                val mergedPattern = findCommonPattern(similar.map { it.pattern })
                val mergedMembers = similar.flatMap { it.members }.toMutableList()
                merged.add(Cluster(pattern = mergedPattern, members = mergedMembers, children = similar))
            } else {
                merged.add(currentCluster)
            }
        }
        
        return merged
    }
    
    /**
     * Finds a common pattern from a list of similar patterns.
     * Uses the shortest pattern or creates a generalized pattern.
     */
    private fun findCommonPattern(patterns: List<String>): String {
        if (patterns.isEmpty()) return ""
        if (patterns.size == 1) return patterns[0]
        
        val tokenLists = patterns.map { it.split(Regex("\\s+")) }
        val maxLength = tokenLists.maxOf { it.size }
        val commonTokens = mutableListOf<String>()
        
        for (i in 0 until maxLength) {
            val tokensAtPosition = tokenLists.mapNotNull { it.getOrNull(i) }.toSet()
            
            if (tokensAtPosition.size == 1) {
                // All patterns have the same token at this position
                commonTokens.add(tokensAtPosition.first())
            } else if (tokensAtPosition.isNotEmpty()) {
                // Different tokens at this position - use wildcard
                commonTokens.add("<*>")
            }
        }
        
        return commonTokens.joinToString(" ")
    }
    
    /**
     * Converts a list of clusters into a hierarchical tree structure.
     */
    private fun buildTreeFromClusters(clusters: List<Cluster>): ClusterNode {
        if (clusters.isEmpty()) {
            return ClusterNode(pattern = "ROOT", children = emptyList())
        }
        
        if (clusters.size == 1) {
            return clusterToNode(clusters[0])
        }
        
        // Multiple clusters - create a root node
        return ClusterNode(
            pattern = "ROOT",
            children = clusters.map { clusterToNode(it) }
        )
    }
    
    /**
     * Converts a Cluster to a ClusterNode.
     */
    private fun clusterToNode(cluster: Cluster): ClusterNode {
        val children = if (cluster.children.isNotEmpty()) {
            cluster.children.map { clusterToNode(it) }
        } else {
            emptyList()
        }
        
        return ClusterNode(
            pattern = cluster.pattern,
            children = children
        )
    }
    
    /**
     * Internal data class representing a cluster during processing.
     */
    private data class Cluster(
        val pattern: String,
        val members: MutableList<String>,
        val children: List<Cluster> = emptyList()
    )
}
