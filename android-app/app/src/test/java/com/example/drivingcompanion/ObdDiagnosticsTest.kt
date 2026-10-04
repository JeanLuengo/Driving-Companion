package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Test

class ObdDiagnosticsTest {
    @Test fun monitorUsesMode01BitFields() {
        assertEquals(DiagnosticValue.Available(ObdMonitorStatus(true, 1)), ObdDiagnostics.parseMonitor("410181076504"))
        assertEquals(DiagnosticValue.Available(ObdMonitorStatus(false, 0)), ObdDiagnostics.parseMonitor("41010007A100"))
    }

    @Test fun decodesLegacyAndCanAndDeduplicates() {
        assertEquals(DiagnosticValue.Available(listOf("P0133")), ObdDiagnostics.parseConfirmedCodes("A1", "43013300000000"))
        assertEquals(DiagnosticValue.Available(listOf("P0133")), ObdDiagnostics.parseConfirmedCodes("A6", "43010133"))
        assertEquals(DiagnosticValue.Available(emptyList<String>()), ObdDiagnostics.parseConfirmedCodes("A6", "4300"))
        assertEquals(DiagnosticValue.Available(listOf("P0133", "C1234", "B2345", "U3456")),
            ObdDiagnostics.parseConfirmedCodes("A6", "430401335234A345F456"))
    }

    @Test fun rejectsNoDataContradictionsAndMalformedPayloads() {
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.NO_SAMPLE), ObdDiagnostics.parseConfirmedCodes("A6", "NO DATA"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.UNSUPPORTED), ObdDiagnostics.parseConfirmedCodes("A?", "4300"))
        for (bad in listOf("43", "43020133", "4301GG33", "4302000001", "430100")) {
            assertEquals(bad, DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", bad))
        }
        assertEquals(DiagnosticValue.Available(listOf("P0100")), ObdDiagnostics.parseConfirmedCodes("A1", "430100"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "1004430133"))
    }

    @Test fun acceptsIsoTpSingleAndSequentialMultiFrame() {
        assertEquals(DiagnosticValue.Available(listOf("P0133")), ObdDiagnostics.parseConfirmedCodes("A6", "0443010133000000"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "03430133"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "100443013300"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "100443013302"))
    }

    @Test fun protocolMustMatchEntireSupportedToken() {
        for (protocol in listOf("junkA6", "A6junk", "16", "A0", "A10", "A?") ) {
            assertEquals(protocol, DiagnosticValue.Unavailable(ReadingUnavailableReason.UNSUPPORTED),
                ObdDiagnostics.parseConfirmedCodes(protocol, "4300"))
        }
    }

    @Test fun validatesCanCountAndOnlyAllowsZeroPaddingAfterCountedCodes() {
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "430201330000"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "430200000133"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "4301013301"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseConfirmedCodes("A6", "4300GG"))
        assertEquals(DiagnosticValue.Available(listOf("P0133")), ObdDiagnostics.parseConfirmedCodes("A6", "430101330000"))
    }

    @Test fun assemblesMultilineIsoTpFramesAndRejectsBrokenSequencesAndExtraData() {
        val valid = "1012430801335234\n21A345F456012302\n2234015602780000"
        val parsed = ObdDiagnostics.parseConfirmedCodes("A6", valid)
        assertEquals(true, parsed is DiagnosticValue.Available && parsed.value.size == 8)
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID),
            ObdDiagnostics.parseConfirmedCodes("A6", "1012430801335234\n22A345F456012302\n2334015602780000"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID),
            ObdDiagnostics.parseConfirmedCodes("A6", "1012430801335234\n21A345F456012302"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID),
            ObdDiagnostics.parseConfirmedCodes("A6", "1012430801335234\n21A345F456012302\n2234015602780000\n2300"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID),
            ObdDiagnostics.parseConfirmedCodes("A6", "0443010133\n0443015234"))
    }

    @Test fun aggregatesCompleteEcuResponsesAndDeduplicatesCodes() {
        assertEquals(DiagnosticValue.Available(listOf("P0133", "C1234")),
            ObdDiagnostics.parseConfirmedCodes("A6", "43010133\n43015234\n43010133"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID),
            ObdDiagnostics.parseConfirmedCodes("A6", "43010133\nNO DATA"))
    }

    @Test fun enforcesResponseLimitAndDistinguishesEmptyFromNoData() {
        assertEquals(DiagnosticValue.Available(emptyList<String>()), ObdDiagnostics.parseConfirmedCodes("A6", "4300"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.NO_SAMPLE), ObdDiagnostics.parseConfirmedCodes("A6", "NO DATA"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID),
            ObdDiagnostics.parseConfirmedCodes("A6", "4300" + " ".repeat(4094)))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.ERROR),
            ObdDiagnostics.parseConfirmedCodes("A6", "4300\nERROR"))
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.INVALID), ObdDiagnostics.parseMonitor("41010007A100" + " ".repeat(4090)))
    }
}
