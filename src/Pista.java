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
    private final List<Poder> poderes;
    private boolean primary = true;

    private String ganador;
    private boolean iniciada;
    private int secuencia;

    public Pista(int meta) {
        this.meta = meta;
        corredores = new ArrayList<>();
        procesos = new LinkedHashSet<>();
        baches = new ArrayList<>();
        poderes = new ArrayList<>();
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

    private void generarElementos() {
        baches.clear();
        poderes.clear();
        Poder.Tipo[] tipos = Poder.Tipo.values();
        for (int i = 0; i < corredores.size(); i++) {
            int bx1 = ThreadLocalRandom.current().nextInt(140, 290);
            int bx2 = ThreadLocalRandom.current().nextInt(350, meta - 90);
            baches.add(new Bache(i, bx1));
            baches.add(new Bache(i, bx2));

            int px1 = ThreadLocalRandom.current().nextInt(70, 200);
            int px2 = ThreadLocalRandom.current().nextInt(260, meta - 150);
            poderes.add(new Poder(i, px1, tipos[ThreadLocalRandom.current().nextInt(tipos.length)]));
            poderes.add(new Poder(i, px2, tipos[ThreadLocalRandom.current().nextInt(tipos.length)]));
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

    public synchronized void impulsar(String nombre) {
        if (!iniciada || ganador != null) {
            return;
        }
        for (Corredor c : corredores) {
            if (c.nombre.equals(nombre)) {
                c.impulsar(meta, LADO);
                if (c.x + LADO >= meta) {
                    ganador = c.nombre;
                }
                return;
            }
        }
    }

    public synchronized void activarEscudo(String nombre) {
        if (!iniciada || ganador != null) {
            return;
        }
        for (Corredor c : corredores) {
            if (c.nombre.equals(nombre)) {
                c.activarEscudo();
                return;
            }
        }
    }

    public synchronized void lanzarEmp(String atacante) {
        if (!iniciada || ganador != null) {
            return;
        }
        for (Corredor c : corredores) {
            if (!c.nombre.equals(atacante)) {
                c.recibirEmp();
            }
        }
    }

    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }

        generarElementos();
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
        for (Poder p : poderes) {
            if (p.carril == idx && p.colisiona(c.x + LADO)) {
                p.activo = false;
                aplicarPoder(c, p.tipo);
                break;
            }
        }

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

    private void aplicarPoder(Corredor c, Poder.Tipo tipo) {
        switch (tipo) {
            case NITRO -> c.activarTurbo();
            case ESCUDO -> c.activarEscudo();
            case EMP -> {
                for (Corredor otro : corredores) {
                    if (otro != c) {
                        otro.recibirEmp();
                    }
                }
            }
        }
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color, boolean enBache, boolean enTurbo, boolean conEscudo) {
    }

    public record EstadoBache(int carril, int x, int ancho, boolean activo) {
    }

    public record EstadoPoder(int carril, int x, int ancho, Poder.Tipo tipo, boolean activo) {
    }

    public record Vista(
            List<Estado> corredores,
            List<EstadoBache> baches,
            List<EstadoPoder> poderes,
            String ganador) {
    }

    public synchronized Vista vista() {
        return new Vista(
            corredores.stream().map(c -> new Estado(
                    c.nombre, c.x, c.color, c.enBache(), c.enTurbo(), c.conEscudo())).toList(),
            baches.stream().map(b -> new EstadoBache(b.carril, b.x, b.ancho, b.activo)).toList(),
            poderes.stream().map(p -> new EstadoPoder(p.carril, p.x, p.ancho, p.tipo, p.activo)).toList(),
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