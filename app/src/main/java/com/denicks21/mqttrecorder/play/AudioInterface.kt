package com.denicks21.mqttrecorder.play

import java.io.File

interface AudioInterface {
    fun playFile(file: File)
    fun stop()
}