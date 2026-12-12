package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObdMode01Test {
    @Test fun `decodes standardized signals from compact ELM responses`() {
        assertEquals(1726.0, ObdMode01.decode(0x0C, "SEARCHING...\n410C1AF8"))
        assertEquals(83.0, ObdMode01.decode(0x05, "41 05 7B"))
        assertEquals(90.0, ObdMode01.decode(0x5C, "415C82"))
        assertEquals(13.8, ObdMode01.decode(0x42, "414235E8"))
        assertEquals(120.0, ObdMode01.decode(0x0B, "410B78"))
        assertEquals(101.0, ObdMode01.decode(0x33, "413365"))
    }

    @Test fun `does not turn absence or errors into zero`() {
        assertEquals(Mode01Response.NoData, ObdMode01.parse(0x5C, 1, "NO DATA"))
        assertEquals(Mode01Response.AdapterError, ObdMode01.parse(0x5C, 1, "UNABLE TO CONNECT"))
        assertEquals(Mode01Response.Invalid, ObdMode01.parse(0x0C, 2, "410C1A"))
        assertNull(ObdMode01.decode(0x0C, "NO DATA"))
        assertNull(ObdMode01.decode(0x0C, "410C1A"))
        assertNull(ObdMode01.decode(0x0C, "410D1AF8"))
    }

    @Test fun `decodes speed fuel level and ambient temperature including zero`() {
        assertEquals(0.0, ObdMode01.decode(0x0D, "410D00"))
        assertEquals(255.0, ObdMode01.decode(0x0D, "410DFF"))
        assertEquals(0.0, ObdMode01.decode(0x2F, "412F00"))
        assertEquals(100.0, ObdMode01.decode(0x2F, "412FFF"))
        assertEquals(-40.0, ObdMode01.decode(0x46, "414600"))
        assertEquals(215.0, ObdMode01.decode(0x46, "4146FF"))
    }

    @Test fun `new one byte PIDs reject partial frames and preserve NO DATA`() {
        for (pid in listOf(0x0D, 0x2F, 0x46)) {
            val prefix = "41" + pid.toString(16).uppercase().padStart(2, '0')
            assertEquals(Mode01Response.Invalid, ObdMode01.parse(pid, 1, prefix))
            assertNull(ObdMode01.decode(pid, prefix))
            assertEquals(Mode01Response.NoData, ObdMode01.parse(pid, 1, "NO DATA"))
            assertNull(ObdMode01.decode(pid, "NO DATA"))
        }
    }

    @Test fun `rejects conflicting ECU frames instead of picking one silently`() {
        assertEquals(Mode01Response.Invalid, ObdMode01.parse(0x0C, 2, "410C1AF8\n410C1AF9"))
        assertEquals(Mode01Response.Data(listOf(0x1A, 0xF8)), ObdMode01.parse(0x0C, 2, "410C1AF8\n410C1AF8"))
    }

    @Test fun `rejects contradictory absence and data for samples and discovery`() {
        assertNull(ObdMode01.decode(0x0D, "NO DATA\r\n410D00"))
        assertNull(ObdMode01.supportedPids(0, "410000000000\nNO DATA"))
    }

    @Test fun `support bitmap maps bits in PID order`() {
        assertEquals(setOf(1, 8, 32), ObdMode01.supportedPids(0, "410081000001"))
        assertNull(ObdMode01.supportedPids(0x20, "NO DATA"))
    }
}
