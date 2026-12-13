package de.xletxzx.visuals;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** The camera Minecraft drew the world with this frame: world point -> exact screen point. */
public final class WorldView {
    private WorldView() {}

    private static final Matrix4f MAT = new Matrix4f();
    private static double cx, cy, cz;
    private static volatile boolean ready;
    private static boolean logged;

    public static void capture(Camera camera, Matrix4f view, Matrix4f projection) {
        capture(de.xletxzx.visuals.V.pos(camera), view, projection);
    }

    public static void capture(Vec3 p, Matrix4f view, Matrix4f projection) {
        if (p == null || view == null || projection == null) return;
        synchronized (MAT) {
            MAT.set(projection).mul(view);   // projection (with bobbing / hurt shake / real FOV) x camera rotation
            cx = p.x; cy = p.y; cz = p.z;
        }
        ready = true;
        if (!logged) { logged = true; System.out.println("[XLetxzX] world camera captured (kill effects stay on their spot)"); }
    }

    public static boolean ready() { return ready; }

    /** {x, y} in GUI pixels, or null when the point is behind the camera. */
    public static double[] toScreen(double x, double y, double z, int gw, int gh) {
        Vector4f v;
        synchronized (MAT) {
            v = new Vector4f((float) (x - cx), (float) (y - cy), (float) (z - cz), 1f);
            MAT.transform(v);
        }
        if (v.w <= 0.05f) return null;
        double nx = v.x / v.w, ny = v.y / v.w;
        return new double[]{(nx + 1) / 2.0 * gw, (1 - ny) / 2.0 * gh};
    }
}
