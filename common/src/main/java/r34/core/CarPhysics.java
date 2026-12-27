package r34.core;

/**
 * Dinamica de los autos. No depende de Minecraft: la usan igual Fabric, NeoForge y Forge.
 * Unidades SI. Ejes locales: +Z adelante, +X izquierda (igual que el modelo), +Y arriba.
 */
public final class CarPhysics {
    /** Altura del piso (m) en (x,z) mirando hacia abajo desde maxY; -Infinity si no hay. */
    public interface Ground {
        double height(double x, double z, double maxY);
        /** 1 = asfalto/piedra, ~0.6 pasto, ~0.45 arena, ~0.12 hielo. */
        double grip(double x, double z);
        /** true si hay un bloque solido en ese punto. */
        boolean solid(double x, double y, double z);
    }
    public static final class Input { public double throttle, brake, steer; public boolean handbrake; public boolean rain; }

    static final double EFF = .86, RHO = 1.2, WHEEL_I = 1.25, DAMP_C = 4300, DAMP_R = 5600, ARB = 18000, REST = .095, TRAVEL = .20;
    public final CarSpec c; private final double MASS, IZZ, IXX, IYY, CG_H, LF, LR, TRACK, R, SPRING, REVERSE, FINAL, CDA, CLA, IDLE, REDLINE; private final double[] GEAR, TX, TY;
    public CarPhysics(CarSpec spec) { c = spec; MASS = c.mass; IZZ = c.izz; IXX = c.ixx; IYY = c.iyy; CG_H = c.cgH; LF = c.axleF - c.cgZ; LR = c.cgZ - c.axleR; TRACK = c.track; R = c.wheelR; SPRING = 42000 * c.mass / 1560; REVERSE = c.reverse; FINAL = c.finalDrive; CDA = c.cda; CLA = c.cla; IDLE = c.idle; REDLINE = c.redline; GEAR = c.gears; TX = c.torqueX; TY = c.torqueY; rpm = IDLE; rearShare = c.rearBase; }

    public double x, y, z, yaw, pitch, roll;      // y = piso del modelo (y=0 del modelo)
    public double vx, vy, vz, wYaw, wPitch, wRoll;
    public double steer, rpm; public int gear = 1; // -1 marcha atras
    public final double[] wheelW = new double[4], spin = new double[4], comp = new double[4], slip = new double[4];
    public final boolean[] contact = new boolean[4];
    public double lastImpact; public boolean abs;
    /** Apero: 0 plegado, 1 abierto (ocupa todo su ancho); y si esta trabajando la tierra. */ public double toolOpen; public boolean toolWork;
    private double shift, clutch, ax, rearShare; private final double[] fx = new double[4];

    double torque(double rpm) {
        for (int i = 1; i < TX.length; i++) if (rpm <= TX[i]) {
            double k = Math.max(0, (rpm - TX[i - 1]) / (TX[i] - TX[i - 1])); return TY[i - 1] + (TY[i] - TY[i - 1]) * k; }
        return 0;
    }
    /** Escalon maximo que sube, en bloques. 0.62 = realista (losas y escaleras); 1.05 = modo asistido (bloque entero). */
    public double climb = .62;
    /** Lado de un bloque en metros del auto. */ public double cell = 1;
    /** Altura de apoyo de cada rueda ya suavizada. */ private final double[] sup = new double[4]; private final boolean[] had = new boolean[4]; private double hand;
    /**
     * Piso que siente una rueda: una rampa suave que nace antes del escalon y termina justo en su borde, y lo mismo al bajar.
     * fwd y back son hasta donde mira; crecen con la velocidad para que un bloque se suba en vez de golpearlo.
     */
    private double patch(Ground g, double wx, double wz, double sy, double cy, double max, double fwd, double back) {
        double h0 = g.height(wx, wz, max), best = h0; if (h0 < max - climb - 3) h0 = max - climb - .1;
        for (int side = 0; side < 2; side++) { double L = side == 0 ? fwd : back, sg = side == 0 ? 1 : -1, ref = Math.max(h0, max - climb - .3); int n = 10;
            for (int k = 1; k <= n; k++) { double d = L * k / n, x = wx + d * sg * sy, z = wz + d * sg * cy, h = g.height(x, z, ref + climb);
                if (g.solid(x, Math.max(h, ref) + .12, z) && g.solid(x, ref + climb + .1, z)) break; // pared: no se sube
                if (h > ref) ref = h; double t = d / L, f = h - cellStep() * t * t * (3 - 2 * t) * Math.max(1, (h - h0) / cellStep()); if (f > best) best = f; } }
        return best; }
    private double cellStep() { return Math.max(.5, cell); }
    /** El centro de masa no es el origen del modelo: estas cuentas pasan de uno al otro. */
    public double modelX() { return x - c.cgZ * Math.sin(yaw) * Math.cos(pitch); } public double modelZ() { return z - c.cgZ * Math.cos(yaw) * Math.cos(pitch); } public double modelY() { return y + c.cgZ * Math.sin(pitch); }
    public void setModel(double mx, double my, double mz) { x = mx + c.cgZ * Math.sin(yaw) * Math.cos(pitch); z = mz + c.cgZ * Math.cos(yaw) * Math.cos(pitch); y = my - c.cgZ * Math.sin(pitch); }
    public double forward() { return vx * Math.sin(yaw) + vz * Math.cos(yaw); }
    public double speedKmh() { return Math.hypot(vx, vz) * 3.6; }
    /** Un tick de Minecraft (1/20 s) = 25 pasos internos. */
    public void tick(Input in, Ground g) { lastImpact = 0; for (int i = 0; i < 25; i++) step(in, g, 0.002); }

