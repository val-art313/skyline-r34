package r34.core;

/** La fisica trabaja en metros del auto real; esto le muestra el mundo de bloques en esa medida. */
public final class ScaledGround implements CarPhysics.Ground {
    private static final double K = CarModel.SCALE; private final CarPhysics.Ground g;
    public ScaledGround(CarPhysics.Ground world) { g = world; }
    @Override public double height(double x, double z, double maxY) { return g.height(x * K, z * K, maxY * K) / K; }
    @Override public double grip(double x, double z) { return g.grip(x * K, z * K); }
    @Override public boolean solid(double x, double y, double z) { return g.solid(x * K, y * K, z * K); }
}
