#!/bin/bash
#

#export JAVA_HOME=/opt/jdk-17.0.12
#export PATH=$JAVA_HOME/bin:$PATH
#java --version  --scan --info
./gradlew build  --stacktrace 

#apksigner sign --ks ~/KeyStore.jks --ks-pass pass:pass123 app/build/outputs/apk/release/app-release-unsigned.apk

#adb install app/build/outputs/apk/release/app-release-unsigned.apk

