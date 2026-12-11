public class VelocidadLenta implements Velocidad {
    private final Velocidad base;
    public VelocidadLenta(Velocidad base){
        this.base = base;
    }

    @Override
    public long pausa() {
        return base.pausa() * 3;
    }

    
}
