import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

public class Corredor {

    final String nombre;
    final Color color;
    int x;
    private final Velocidad normal = new VelocidadNormal();
    private Velocidad velocidad = normal;
    private long bacheHasta = 0;

    public Corredor(String nombre, int x, Color color) {
        this.nombre = nombre;
        this.x = x;
        this.color = color;
    }

    public int paso() {
        if (enBache()) {
            return ThreadLocalRandom.current().nextInt(1, 5);
        }
        return ThreadLocalRandom.current().nextInt(3, 12);
    }

    public long pausa() {
        if (enBache()) {
            return new VelocidadLenta(normal).pausa();
        }
        return velocidad.pausa();
    }

    public void caerEnBache() {
        this.x = Math.max(0, this.x - 15);
        this.bacheHasta = System.currentTimeMillis() + 1800;
        this.velocidad = new VelocidadLenta(normal);
    }

    public boolean enBache() {
        return System.currentTimeMillis() < bacheHasta;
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
        velocidad = activo ? new VelocidadRapida(normal) : normal;
    }
}