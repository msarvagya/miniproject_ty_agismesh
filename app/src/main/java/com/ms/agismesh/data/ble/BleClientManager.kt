package com.ms.agismesh.data.ble

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context

import android.os.ParcelUuid
import android.util.Log
import java.util.LinkedList
import java.util.Queue
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@SuppressLint("MissingPermission")
class BleClientManager(private val context: Context) {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    private val scanner = bluetoothAdapter.bluetoothLeScanner

    private var activeGatt: BluetoothGatt? = null

    // The transmission queue
    private val chunkQueue: Queue<ByteArray> = LinkedList()
    private val _transmissionStatus = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    val transmissionStatus: SharedFlow<Boolean> = _transmissionStatus.asSharedFlow()

    fun scanAndTransmit(payload: ByteArray) {
        if (scanner == null) return

        // 1. Slice the payload into 20-byte chunks
        chunkQueue.clear()
        var offset = 0
        while (offset < payload.size) {
            val length = Math.min(BleConstants.CHUNK_SIZE, payload.size - offset)
            val chunk = ByteArray(length)
            System.arraycopy(payload, offset, chunk, 0, length)
            chunkQueue.offer(chunk)
            offset += length
        }

        // 2. Append the End-of-Message delimiter
        chunkQueue.offer(BleConstants.EOM_DELIMITER)

        // 3. Initiate connection
        val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid(BleConstants.MESH_SERVICE_UUID)).build()
        val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
        scanner.startScan(listOf(filter), settings, scanCallback)
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            scanner?.stopScan(this)
            activeGatt = result.device.connectGatt(context, false, gattClientCallback)
        }
    }

    private val gattClientCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                activeGatt?.close()
                activeGatt = null
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                sendNextChunk(gatt)
            }
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                sendNextChunk(gatt) // Transmission confirmed, send the next piece
            } else {
                Log.e("BleClient", "Write failed. Aborting sequence.")
                _transmissionStatus.tryEmit(false)
                gatt.disconnect()
            }
        }
    }

    private fun sendNextChunk(gatt: BluetoothGatt) {
        val service = gatt.getService(BleConstants.MESH_SERVICE_UUID)
        val characteristic = service?.getCharacteristic(BleConstants.MESSAGE_CHAR_UUID) ?: return

        if (chunkQueue.isNotEmpty()) {
            val chunk = chunkQueue.poll()
            if (chunk != null) {
                gatt.writeCharacteristic(characteristic, chunk, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
            }
        } else {
            // Queue empty, transmission complete.
            Log.d("BleClient", "All chunks transmitted.")
            _transmissionStatus.tryEmit(true)
            gatt.disconnect()
        }
    }
}