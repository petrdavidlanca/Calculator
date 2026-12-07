package com.example.calculator

import com.example.calculator.domain.CalculatorAction
import com.example.calculator.domain.CalculatorOperation
import com.example.calculator.domain.ScientificFunction
import com.example.calculator.packages.converter.MetricCurrencyConverterPackage
import com.example.calculator.packages.input.PhotoScanPackage
import com.example.calculator.ui.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalculatorViewModelTest {

    private lateinit var viewModel: CalculatorViewModel

    @Before
    fun setUp() {
        viewModel = CalculatorViewModel()
    }

    @Test
    fun enterDigits_updatesEquationAndCursor() {
        viewModel.onAction(CalculatorAction.Number(1))
        viewModel.onAction(CalculatorAction.Number(2))
        viewModel.onAction(CalculatorAction.Number(3))

        assertEquals("123", viewModel.state.value.equation)
        assertEquals(3, viewModel.state.value.cursorPosition)
    }

    @Test
    fun cursorMovement_insertsAndDeletesAtArbitraryPosition() {
        // Type "12+34"
        viewModel.onAction(CalculatorAction.Number(1))
        viewModel.onAction(CalculatorAction.Number(2))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Add))
        viewModel.onAction(CalculatorAction.Number(3))
        viewModel.onAction(CalculatorAction.Number(4))
        assertEquals("12+34", viewModel.state.value.equation)
        assertEquals("46", viewModel.state.value.previewResult)

        // Move cursor between 1 and 2, insert 5 -> "152+34"
        viewModel.onAction(CalculatorAction.SetCursor(1))
        viewModel.onAction(CalculatorAction.Number(5))
        assertEquals("152+34", viewModel.state.value.equation)
        assertEquals(2, viewModel.state.value.cursorPosition)
        assertEquals("186", viewModel.state.value.previewResult)

        // Backspace at cursor 2 deletes '5' -> back to "12+34"
        viewModel.onAction(CalculatorAction.Delete)
        assertEquals("12+34", viewModel.state.value.equation)
        assertEquals(1, viewModel.state.value.cursorPosition)
        assertEquals("46", viewModel.state.value.previewResult)
    }

    @Test
    fun fullCalculationFlow_evaluatesPrecedenceAndRecordsHistory() {
        // 5 + 3 × 2 = 11 (standard order of operations)
        viewModel.onAction(CalculatorAction.Number(5))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Add))
        viewModel.onAction(CalculatorAction.Number(3))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Multiply))
        viewModel.onAction(CalculatorAction.Number(2))
        assertEquals("11", viewModel.state.value.previewResult)

        viewModel.onAction(CalculatorAction.Calculate)

        val state = viewModel.state.value
        assertEquals("11", state.equation)
        assertEquals("5+3×2 =", state.previousExpression)
        assertEquals(2, state.cursorPosition)
        assertNull(state.errorMessage)
        assertEquals(1, state.history.size)
        assertEquals("5+3×2", state.history.first().expression)
        assertEquals("11", state.history.first().result)
    }

    @Test
    fun historyPauseAndResume_controlsRecording() {
        assertFalse(viewModel.state.value.isHistoryPaused)
        viewModel.onAction(CalculatorAction.ToggleHistoryPaused)
        assertTrue(viewModel.state.value.isHistoryPaused)

        // Calculation while paused should NOT be saved
        viewModel.onAction(CalculatorAction.Number(6))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Multiply))
        viewModel.onAction(CalculatorAction.Number(7))
        viewModel.onAction(CalculatorAction.Calculate)
        assertEquals("42", viewModel.state.value.equation)
        assertTrue(viewModel.state.value.history.isEmpty())

        // Unpause -> next calculation IS saved
        viewModel.onAction(CalculatorAction.ToggleHistoryPaused)
        assertFalse(viewModel.state.value.isHistoryPaused)
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Add))
        viewModel.onAction(CalculatorAction.Number(8))
        viewModel.onAction(CalculatorAction.Calculate)
        assertEquals("50", viewModel.state.value.equation)
        assertEquals(1, viewModel.state.value.history.size)
        assertEquals("50", viewModel.state.value.history.first().result)
    }

    @Test
    fun clearAction_resetsEquationButPreservesHistoryAndModes() {
        viewModel.onAction(CalculatorAction.ToggleScientificMode)
        viewModel.onAction(CalculatorAction.Number(9))
        viewModel.onAction(CalculatorAction.Scientific(ScientificFunction.Sqrt))
        viewModel.onAction(CalculatorAction.Calculate)
        assertEquals("3", viewModel.state.value.equation)
        assertEquals(1, viewModel.state.value.history.size)

        viewModel.onAction(CalculatorAction.Clear)
        val state = viewModel.state.value
        assertEquals("", state.equation)
        assertEquals(0, state.cursorPosition)
        assertTrue(state.isScientificMode)
        assertEquals(1, state.history.size)
    }

    @Test
    fun divisionByZero_displaysError() {
        viewModel.onAction(CalculatorAction.Number(5))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Divide))
        viewModel.onAction(CalculatorAction.Number(0))
        viewModel.onAction(CalculatorAction.Calculate)

        assertEquals("Cannot divide by 0", viewModel.state.value.errorMessage)
    }

    @Test
    fun selectAndClearHistory_worksCleanly() {
        viewModel.onAction(CalculatorAction.Number(6))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Multiply))
        viewModel.onAction(CalculatorAction.Number(7))
        viewModel.onAction(CalculatorAction.Calculate)

        val savedEntry = viewModel.state.value.history.first()
        viewModel.onAction(CalculatorAction.Clear)
        viewModel.onAction(CalculatorAction.SelectHistoryEntry(savedEntry))
        assertEquals("42", viewModel.state.value.equation)

        viewModel.onAction(CalculatorAction.ClearHistory)
        assertTrue(viewModel.state.value.history.isEmpty())
    }

    @Test
    fun packages_installDisableEnableAndUninstallLifecycle() {
        val converterId = MetricCurrencyConverterPackage.id
        val scanId = PhotoScanPackage.id

        assertTrue(viewModel.state.value.packages[converterId]!!.isInstalled)
        assertTrue(viewModel.state.value.packages[converterId]!!.isEnabled)
        assertFalse(viewModel.state.value.packages[scanId]!!.isInstalled)

        viewModel.onAction(CalculatorAction.SetPackageEnabled(scanId, true))
        assertFalse(viewModel.state.value.packages[scanId]!!.isEnabled)

        viewModel.onAction(CalculatorAction.InstallPackage(scanId))
        assertTrue(viewModel.state.value.packages[scanId]!!.isInstalled)
        assertTrue(viewModel.state.value.packages[scanId]!!.isEnabled)

        viewModel.onAction(CalculatorAction.SetPackageEnabled(scanId, false))
        assertTrue(viewModel.state.value.packages[scanId]!!.isInstalled)
        assertFalse(viewModel.state.value.packages[scanId]!!.isEnabled)

        viewModel.onAction(CalculatorAction.UninstallPackage(converterId))
        assertFalse(viewModel.state.value.packages[converterId]!!.isInstalled)
        assertFalse(viewModel.state.value.packages[converterId]!!.isEnabled)
    }

    @Test
    fun applyExternalResult_setsEquationAndRecordsHistory() {
        viewModel.onAction(CalculatorAction.ApplyExternalResult("108", "100 EUR → USD"))

        assertEquals("108", viewModel.state.value.equation)
        assertEquals("100 EUR → USD =", viewModel.state.value.previousExpression)
        assertEquals(1, viewModel.state.value.history.size)
        assertEquals("108", viewModel.state.value.history.first().result)
    }

    @Test
    fun smartParenthesisButton_opensAndClosesContextually() {
        // (2+3)(4+1) = 25
        viewModel.onAction(CalculatorAction.Parenthesis)
        viewModel.onAction(CalculatorAction.Number(2))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Add))
        viewModel.onAction(CalculatorAction.Number(3))
        viewModel.onAction(CalculatorAction.Parenthesis)
        assertEquals("(2+3)", viewModel.state.value.equation)

        viewModel.onAction(CalculatorAction.Parenthesis)
        viewModel.onAction(CalculatorAction.Number(4))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Add))
        viewModel.onAction(CalculatorAction.Number(1))
        viewModel.onAction(CalculatorAction.Parenthesis)
        assertEquals("(2+3)(4+1)", viewModel.state.value.equation)

        viewModel.onAction(CalculatorAction.Calculate)
        assertEquals("25", viewModel.state.value.equation)
    }

    @Test
    fun periodicDivisionResult_populatesExactFractionUnderResult() {
        viewModel.onAction(CalculatorAction.Number(1))
        viewModel.onAction(CalculatorAction.Operation(CalculatorOperation.Divide))
        viewModel.onAction(CalculatorAction.Number(3))
        assertEquals("1/3", viewModel.state.value.periodicFraction)

        viewModel.onAction(CalculatorAction.Calculate)
        assertEquals("0.3333333333", viewModel.state.value.equation)
        assertEquals("1/3", viewModel.state.value.periodicFraction)
    }
}
