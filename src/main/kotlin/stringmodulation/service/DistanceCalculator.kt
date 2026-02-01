package stringmodulation.service

import org.springframework.stereotype.Component
import kotlin.math.max

@Component
class DistanceCalculator {
    
    /**
     * Calculates the token-based distance between two tokenized log patterns.
     * Uses position-by-position comparison and normalizes by the maximum sequence length.
     * 
     * Distance = (number of mismatches + length difference) / max(length1, length2)
     * 
     * @param tokens1 First list of tokens
     * @param tokens2 Second list of tokens
     * @return Normalized distance value between 0.0 (identical) and 1.0 (completely different)
     */
    fun calculateDistance(tokens1: List<String>, tokens2: List<String>): Double {
        if (tokens1.isEmpty() && tokens2.isEmpty()) return 0.0
        if (tokens1.isEmpty() || tokens2.isEmpty()) return 1.0
        
        val maxLength = max(tokens1.size, tokens2.size)
        val minLength = kotlin.math.min(tokens1.size, tokens2.size)
        
        var mismatches = 0
        
        // Compare tokens position by position
        for (i in 0 until minLength) {
            if (tokens1[i] != tokens2[i]) {
                mismatches++
            }
        }
        
        // Add length difference as additional mismatches
        val lengthDifference = maxLength - minLength
        val totalMismatches = mismatches + lengthDifference
        
        // Normalize by max length
        return totalMismatches.toDouble() / maxLength.toDouble()
    }
    
    /**
     * Calculates distance between two pattern strings.
     * Splits by whitespace before calculating distance.
     * 
     * @param pattern1 First pattern string
     * @param pattern2 Second pattern string
     * @return Normalized distance value between 0.0 and 1.0
     */
    fun calculateDistance(pattern1: String, pattern2: String): Double {
        val tokens1 = pattern1.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val tokens2 = pattern2.split(Regex("\\s+")).filter { it.isNotEmpty() }
        return calculateDistance(tokens1, tokens2)
    }
}
