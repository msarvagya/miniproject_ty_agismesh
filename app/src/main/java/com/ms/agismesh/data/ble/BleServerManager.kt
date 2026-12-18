package com.ms.agismesh.data.ble

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.os.ParcelUuid
import android.util.Log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@SuppressLint("MissingPermission") // Handled by BlePermissionManager prior to invocation
class BleServerManager(private val context: Context) {

    private val payloadBuffer = mutableMapOf<String, ByteArray>()
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    private var gattServer: BluetoothGattServer? = null

    // Emits raw byte arrays received from clients up to the Repository layer
    private val _incomingPayloads = MutableSharedFlow<ByteArray>(extraBufferCapacity = 10)
    val incomingPayloads: SharedFlow<ByteArray> = _incomingPayloads.asSharedFlow()

    fun startServer() {
        if (bluetoothAdapter?.isMultipleAdvertisementSupported != true) {
            Log.e("BleServer", "Hardware does not support peripheral mode.")
            return
        }

        gattServer = bluetoothManager.openGattServer(context, gattServerCallback)
        setupGattServices()
        startAdvertising()
    }

    private fun setupGattServices() {
        val service = BluetoothGattService(
            BleConstants.MESH_SERVICE_UUID,
            BluetoothGattService.SERVICE_TYPE_PRIMARY
        )

        val messageCharacteristic = BluetoothGattCharacteristic(
            BleConstants.MESSAGE_CHAR_UUID,
            BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE,
            BluetoothGattCharacteristic.PERMISSION_WRITE
        )

        service.addCharacteristic(messageCharacteristic)
        gattServer?.addService(service)
    }

    private fun startAdvertising() {
        val advertiser = bluetoothAdapter.bluetoothLeAdvertiser

        // Optimize for BLE 5.0 hardware if available
        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .setConnectable(true)
            .build()

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false) // Saves critical bytes in the 31-byte payload limit
            .addServiceUuid(ParcelUuid(BleConstants.MESH_SERVICE_UUID))
            .build()

        advertiser?.startAdvertising(settings, data, advertiseCallback)
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
            Log.d("BleServer", "Advertising started successfully")
        }
        override fun onStartFailure(errorCode: Int) {
            Log.e("BleServer", "Advertising failed with code: $errorCode")
        }
    }

    private val gattServerCallback = object : BluetoothGattServerCallback() {
        override fun onConnectionStateChange(device: BluetoothDevice, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                // Request BLE 5.0 LE Coded PHY for extended range
                gattServer?.readPhy(device)
            }
        }

        override fun onPhyRead(device: BluetoothDevice, txPhy: Int, rxPhy: Int, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                // Negotiate Coded PHY if Central supports it
                gattServer?.setPreferredPhy(
                    device,
                    BluetoothDevice.PHY_LE_CODED_MASK,
                    BluetoothDevice.PHY_LE_CODED_MASK,
                    BluetoothDevice.PHY_OPTION_S8
                )
            }
        }

        override fun onCharacteristicWriteRequest(
            device: BluetoothDevice,
            requestId: Int,
            characteristic: BluetoothGattCharacteristic,
            preparedWrite: Boolean,
            responseNeeded: Boolean,
            offset: Int,
            value: ByteArray
        ) {
                if (characteristic.uuid == BleConstants.MESSAGE_CHAR_UUID) {
                    val deviceAddress = device.address

                    // Check for End-of-Message delimiter
                    if (value.contentEquals(BleConstants.EOM_DELIMITER)) {
                        val completePayload = payloadBuffer[deviceAddress]
                        if (completePayload != null) {
                            // Route complete assembled payload to domain layer
                            _incomingPayloads.tryEmit(completePayload)
                            payloadBuffer.remove(deviceAddress)
                        }
                    } else {
                        // Append chunk to the device's buffer
                        val existingBuffer = payloadBuffer[deviceAddress] ?: ByteArray(0)
                        payloadBuffer[deviceAddress] = existingBuffer + value
                    }

                    // Mandatory acknowledgment to trigger the Client's next chunk
                    if (responseNeeded) {
                        gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
                    }
                }
            }
    }

    fun stopServer() {
        bluetoothAdapter.bluetoothLeAdvertiser?.stopAdvertising(advertiseCallback)
        gattServer?.close()
        gattServer = null
    }


}