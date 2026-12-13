import java.lang.management.ManagementFactory;
import com.sun.management.ThreadMXBean;

// Loaded by the bootstrap loader. Only the client render thread enters these callbacks.
public class Sampler {
    static final ThreadMXBean bean = (ThreadMXBean)ManagementFactory.getThreadMXBean();
    static final java.lang.management.RuntimeMXBean vm = ManagementFactory.getRuntimeMXBean();
    static long start, cpu, allocated, compose, draw, drawCpu, drawBytes, frame, alloc;
    static long raster, copy, submit, bytes, oldR, oldC, oldS, oldB;
    public static void frame() {
        long now = System.nanoTime(), a = bean.getCurrentThreadAllocatedBytes();
        System.out.println("ROW " + vm.getUptime()+","+(now-frame)+","+(a-alloc)+","+draw+","+drawCpu+","+drawBytes+","+compose+","+
                (raster-oldR)+","+(copy-oldC)+","+(submit-oldS)+","+(bytes-oldB)+","+ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage());
        oldR=raster; oldC=copy; oldS=submit; oldB=bytes;
        draw=drawCpu=drawBytes=compose=0;
        frame=now; alloc=a;
    }
    public static void beginHud() {
        allocated=bean.getCurrentThreadAllocatedBytes();
        cpu=bean.getCurrentThreadCpuTime();
        start=System.nanoTime();
    }
    public static void endHud(long r,long c,long s,long b) {
        draw=System.nanoTime()-start;
        drawCpu=bean.getCurrentThreadCpuTime()-cpu;
        drawBytes=bean.getCurrentThreadAllocatedBytes()-allocated;
        raster=r; copy=c; submit=s; bytes=b;
    }
    public static void composed(long ns) { compose=ns; }
}
