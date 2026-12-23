package ua.kpi.smartgrid.pr6

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import ua.kpi.smartgrid.pr6.pz25.SmartGridCalculator

class SmartGridUnitTest {
    private val calculator = SmartGridCalculator()

    @Test
    fun standardCalculation_returnsCorrectPower() {
        // 220 В * 50 А = 11 кВт; при 10% втрат = 9.9 кВт
        val result = calculator.calculateEffectivePower(220.0, 50.0, 10.0)
        assertEquals(9.9, result, 0.001)
    }

    @Test
    fun negativeInputs_returnZero() {
        assertEquals(0.0, calculator.calculateEffectivePower(-220.0, 10.0, 5.0), 0.001)
        assertEquals(0.0, calculator.calculateEffectivePower(220.0, -5.0, 5.0), 0.001)
    }

    @Test
    fun lossAboveHundred_clampedToZeroOutput() {
        assertEquals(0.0, calculator.calculateEffectivePower(380.0, 100.0, 150.0), 0.001)
    }

    @Test
    fun asyncForecast_returnsExpectedValue() = runBlocking {
        val result = calculator.calculateAsyncForecast(400.0, 25.0, 0.0, delayMs = 10L)
        assertEquals(10.0, result, 0.001)
    }
}