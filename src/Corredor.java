import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

public class Corredor {

    final String nombre;
    final Color color;
    int x;
    private final Velocidad normal = new VelocidadNormal();
    private Velocidad velocidad = normal;
    private long bacheHasta = 0;
    private long turboHasta = 0;
    private boolean escudo = false;

    public Corredor(String nombre, int x, Color color) {
        this.nombre = nombre;
        this.x = x;
        this.color = color;
    }

    public int paso() {
        if (enBache()) {
            return ThreadLocalRandom.current().nextInt(1, 5);
        }
        if (enTurbo()) {
            return ThreadLocalRandom.current().nextInt(7, 15);
        }
        return ThreadLocalRandom.current().nextInt(3, 12);
    }

    public long pausa() {
        if (enBache()) {
            return new VelocidadLenta(normal).pausa();
        }
        if (enTurbo()) {
            return new VelocidadTurbo(normal).pausa();
        }
        return velocidad.pausa();
    }

    public void impulsar(int meta, int lado) {
        if (!enBache()) {
            this.x = Math.min(meta - lado, this.x + 6);
        }
    }

    public void activarTurbo() {
        this.bacheHasta = 0;
        this.turboHasta = System.currentTimeMillis() + 2000;
        this.velocidad = new VelocidadTurbo(normal);
    }

    public void activarEscudo() {
        this.escudo = true;
    }

    public boolean caerEnBache() {
        if (escudo) {
            escudo = false;
            return false;
        }
        this.x = Math.max(0, this.x - 15);
        this.turboHasta = 0;
        this.bacheHasta = System.currentTimeMillis() + 1800;
        this.velocidad = new VelocidadLenta(normal);
        return true;
    }

    public void recibirEmp() {
        if (escudo) {
            escudo = false;
            return;
        }
        this.turboHasta = 0;
        this.bacheHasta = System.currentTimeMillis() + 1200;
        this.velocidad = new VelocidadLenta(normal);
    }

    public boolean enBache() {
        return System.currentTimeMillis() < bacheHasta;
    }

    public boolean enTurbo() {
        return System.currentTimeMillis() < turboHasta;
    }

    public boolean conEscudo() {
        return escudo;
    }

    // Patron Prototype para clonar el corredor con un metodo explicito
    // copiar() sin usar la interfaz clonable
    public Corredor copiar(String name) {
        return new Corredor(name, this.x, this.color);
    }

    public void acelerar(boolean activo) {
        if (enBache()) {
            velocidad = new VelocidadLenta(normal);
            return;
        }
        if (enTurbo()) {
            velocidad = new VelocidadTurbo(normal);
            return;
        }
        velocidad = activo ? new VelocidadRapida(normal) : normal;
    }
}