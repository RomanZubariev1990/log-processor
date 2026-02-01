package stringmodulation.service

import org.springframework.stereotype.Component

@Component
class PatternTokenizer {
    
    companion object {
        // Date patterns: YYYY-MM-DD, DD/MM/YYYY, MM-DD-YYYY, etc.
        private val DATE_PATTERN = Regex(
            """\b\d{4}[-/]\d{1,2}[-/]\d{1,2}\b|\b\d{1,2}[-/]\d{1,2}[-/]\d{4}\b|\b\d{1,2}[-/]\d{1,2}[-/]\d{2}\b"""
        )
        
        // Time patterns: HH:MM:SS, HH:MM:SS.mmm, HH:MM
        private val TIME_PATTERN = Regex(
            """\b\d{1,2}:\d{2}(?::\d{2})?(?:\.\d{1,6})?\b"""
        )
        
        // IP patterns: IPv4 addresses
        private val IP_PATTERN = Regex(
            """\b(?:\d{1,3}\.){3}\d{1,3}\b"""
        )
        
        // Number patterns: integers, floats, scientific notation
        private val NUMBER_PATTERN = Regex(
            """\b\d+(?:\.\d+)?(?:[eE][+-]?\d+)?\b"""
        )
    }
    
    /**
     * Tokenizes a log line by:
     * 1. Detecting and replacing patterns (date, time, IP, number)
     * 2. Splitting by whitespace
     * 
     * @param logLine The raw log line to tokenize
     * @return List of tokens with patterns replaced by placeholders
     */
    fun tokenize(logLine: String): List<String> {
        var processedLine = logLine
        
        // Order matters: process date/time/IP before generic numbers
        // to avoid partial replacements
        processedLine = DATE_PATTERN.replace(processedLine, "<DATE>")
        processedLine = TIME_PATTERN.replace(processedLine, "<TIME>")
        processedLine = IP_PATTERN.replace(processedLine, "<IP>")
        processedLine = NUMBER_PATTERN.replace(processedLine, "<NUMBER>")
        
        // Split by whitespace and filter out empty strings
        return processedLine.split(Regex("\\s+")).filter { it.isNotEmpty() }
    }
    
    /**
     * Tokenizes a log line and returns it as a space-separated string pattern
     * 
     * @param logLine The raw log line to tokenize
     * @return Pattern string with placeholders
     */
    fun getPattern(logLine: String): String {
        return tokenize(logLine).joinToString(" ")
    }
}
