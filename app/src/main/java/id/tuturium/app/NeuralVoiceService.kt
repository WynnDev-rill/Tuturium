package id.tuturium.app

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.os.ParcelFileDescriptor
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

// A vendor driver can abort the process. Keep native NNAPI and its runtime outside playback.
class NeuralVoiceService : Service() {
    private var engine: SupertonicOrt? = null
    private val endpoint = object : Binder() {
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            if (code != FIRST_CALL_TRANSACTION || reply == null) return super.onTransact(code, data, reply, flags)
            val text = requireNotNull(data.readString())
            val speaker = data.readInt()
            val steps = data.readInt()
            val mobile = data.readInt() != 0
            val descriptor = ParcelFileDescriptor.CREATOR.createFromParcel(data)
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(descriptor).use { output ->
                    val samples = synthesize(text, speaker, steps, mobile)
                    val bytes = ByteBuffer.allocate(samples.size * 4).order(ByteOrder.LITTLE_ENDIAN)
                    bytes.asFloatBuffer().put(samples)
                    output.write(bytes.array())
                }
                reply.writeNoException()
            } catch (failure: Exception) {
                reply.writeException(IllegalStateException(failure.javaClass.simpleName))
            }
            return true
        }
    }

    @Synchronized
    private fun synthesize(text: String, speaker: Int, steps: Int, mobile: Boolean): FloatArray {
        val model = OfflineCatalog.models.single()
        val dir = OfflineModelStore.directory(this, model)
        val vector = if (mobile) checkNotNull(OfflineModelStore.acceleratedVector(this, model))
            else File(dir, "vector_estimator.int8.onnx")
        val session = engine ?: SupertonicOrt(dir, vector, File(cacheDir, "supertonic-profile"),
            synthesisThreadCount(Runtime.getRuntime().availableProcessors()), true).also { engine = it }
        return session.generate(text, speaker, steps)
    }

    override fun onBind(intent: Intent): IBinder = endpoint

    @Synchronized
    override fun onDestroy() {
        engine?.close()
        engine = null
        super.onDestroy()
    }
}

internal class NeuralVoiceClient(private val context: Context, private val mobile: Boolean) : ServiceConnection {
    private val connected = CountDownLatch(1)
    @Volatile private var remote: IBinder? = null

    init {
        check(context.bindService(Intent(context, NeuralVoiceService::class.java), this, Context.BIND_AUTO_CREATE))
    }

    override fun onServiceConnected(name: ComponentName, service: IBinder) {
        remote = service
        connected.countDown()
    }

    override fun onServiceDisconnected(name: ComponentName) {
        remote = null
        connected.countDown()
    }

    fun close() = context.unbindService(this)

    fun generate(text: String, speaker: Int, steps: Int): FloatArray {
        check(connected.await(10, TimeUnit.SECONDS))
        val service = checkNotNull(remote)
        // Binder carries just a descriptor, even for clips larger than the IPC transaction limit.
        val file = File.createTempFile("supertonic-", ".pcm", context.cacheDir)
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeString(text)
            data.writeInt(speaker)
            data.writeInt(steps)
            data.writeInt(if (mobile) 1 else 0)
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_WRITE_ONLY).use {
                it.writeToParcel(data, 0)
                check(service.transact(IBinder.FIRST_CALL_TRANSACTION, data, reply, 0))
                reply.readException()
            }
            check(file.length() in 4..(90L * 44100 * 4))
            val values = ByteBuffer.wrap(file.readBytes()).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
            return FloatArray(values.remaining()).also { values.get(it) }
        } finally {
            data.recycle()
            reply.recycle()
            file.delete()
        }
    }
}
