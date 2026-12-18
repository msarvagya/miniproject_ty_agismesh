package com.ms.agismesh.data.ble

import java.util.UUID

object BleConstants {
    val MESH_SERVICE_UUID: UUID = UUID.fromString("0000180F-0000-1000-8000-00805f9b34fb")
    val HANDSHAKE_CHAR_UUID: UUID = UUID.fromString("00002A19-0000-1000-8000-00805f9b34fb")
    val MESSAGE_CHAR_UUID: UUID = UUID.fromString("00002A20-0000-1000-8000-00805f9b34fb")

    // Standard BLE MTU payload size
    const val CHUNK_SIZE = 20

    // A unique byte sequence indicating the payload is complete
    val EOM_DELIMITER = byteArrayOf(0x00, 0xFF.toByte(), 0x00, 0xFF.toByte())
}