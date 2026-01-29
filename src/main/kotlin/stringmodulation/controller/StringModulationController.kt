package stringmodulation.controller

import org.springframework.web.bind.annotation.*
import stringmodulation.service.StringModulationService
import stringmodulation.dto.ModulationTextRequest
import stringmodulation.dto.ModulationTextResponse

@RestController
@RequestMapping("/processing")
class StringModulationController(private val service: StringModulationService) {
    @PostMapping
    fun process(@RequestBody request: ModulationTextRequest): ModulationTextResponse {
        val result = service.process(request.`modulation-text`)
        return ModulationTextResponse(result)
    }
}