    void step(Input in, Ground g, double dt) {
        double sy = Math.sin(yaw), cy = Math.cos(yaw), vf = vx * sy + vz * cy, vl = vx * cy - vz * sy, sp = Math.abs(vf);
        // direccion: menos angulo y mas lenta a alta velocidad
        double maxS = Math.toRadians(41) / (1 + sp * sp / 95.0) + Math.toRadians(1.6), want = clamp(in.steer, -1, 1) * maxS, rate = (sp > 20 ? 2.0 : 3.2) * (want * steer < 0 || Math.abs(want) < Math.abs(steer) ? 1.8 : 1) * dt; // vuelve al centro mas rapido de lo que gira
        steer += clamp(want - steer, -rate, rate);
        // acelerador/freno con sentido segun marcha
        double th = clamp(in.throttle, 0, 1), br = clamp(in.brake, 0, 1);
        if (gear > 0 && br > 0 && th == 0 && vf < 0.4) { gear = -1; }
        if (gear < 0 && th > 0 && vf > -0.4) { gear = 1; }
        if (gear < 0) { double s = th; th = br * clamp((14 + vf) / 2, 0, 1); br = s; } // marcha atras limitada a 50 km/h
        // caja
        double drv = (gear < 0 ? -REVERSE : GEAR[gear - 1]) * FINAL, meanW = 0; for (double w : wheelW) meanW += w * .25;
        double wheelRpm = Math.abs(meanW * drv) * 60 / (2 * Math.PI);
        if (shift > 0) shift -= dt;
        else if (gear > 0) {
            double bodyRpm = Math.max(0, vf) / R * drv * 60 / (2 * Math.PI);
            double up = th > .8 ? REDLINE - 300 : 3200 + 4000 * th, dn = th > .8 ? 4300 : 1500 + 1500 * th;
            if (gear < GEAR.length && wheelRpm > up && bodyRpm > up * .80) { gear++; shift = c.shiftTime; }
            else if (gear > 1 && bodyRpm < dn && bodyRpm * GEAR[gear - 2] / GEAR[gear - 1] < up * .72) { gear--; shift = c.shiftTime * .8; }
        }
        double launch = th > .05 ? IDLE + (4200 - IDLE) * th : IDLE, target = Math.max(wheelRpm, launch * (shift > 0 ? .8 : 1));
        rpm += (Math.min(target, REDLINE) - rpm) * Math.min(1, dt * 14);
        double tq = 0;
        if (shift <= 0) { if (wheelRpm < REDLINE) tq = torque(rpm) * th; if (th < .05 && wheelRpm > IDLE * 1.1) tq = (-28 - wheelRpm * .006) * c.engineBrake; }
        if (toolWork && tq > 0) tq *= clamp((5.3 - Math.abs(vf)) / .8, 0, 1); // labrando va a paso de trabajo: unos 18 km/h
        hand = in.handbrake ? 1 : Math.max(0, hand - dt * 1.6); // con freno de mano las ayudas se apagan y se puede derrapar
        if (tq > 0 && !in.handbrake) { double over = 0; for (int i = 0; i < 4; i++) over = Math.max(over, wheelW[i] * R - Math.abs(vf)); tq *= 1 - .85 * clamp((over - .5 - sp * .085) / 1.6, 0, 1) * (1 - hand); } // control de traccion
        double axle = tq * drv * EFF;
        // ATTESA: trasera hasta que patina, luego manda hasta 50% adelante
        double slipR = .5 * (wheelW[2] + wheelW[3]) * R - vf, wantR = clamp(c.rearBase - Math.max(0, Math.abs(slipR) - .15) * .55 - (c.rearBase > .9 ? Math.abs(ax) * .035 : 0) + Math.max(0, .5 * (wheelW[0] + wheelW[1]) * R - vf - .15) * .4, .5, .98); // si patina adelante, manda mas atras
        rearShare += (wantR - rearShare) * Math.min(1, dt * 18);

        double Fx = -.5 * RHO * CDA * vf * Math.abs(vf) - (toolWork ? MASS * .7 * clamp(vf * 2, -1, 1) : 0) - (c.coast > 0 && in.throttle == 0 && in.brake == 0 ? MASS * c.coast * clamp(vf * 2, -1, 1) : 0), Fz = -.9 * RHO * vl * Math.abs(vl), Fy = -MASS * 9.81, My = 0, Mp = 0, Mr = 0;
        double[] px = {TRACK, -TRACK, TRACK, -TRACK}, pz = {LF, LF, -LR, -LR}; double[] N = new double[4], cv = new double[4];
        double cgx = x, cgz = z, tot = 0, deep = 0; abs = false;
        for (int i = 0; i < 4; i++) {
            double wx = cgx + px[i] * cy + pz[i] * sy, wz = cgz - px[i] * sy + pz[i] * cy;
            double hub = y - pz[i] * Math.sin(pitch) + px[i] * Math.sin(roll);     // piso del modelo en esa esquina
            double out = 1.45 + sp * .055, in0 = .85 + sp * .055, gh = patch(g, wx, wz, sy, cy, hub + climb, i < 2 ? out : in0, i < 2 ? in0 : out);
            if (had[i] && gh > sup[i]) gh = Math.min(gh, Math.max(sup[i], hub - TRAVEL) + (2.4 + sp * .45) * dt); sup[i] = gh; had[i] = gh > Double.NEGATIVE_INFINITY; // de costado tampoco salta de golpe
            double c = gh - (hub - REST);
            double v = vy - pz[i] * wPitch + px[i] * wRoll; contact[i] = c > 0;
            double prev = comp[i]; comp[i] = clamp(c, 0, TRAVEL); cv[i] = clamp((comp[i] - prev) / dt, -3, 3);
            if (!contact[i]) { comp[i] = 0; continue; }
            N[i] = SPRING * comp[i] + (cv[i] > 0 ? DAMP_C : DAMP_R) * cv[i];
            if (c > TRAVEL + .12) deep = Math.max(deep, c - TRAVEL - .12); // tope de goma: nunca se hunde en el piso
            if (c > TRAVEL) N[i] += 120000 * Math.min(c - TRAVEL, .15) + 6000 * Math.max(0, -v);
        }
        for (int a = 0; a < 4; a += 2) { double t = ARB * (comp[a] - comp[a + 1]); if (contact[a]) N[a] += t; if (contact[a + 1]) N[a + 1] -= t; }
        double df = .5 * RHO * CLA * vf * vf;
        for (int i = 0; i < 4; i++) {
            N[i] = clamp(N[i], 0, 32000); Fy += N[i]; tot += N[i]; Mp -= N[i] * pz[i]; Mr += N[i] * px[i];
            double wx = cgx + px[i] * cy + pz[i] * sy, wz = cgz - px[i] * sy + pz[i] * cy;
            boolean front = i < 2; double st = front ? steer : 0, cs = Math.cos(st), sn = Math.sin(st);
            double lx = vf - wYaw * px[i], ly = vl + wYaw * pz[i];
            double lf = lx * cs + ly * sn, ll = ly * cs - lx * sn;
            double T = axle * (front ? (1 - rearShare) * .5 : rearShare * .5);
            double grip = g.grip(wx, wz), mu = 1.04 * grip * (in.rain ? .72 : 1);
            double Bt = br * (front ? 2500 : 1150) + (in.handbrake && !front ? 2600 : 0) + 6 + (grip < .8 ? 45 : 0) + N[i] * .0035;
            double load = N[i] * (1 - .000012 * Math.max(0, N[i] - 3800)), vr = Math.max(Math.abs(lf), 1.2);
            // neumatico: curva saturada combinada, implicita en la velocidad de rueda para que sea estable
            double sx = (wheelW[i] * R - lf) / Math.max(vr, 3.0), sa = -Math.atan2(ll, vr);
            double nx = sx / .10, ny = sa / .135, k = Math.hypot(nx, ny);
            double curve = k < 1e-6 ? 0 : Math.sin(1.42 * Math.atan(1.55 * k)) / k;
            double fL = mu * load * curve * nx, fS = mu * load * curve * ny; slip[i] = N[i] > 0 ? k : 0;
            double bT = Bt; if (br > 0 && !in.handbrake && Math.abs(lf) > 2.5 && sx * Math.signum(lf) < -.105) { bT = Bt * .12; abs = true; }
            double dF = mu * load * 14 / Math.max(vr, 3.0) * R * R; // derivada aprox. para integracion semi-implicita
            double nw = wheelW[i] + (T - fL * R) * dt / (WHEEL_I + dF * dt);
            double bd = bT * dt / (WHEEL_I + dF * dt); wheelW[i] = Math.abs(nw) <= bd ? 0 : nw - Math.signum(nw) * bd;
            if (sp < .25 && Math.hypot(vl, wYaw) < .3 && th == 0) { // parado: friccion estatica
                fL = clamp(-lf * MASS * 9, -mu * load, mu * load) * (br > 0 || in.handbrake || sp < .1 ? 1 : .1); fS = clamp(-ll * MASS * 9, -mu * load, mu * load); wheelW[i] = lf / R; }
            spin[i] += wheelW[i] * dt; fx[i] = fL;
            double bF = fL * cs - fS * sn, bL = fL * sn + fS * cs; Fx += bF; Fz += bL; My += bL * pz[i] - bF * px[i];
        }
        // pegado al piso: si salta apenas por un escalon, baja enseguida; las caidas de verdad quedan igual
        int on = 0; double low = 9; for (int i = 0; i < 4; i++) { if (contact[i]) on++; double hub = y - pz[i] * Math.sin(pitch) + px[i] * Math.sin(roll); low = Math.min(low, hub - sup[i]); }
        if (on < 4 && low < 1.0 && sp > 1) Fy -= MASS * 9.81 * (on == 0 ? 2.2 : .9) * (vy > -1.5 ? 1 : .2);
        // control de estabilidad: el auto gira lo que pide el volante y no se cruza
        if (on >= 2 && sp > 2 && !in.handbrake) { double mu = 0; for (int i = 0; i < 4; i++) mu += .25 * g.grip(cgx + px[i] * cy + pz[i] * sy, cgz - px[i] * sy + pz[i] * cy); mu *= in.rain ? .75 : 1;
            double lim = c.latG * mu * 9.81 / sp, des = clamp(1.12 * vf * Math.tan(steer) / (LF + LR), -lim, lim), k = (1 - hand) * on / 4; wYaw += (des - wYaw) * Math.min(1, dt * 7 * k);
            double slide = Math.abs(vl) - sp * .05; if (slide > 0) { double q = Math.min(slide, (2 + 9 * mu) * k * dt) * Math.signum(vl); Fz -= q * MASS / dt; Fx += Math.abs(q) * MASS / dt * .5 * Math.signum(vf) * Math.min(1, Math.abs(vl) / sp); } }
        Fy -= df; Mp -= Fx * CG_H; Mr += Fz * CG_H; // transferencia: acelera = levanta la trompa, curva = rola hacia afuera
        ax += ((Fx / MASS) - ax) * Math.min(1, dt * 20);
        vx += (Fx * sy + Fz * cy) / MASS * dt; vz += (Fx * cy - Fz * sy) / MASS * dt; vy += Fy / MASS * dt;
        wYaw += My / IZZ * dt; wPitch += Mp / IYY * dt; wRoll += Mr / IXX * dt;
        wYaw -= wYaw * dt * .12; wPitch -= wPitch * dt * (on == 4 ? 4.0 : 6.0); wRoll -= wRoll * dt * 1.5;
        if (tot == 0) { wPitch *= 1 - dt * .6; wRoll *= 1 - dt * .6; }
        if (deep > 0) { y += deep * .5; if (vy < 0) { lastImpact = Math.max(lastImpact, -vy * .5); vy *= .6; wPitch *= .95; wRoll *= .95; } }
        collide(g, dt);
        x += vx * dt; y += vy * dt; z += vz * dt; yaw += wYaw * dt; pitch = clamp(pitch + wPitch * dt, -1.1, 1.1); roll = clamp(roll + wRoll * dt, -1.1, 1.1);
    }

