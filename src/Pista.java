import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class Pista {
    public static final int LADO = 28;
    private final int meta;
    private final List<Corredor> corredores;
    private final Set<HiloCorredor> procesos;
    private final List<Bache> baches;
    private boolean primary = true;

    private String ganador;
    private boolean iniciada;
    private int secuencia;

    public Pista(int meta) {
        this.meta = meta;
        corredores = new ArrayList<>();
        procesos = new LinkedHashSet<>();
        baches = new ArrayList<>();
        primary = true;
    }

    public int meta() {
        return meta;
    }

    public synchronized void agregar(Corredor c) {
        if (iniciada) {
            throw new IllegalStateException("Carrera iniciada");
        }
        corredores.add(c);
    }

    private void generarBaches() {
        baches.clear();
        for (int i = 0; i < corredores.size(); i++) {
            int x1 = ThreadLocalRandom.current().nextInt(120, 280);
            int x2 = ThreadLocalRandom.current().nextInt(320, meta - 90);
            baches.add(new Bache(i, x1));
            baches.add(new Bache(i, x2));
        }
    }

    public synchronized void agregarBache(int carril, int x) {
        if (!iniciada || ganador != null) {
            return;
        }
        int pos = Math.max(40, Math.min(meta - 40, x));
        baches.add(new Bache(carril, pos));
    }

    public synchronized void lanzarBacheAlLider() {
        if (!iniciada || ganador != null || corredores.isEmpty()) {
            return;
        }
        int idxLider = 0;
        for (int i = 1; i < corredores.size(); i++) {
            if (corredores.get(i).x > corredores.get(idxLider).x) {
                idxLider = i;
            }
        }
        int pos = Math.min(meta - 45, corredores.get(idxLider).x + LADO + 35);
        baches.add(new Bache(idxLider, pos));
    }

    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }

        generarBaches();
        iniciada = true;
        for (Corredor c : corredores) {
            HiloCorredor proceso = new HiloCorredor(this, c);
            procesos.add(proceso);
            proceso.start();
        }
    }

    public synchronized boolean avanzar(Corredor c) {
        if (ganador != null) {
            return false;
        }
        c.x = Math.min(meta - LADO, c.x + c.paso());

        int idx = corredores.indexOf(c);
        for (Bache b : baches) {
            if (b.carril == idx && b.colisiona(c.x + LADO)) {
                b.activo = false;
                c.caerEnBache();
                break;
            }
        }

        if (c.x + LADO >= meta) {
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color, boolean enBache) {
    }

    public record EstadoBache(int carril, int x, int ancho, boolean activo) {
    }

    public record Vista(List<Estado> corredores, List<EstadoBache> baches, String ganador) {
    }

    public synchronized Vista vista() {
        return new Vista(
            corredores.stream().map(c -> new Estado(c.nombre, c.x, c.color, c.enBache())).toList(),
            baches.stream().map(b -> new EstadoBache(b.carril, b.x, b.ancho, b.activo)).toList(),
            ganador
        );
    }

    public synchronized void clonar(String nombre) {
        if (!iniciada || ganador != null) {
            return;
        }

        for (Corredor c : corredores) {
            if (c.nombre.equals(nombre)) {
                Corredor clone = c.copiar(nombre + " - " + (++secuencia));
                corredores.add(clone);
                HiloCorredor proceso = new HiloCorredor(this, clone);
                procesos.add(proceso);
                proceso.start();
                return;
            }
        }
    }

    public synchronized void reiniciar() {
        for (HiloCorredor proceso : procesos) {
            proceso.interrupt();
        }
        procesos.clear();

        ganador = null;
        iniciada = false;
        secuencia = 0;

        corredores.clear();
        corredores.add(new Corredor("A", 0, primary ? Color.BLUE : Color.RED));
        corredores.add(new Corredor("B", 0, primary ? Color.YELLOW : Color.GREEN));

        primary = !primary;
        iniciar();
    }

    public synchronized void acelerar(String nombre) {
        for (Corredor corredor : corredores) {
            corredor.acelerar(ganador == null && corredor.nombre.equals(nombre));
        }
    }
}