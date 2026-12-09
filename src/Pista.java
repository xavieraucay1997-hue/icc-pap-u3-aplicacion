import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Pista {
    public static final int LADO = 28;
    private final int meta;
    private final List<Corredor> corredores;
    private final Set<HiloCorredor> procesos;
    private boolean primary = true;


    private String ganador;
    private boolean iniciada;

    private int secuencia; 


    public Pista(int meta) {
        this.meta = meta;
        corredores = new ArrayList<>();
        procesos = new LinkedHashSet<>(); 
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

    public synchronized void iniciar() {
        if (iniciada) {
            
            return;
        }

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
        if (c.x + LADO >= meta) {
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color) {
    }

    public record Vista(List<Estado> corredores, String ganador) {
    }

    public synchronized Vista vista() {
        return new Vista(
            corredores.stream().map(c -> new Estado(c.nombre, c.x, c.color)).toList(),
            ganador
        );
    }

    public synchronized void clonar(String nombre){
        if(!iniciada || ganador != null){
            return; 
        }

        for (Corredor c : corredores ){
            if(c.nombre.equals(nombre)){
                Corredor clone = c.copiar(nombre + " - " + (++secuencia)); 
                corredores.add(clone);
                //Nuevo hilo con la info del corredor clonado 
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
        corredores.add(new Corredor("B", 0, primary ? Color.YELLOW : Color.GREEN)); // <-- "B" en lugar de "A"

        primary = !primary;
        iniciar();
    }

    public synchronized void acelerar(String nombre) { 
        for (Corredor corredor : corredores) {
            corredor.acelerar(ganador == null && corredor.nombre.equals(nombre));
        }
    }
}