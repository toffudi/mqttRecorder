package com.denicks21.mqttrecorder.record

import java.io.File

interface RecorderInterface {
    fun start(outputFile: File)
    fun stop()
}