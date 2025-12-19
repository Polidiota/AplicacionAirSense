// BluetoothService.kt

package com.example.aplicacinairsense

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.mutableStateOf
import java.io.IOException
import java.io.InputStream
import java.util.UUID

val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

const val HC05_ADDRESS = "D6:DE:59:9A:EF:C0"

object BluetoothData {
    val connectionState = mutableStateOf("Desconectado")
    val latestData = mutableStateOf("")
}

class BluetoothService(private val bluetoothAdapter: BluetoothAdapter) {

    private var connectThread: ConnectThread? = null
    private var connectedThread: ConnectedThread? = null

    fun connect(deviceAddress: String) {
        val device: BluetoothDevice? = bluetoothAdapter.getRemoteDevice(deviceAddress)
        if (device == null) {
            BluetoothData.connectionState.value = "Error: Dispositivo no encontrado."
            return
        }
        connectThread = ConnectThread(device)
        connectThread?.start()
    }

    fun cancel() {
        connectThread?.cancel()
        connectedThread?.cancel()
        BluetoothData.connectionState.value = "Desconectado"
        BluetoothData.latestData.value = ""
    }

    private inner class ConnectThread(device: BluetoothDevice) : Thread() {
        private val mmSocket: BluetoothSocket? by lazy(LazyThreadSafetyMode.NONE) {
            device.createRfcommSocketToServiceRecord(MY_UUID)
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
        override fun run() {
            bluetoothAdapter.cancelDiscovery()
            try {
                BluetoothData.connectionState.value = "Conectando..."
                mmSocket?.connect()
                Log.d("BT_SERVICE", "Conexión exitosa al HC-05")
                manageConnectedSocket(mmSocket!!)
            } catch (e: IOException) {
                BluetoothData.connectionState.value = "Falló la conexión: ${e.message}"
                try {
                    mmSocket?.close()
                } catch (closeException: IOException) {
                    Log.e("BT_SERVICE", "No se pudo cerrar el socket: ${closeException.message}")
                }
            }
        }

        fun cancel() {
            try {
                mmSocket?.close()
            } catch (e: IOException) {
                Log.e("BT_SERVICE", "Error al cerrar el socket de conexión: ${e.message}")
            }
        }
    }

    private fun manageConnectedSocket(socket: BluetoothSocket) {
        connectedThread = ConnectedThread(socket)
        connectedThread?.start()
        BluetoothData.connectionState.value = "Conectado. Esperando medición."
    }

    private inner class ConnectedThread(private val mmSocket: BluetoothSocket) : Thread() {
        private val mmInStream: InputStream = mmSocket.inputStream

        override fun run() {
            val buffer = ByteArray(1024)
            var bytes: Int
            val lineBuffer = StringBuilder()

            while (true) {
                try {
                    bytes = mmInStream.read(buffer)
                    val readString = String(buffer, 0, bytes)
                    lineBuffer.append(readString)

                    val newLineIndex = lineBuffer.indexOf('\n')
                    if (newLineIndex != -1) {
                        val completeLine = lineBuffer.substring(0, newLineIndex).trim()

                        if (completeLine.contains("MQ_VAL=") && completeLine.contains("DUST_VAL=")) {
                            Log.i("BT_SERVICE", "Dato Recibido: $completeLine")
                            BluetoothData.latestData.value = completeLine
                            BluetoothData.connectionState.value = "Datos Recibidos"
                        }

                        lineBuffer.delete(0, newLineIndex + 1)
                    }

                } catch (e: IOException) {
                    Log.e("BT_SERVICE", "Conexión de lectura perdida: ${e.message}")
                    BluetoothData.connectionState.value = "Desconectado"
                    break
                }
            }
        }

        fun cancel() {
            try {
                mmSocket.close()
            } catch (e: IOException) {
                Log.e("BT_SERVICE", "Error al cerrar el socket conectado: ${e.message}")
            }
        }
    }
}