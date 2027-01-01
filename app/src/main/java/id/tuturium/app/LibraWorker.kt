package id.tuturium.app

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.*
import android.util.Log
import java.io.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

// One length per native event. Zero commits the request. EOF alone means the
// worker died or failed, even if it already sent a playable prefix.
internal class LibraPipe {
    private var bytes = ByteArray(0)

    private fun buffer(count: Int): ByteBuffer {
        if (count !in 1..(LibraNative.SAMPLE_RATE * 600)) throw IOException("Ukuran PCM Libra salah.")
        if (bytes.size < count * 4) bytes = ByteArray(count * 4)
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    }

    fun send(out: DataOutputStream, samples: FloatArray) {
        buffer(samples.size).asFloatBuffer().put(samples)
        out.writeInt(samples.size)
        out.write(bytes, 0, samples.size * 4)
    }

    fun receive(input: DataInputStream, accept: (FloatArray) -> Unit) {
        while (true) {
            val count = input.readInt()
            if (count == 0) return
            val data = buffer(count)
            input.readFully(bytes, 0, count * 4)
            accept(FloatArray(count).also { data.asFloatBuffer().get(it) })
        }
    }
}

// The main process owns playback and all files. Only the private worker loads JNI.
class LibraWorker : Service() {
    private val thread = HandlerThread("LibraInference")
    private lateinit var handler: Handler
    private var handle = 0L
    private var backend = ""
    private var threads = 0

    override fun onCreate() {
        super.onCreate()
        thread.start()
        handler = Handler(thread.looper) { message ->
            val data = message.data
            @Suppress("DEPRECATION")
            val fd = data.getParcelable<ParcelFileDescriptor>("output") ?: return@Handler true
            try {
                DataOutputStream(ParcelFileDescriptor.AutoCloseOutputStream(fd)).use { out ->
                    generate(data, out)
                    out.writeInt(0)
                }
            } catch (error: Exception) {
                Log.w("TuturiumLibra", "Sintesis terhenti", error)
                release()
            }
            true
        }
    }

    private fun generate(data: Bundle, out: DataOutputStream) {
        val selected = data.getString("backend")!!
        val count = data.getInt("threads")
        if (handle == 0L || selected != backend || count != threads) {
            release()
            backend = selected
            threads = count
            Log.i("TuturiumLibra", "backend=$backend threads=$threads")
            handle = LibraNative.create(data.getString("path")!!, threads, backend)
        }
        val text = data.getString("text")!!
        val voice = data.getString("voice")!!
        val style = data.getString("style")
        val pipe = LibraPipe()
        if (data.getBoolean("stream")) {
            LibraNative.stream(handle, text, voice, style) { samples ->
                pipe.send(out, samples)
                true
            }
        } else {
            pipe.send(out, LibraNative.synthesizeFloat(handle, text, voice, style))
        }
    }

    private fun release() {
        if (handle != 0L) LibraNative.destroy(handle)
        handle = 0L
    }

    override fun onBind(intent: Intent): IBinder = Messenger(handler).binder

    override fun onDestroy() {
        handler.post { release() }
        thread.quitSafely()
        super.onDestroy()
    }
}

// Called only from OfflineSynth's serial IO dispatcher. The system delivers
// connection callbacks on main, independently of the blocking PCM reader.
internal class LibraConnection(private val context: Context) : ServiceConnection, Closeable {
    private val ready = CompletableFuture<Messenger>()
    private var bound = false

    override fun onServiceConnected(name: ComponentName, service: IBinder) {
        ready.complete(Messenger(service))
    }

    override fun onServiceDisconnected(name: ComponentName) {
        ready.completeExceptionally(IOException("Proses Libra terhenti."))
    }

    override fun onBindingDied(name: ComponentName) = onServiceDisconnected(name)
    override fun onNullBinding(name: ComponentName) = onServiceDisconnected(name)

    private fun connect(): Messenger {
        if (!bound) {
            bound = context.bindService(Intent(context, LibraWorker::class.java), this, Context.BIND_AUTO_CREATE)
            if (!bound) throw IOException("Layanan Libra tidak tersedia.")
        }
        try {
            return ready.get(15, TimeUnit.SECONDS)
        } catch (error: ExecutionException) {
            throw IOException("Gagal memulai Libra.", error.cause)
        } catch (error: TimeoutException) {
            throw IOException("Libra tidak merespons.", error)
        }
    }

    fun generate(request: Bundle, accept: (FloatArray) -> Unit) {
        val worker = connect()
        val (reader, writer) = ParcelFileDescriptor.createPipe()
        DataInputStream(ParcelFileDescriptor.AutoCloseInputStream(reader)).use { input ->
            writer.use {
                request.putParcelable("output", writer)
                try {
                    worker.send(Message.obtain().apply { data = request })
                } catch (error: RemoteException) {
                    throw IOException("Proses Libra terhenti.", error)
                }
            }
            LibraPipe().receive(input, accept)
        }
    }

    override fun close() {
        if (bound) context.unbindService(this)
        bound = false
    }
}
