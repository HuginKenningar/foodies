package foodies.data.sync

import foodies.domain.household.Wire
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.Socket

private const val MAX_FRAME_BYTES = 1 shl 20
private const val READ_TIMEOUT_MILLIS = 5_000

internal class SocketWire(socket: Socket) : Wire {
    private val input: DataInputStream
    private val output: DataOutputStream

    init {
        socket.soTimeout = READ_TIMEOUT_MILLIS
        input = DataInputStream(socket.getInputStream().buffered())
        output = DataOutputStream(socket.getOutputStream().buffered())
    }

    override fun send(frame: ByteArray) {
        output.writeInt(frame.size)
        output.write(frame)
        output.flush()
    }

    override fun receive(): ByteArray {
        val size = input.readInt()
        if (size !in 0..MAX_FRAME_BYTES) throw IOException("Frame of $size bytes")
        return ByteArray(size).also(input::readFully)
    }
}
