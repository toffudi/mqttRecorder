package com.denicks21.mqttrecorder.mqtt

import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.net.HttpURLConnection
import java.net.URL

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.MultipartBody
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull

//import com.github.kittinunf.fuel.Fuel
//import com.github.kittinunf.fuel.core.FileDataPart


//#ref: https://medium.com/@Tarek360/upload-file-via-multipart-post-method-in-kotlin-d43d3f025670
class UplMultipart {

    class MOutStream:OutputStream {

        private val string = StringBuilder()

        private val ostream:OutputStream

        constructor(stream:OutputStream){
            ostream = stream
        }

        override fun write(p0: Int) {
            //log content
            this.string.append(p0 as Char)
            ostream.write(p0)
        }

        override fun toString(): String {
            return this.string.toString()
        }

    }

    /*
    public fun fuelUpload(listener:OnFileUploadedListener,
                          url:String,
                          filePath:String,
                          fileName:String){
        try {
            Fuel.upload(url)
                .add(
                    FileDataPart(File(filePath), name = "file", filename = fileName)
                )
                .response { result ->

                    result.fold(

                        success = {
                            listener.onFileUploadingSuccess("ok")
                        },

                        failure = {
                            listener.onFileUploadingFailed(22)
                        }
                    )

                }
        } catch (e:Exception){
            e.printStackTrace()
        }

    }
*/


    private val LINE_FEED = "\r\n"
    private val maxBufferSize = 4096
    private val charset = "UTF-8"


    // creates a unique boundary based on time stamp
    private val boundary: String = "===" + System.currentTimeMillis() + "==="
    private var httpConnection: HttpURLConnection
    private var outputStream: OutputStream
    private var writer: PrintWriter

    private var purl:URL? = null

    /**
     * This constructor initializes a new HTTP POST request with content type
     * is set to multipart/form-data
     * @param url
     * *
     * @throws IOException
     */
    @Throws(IOException::class)
    constructor(url: URL) {
        //purl = url
        var h:HttpURLConnection? = null
        //try {
        httpConnection = url.openConnection() as HttpURLConnection
        //} catch (e:Exception){
        //    e.printStackTrace()
        //}
        //h = httpConnection!!
        //try {

        httpConnection.setRequestProperty("Accept-Charset", "UTF-8")
        httpConnection.setRequestProperty("Connection", "keep-alive")
        httpConnection.setRequestProperty("Cache-Control", "no-cache")
        httpConnection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary)
        httpConnection.setChunkedStreamingMode(maxBufferSize)
        httpConnection.doInput = true
        httpConnection.doOutput = true    // indicates POST method
        httpConnection.useCaches = false
        //} catch (e:Exception){
        //    e.printStackTrace()
        //}
        //try {
        //outputStream = MOutStream(h.outputStream)
        outputStream = httpConnection.outputStream
        //httpConnection.outputStream = outputStream
        //} catch (e:Exception){
        //    e.printStackTrace()
        //}
        //try {
        writer = PrintWriter(OutputStreamWriter(outputStream, charset), true)
        //} catch (e:Exception){
        //    e.printStackTrace()
       // }


    }




    fun uploadFileWithOkHttp(file: File, url: String) {
        val client = OkHttpClient()

        val requestBody = RequestBody.create(
            "application/octet-stream".toMediaTypeOrNull(), //MediaType.parse("application/octet-stream"),
            file
        )

        val multipartBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", file.name, requestBody)
            .addFormDataPart("description", "Opis pliku")
            .build()

        val request = Request.Builder()
            .url(url)
            .post(multipartBody)
            .build()

        client.newCall(request).execute()
    }


    /**
     * Adds a form field to the request
     * @param name  field name
     * *
     * @param value field value
     */
    fun addFormField(name: String, value: String) {

        writer.append("--").append(boundary).append(LINE_FEED)
        writer.append("Content-Disposition: form-data; name=\"").append(name).append("\"")
            .append(LINE_FEED)
        writer.append(LINE_FEED)
        writer.append(value).append(LINE_FEED)
        writer.flush()


    }

    /**
     * Adds a upload file section to the request
     * @param fieldName  - name attribute in <input type="file" name="..."></input>
     * *
     * @param uploadFile - a File to be uploaded
     * *
     * @throws IOException
     */

    private var fileName:String? = null
    fun addFilePart(fieldName: String, uploadStream: InputStream, fileName: String, fileType: String) {
        this.fileName=fileName
        writer.append("--").append(boundary).append(LINE_FEED)
        writer.append("Content-Disposition: form-data; name=\"").append(fieldName)
            .append("\"; filename=\"").append(fileName).append("\"").append(LINE_FEED)
        writer.append("Content-Type: ").append(fileType).append(LINE_FEED)
        writer.append(LINE_FEED)
        writer.flush()

        val inputStream = uploadStream //
        inputStream.copyTo(outputStream, maxBufferSize)

        outputStream?.flush()
        inputStream.close()
        writer.append(LINE_FEED)
        writer.flush()
    }

    @Throws(IOException::class)
    fun addFilePart(fieldName: String, uploadFile: File, fileName: String, fileType: String) {
        return addFilePart(fieldName,FileInputStream(uploadFile), fileName, fileType)
    }

    /**
     * Adds a header field to the request.
     * @param name  - name of the header field
     * *
     * @param value - value of the header field
     */
    fun addHeaderField(name: String, value: String) {

        writer.append(name + ": " + value).append(LINE_FEED)
        writer.flush()


    }

    private fun executeCommandLine(comd: Array<String>) {
        val process = Runtime.getRuntime().exec(comd)
        //val processHandler: ProcessHandler = OSProcessHandler(process, "clear", Charset.forName("UTF-8"))
        //consoleView.attachToProcess(processHandler)
        //processHandler.startNotify()
    }

    fun curl(){
        var cmd = arrayOf(
            "curl",
            "-F",
            "file=@"+filePath+"/"+fileName,
            "http://mbr.lan:5000/formdata"
        )
        this.executeCommandLine(cmd)
        //curl -F file=@Record_1767435706742.mp4 http://localhost:5000/formdata
    }

    /**
     * Upload the file and receive a response from the server.
     * @param onFileUploadedListener
     * *
     * @throws IOException
     */
    @Throws(IOException::class)
    fun upload(onFileUploadedListener: OnFileUploadedListener?) {
        writer.append("--").append(boundary).append("--")
            .append(LINE_FEED).flush()
        writer.close()

        try {
            // checks server's status code first
            val status = httpConnection.responseCode
            if (status == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(httpConnection.inputStream))
                val response = reader.use(BufferedReader::readText)
                onFileUploadedListener?.onFileUploadingSuccess(response)
            } else {
                onFileUploadedListener?.onFileUploadingFailed(status)
            }
        } catch (e: IOException) {
            e.printStackTrace()
            onFileUploadedListener?.onFileUploadingFailed(-1)
        } finally {
            httpConnection.disconnect()
        }
    }

    private var filePath:String?=null;
    fun setFilePath(filePath:String){
       this.filePath =filePath
    }
    interface OnFileUploadedListener {
        fun onFileUploadingSuccess(response: String)

        fun onFileUploadingFailed(responseCode: Int)
    }

}