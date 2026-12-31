package com.example

import com.example.util.BluetoothDialBridge
import com.example.util.QrCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothAndQrTest {

    @Test
    fun qrCodeGenerator_buildsCleanTelUri() {
        assertEquals("tel:+351912345678", QrCodeGenerator.buildTelUri(" +351 912-345 678 "))
        assertEquals("tel:112", QrCodeGenerator.buildTelUri("112"))
        assertEquals("", QrCodeGenerator.buildTelUri("   abc  "))
    }

    @Test
    fun qrCodeGenerator_producesValidMatrixForTelUri() {
        val matrix = QrCodeGenerator.generateMatrix("tel:+351912345678", sizePx = 128)
        assertNotNull(matrix)
        assertEquals(128, matrix!!.width)
        assertEquals(128, matrix.height)

        var darkModules = 0
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix[x, y]) darkModules++
            }
        }
        assertTrue("Expected non-empty QR modules", darkModules > 100)
    }

    @Test
    fun bluetoothDialBridge_encodesAndParsesPayloadSafely() {
        val encoded = BluetoothDialBridge.encodeDialPayload("+351 912 345 678", "Mãe | João\nExtra")
        assertNotNull(encoded)
        val parsed = BluetoothDialBridge.parseDialPayload(encoded!!)
        assertNotNull(parsed)
        assertEquals("+351912345678", parsed!!.number)
        assertEquals("Mãe   João Extra", parsed.label)
    }

    @Test
    fun bluetoothDialBridge_rejectsInvalidOrEmptyPayloads() {
        assertNull(BluetoothDialBridge.encodeDialPayload("   ", "Sem numero"))
        assertNull(BluetoothDialBridge.parseDialPayload("HELLO:123"))
        assertNull(BluetoothDialBridge.parseDialPayload("DIAL:|Nome"))
    }
}
