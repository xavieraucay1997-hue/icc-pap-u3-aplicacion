import java.util.concurrent.ThreadLocalRandom;

public class VelocidadRapida implements Velocidad{
    private final Velocidad base; 
    public VelocidadRapida(Velocidad bese){
        this.base = base;

    }


    @Override
    public long pausa() {
        return Math.max(1, base.pausa() / 3);

    }
    
}
