public class VelocidadTurbo implements Velocidad {
    private final Velocidad base;

    public VelocidadTurbo(Velocidad base) {
        this.base = base;
    }

    @Override
    public long pausa() {
        return Math.max(1, base.pausa() / 5);
    }
}