    /** Piso pisable: la cara de un bloque que tiene otro encima no cuenta. */
    private static double top(Ground g, double x, double z, double max) { double h = g.height(x, z, max); return g.solid(x, h + .06, z) ? Double.NEGATIVE_INFINITY : h; }
    /** Paragolpes y costados contra bloques: frena, empuja y hace girar. Los escalones de hasta climb los sube la suspension. */
    private void collide(Ground g, double dt) {
        double sy = Math.sin(yaw), cy = Math.cos(yaw), ox = 0, oz = 0, ow = 0, px = 0, pz = 0; int n = 0; double hw = c.halfWidth; int nx0 = (int) Math.ceil(hw / .15);
        int wing = c.tool && toolOpen > .35 ? 14 : 0; for (int ix = -nx0 - wing; ix <= nx0 + wing; ix++) for (int iz = 0; iz < 5; iz++) { boolean ala = Math.abs(ix) > nx0; if (ala ? iz < 3 : Math.abs(ix) < nx0 && iz > 0 && iz < 4) continue; // en los paragolpes, un punto cada 15 cm: ni un poste pasa entre medio
            double lx = ala ? Math.signum(ix) * (hw + (3.31 - hw) * (Math.abs(ix) - nx0) / wing) : hw * ix / nx0, lz = (ala ? iz == 3 ? -2.95 : c.rear : iz == 0 ? c.front : iz == 4 ? c.rear : c.front + (c.rear - c.front) * iz / 4) - c.cgZ, wx = x + lx * cy + lz * sy, wz = z - lx * sy + lz * cy, py = y + climb + .04 - lz * Math.sin(pitch) + lx * Math.sin(roll);
            if (!g.solid(wx, py, wz)) continue;
            if (iz == 0 || iz == 4 || ala) { // recorre el voladizo: una escalera subible no es una pared
                double a0 = lz > 0 ? LF : -LR, h = y - a0 * Math.sin(pitch); h = Math.max(h - .3, top(g, x + lx * cy + a0 * sy, z - lx * sy + a0 * cy, h + climb));
                for (int k = 1; k <= 5; k++) { double q = a0 + (lz - a0) * k / 5; h = Math.max(h, top(g, x + lx * cy + q * sy, z - lx * sy + q * cy, h + climb)); }
                if (!g.solid(wx, h + climb + .04, wz)) continue; }
            double rx = wx - x, rz = wz - z, ux = vx + wYaw * rz, uz = vz - wYaw * rx;
            // normal: cara mas cercana del bloque
            double fxp = wx - Math.floor(wx / cell) * cell, fzp = wz - Math.floor(wz / cell) * cell, best = 9, nx = 0, nz = 0;
            double[][] c = {{fxp, -1, 0}, {cell - fxp, 1, 0}, {fzp, 0, -1}, {cell - fzp, 0, 1}};
            for (double[] q : c) if (q[0] < best && !g.solid(wx + q[1] * (q[0] + .02), py, wz + q[2] * (q[0] + .02))) { best = q[0]; nx = q[1]; nz = q[2]; }
            if (best > 1) continue;
            double vn = ux * nx + uz * nz, rn = rz * nx - rx * nz; px += nx * best * .25; pz += nz * best * .25; n++;
            if (vn >= 0) continue;
            double j = -(1.12) * vn / (1 / MASS + rn * rn / IZZ); lastImpact = Math.max(lastImpact, -vn);
            ox += nx * j / MASS; oz += nz * j / MASS; ow += rn * j / IZZ;
            double tx = -nz, tz = nx, vt = ux * tx + uz * tz, jt = clamp(-vt * MASS * .3, -.35 * j, .35 * j); ox += tx * jt / MASS; oz += tz * jt / MASS;
        }
        // contactos simultaneos promediados: un choque de frente no hace girar el auto
        if (n > 0) { x += px / n; z += pz / n; vx += ox / n; vz += oz / n; wYaw += ow / n; }
    }
    static double clamp(double v, double a, double b) { return v < a ? a : Math.min(v, b); }
}
