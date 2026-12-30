package org.example;
import org.example.EthernetParser;
import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.nio.ByteOrder;
import static java.lang.foreign.ValueLayout.*;
public class LinuxRawSocket {
    private static final int AF_PACKET = 17;
    private static final int SOCK_RAW = 3;
    private static final int ETH_P_ALL = 0x0003;
    private static final int BUFFER_SIZE = 65536;
    private static final Linker LINKER = Linker.nativeLinker();
    private static final SymbolLookup LIBC = LINKER.defaultLookup();

    private static MethodHandle function( //MethodHandle=
            String name, FunctionDescriptor descriptor) {

        return LINKER.downcallHandle(
                LIBC.find(name).orElseThrow(), descriptor
        );
    }

    private static final MethodHandle SOCKET = function(
            "socket",
            FunctionDescriptor.of(
                    JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT)
    );

    private static final MethodHandle BIND = function(
            "bind",
            FunctionDescriptor.of(
                    JAVA_INT, JAVA_INT, ADDRESS, JAVA_INT)
    );

    private static final MethodHandle RECV = function(
            "recv",
            FunctionDescriptor.of(
                    JAVA_LONG, JAVA_INT, ADDRESS,
                    JAVA_LONG, JAVA_INT)
    );

    private static final MethodHandle CLOSE = function(
            "close",
            FunctionDescriptor.of(JAVA_INT, JAVA_INT)
    );

    private static final MethodHandle IF_NAMETOINDEX = function(
            "if_nametoindex",
            FunctionDescriptor.of(JAVA_INT, ADDRESS)
    );

    private static int htons(int value) {
        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            return Short.toUnsignedInt(
                    Short.reverseBytes((short) value)
            );
        }
        return value;
    }

    public static void capture(String interfaceName, int count)
            throws Throwable {

        // Create native memory scope
        try (Arena arena = Arena.ofConfined()) {//выделение области памяти

            MemorySegment name = arena.allocateFrom(interfaceName);

            int interfaceIndex =
                    (int) IF_NAMETOINDEX.invokeExact(name);

            if (interfaceIndex == 0) {
                throw new IllegalStateException(
                        "Interface not found: " + interfaceName
                );
            }

            int protocol = htons(ETH_P_ALL);

            int fd = (int) SOCKET.invokeExact(
                    AF_PACKET, SOCK_RAW, protocol
            );

            if (fd < 0) {
                throw new IllegalStateException(
                        "socket() failed. CAP_NET_RAW required."
                );
            }

            try {
                // Linux sockaddr_ll structure
                MemorySegment addr = arena.allocate(20, 4);
                addr.fill((byte) 0);

                addr.set(JAVA_SHORT, 0, (short) AF_PACKET);
                addr.set(JAVA_SHORT, 2, (short) protocol);
                addr.set(JAVA_INT, 4, interfaceIndex);

                int result = (int) BIND.invokeExact(fd, addr, 20);

                if (result != 0) {
                    throw new IllegalStateException(
                            "bind() failed: " + interfaceName
                    );
                }

                MemorySegment buffer = arena.allocate(BUFFER_SIZE);

                System.out.println("Capture started: " + interfaceName);

                for (int i = 0; i < count; i++) {

                    long size = (long) RECV.invokeExact(
                            fd, buffer, (long) BUFFER_SIZE, 0
                    );

                    if (size < 0) {
                        throw new IllegalStateException(
                                "recv() failed"
                        );
                    }

                    if (size == 0) {
                        continue;
                    }

                    byte[] frame = buffer
                            .asSlice(0, size)
                            .toArray(JAVA_BYTE);

                    EthernetParser.parse(frame);
                }

            } finally {
                int closeResult = (int) CLOSE.invokeExact(fd);
            }
        }
    }
}