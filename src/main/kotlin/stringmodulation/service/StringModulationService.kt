package stringmodulation.service

import org.springframework.stereotype.Service

@Service
class StringModulationService {
    fun process(input: String): String {
        // For now, just echo the input
        return input
    }
}
