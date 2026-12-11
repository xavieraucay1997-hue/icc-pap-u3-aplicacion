public class Bache {
    public final int carril;
    public final int x;
    public final int ancho;
    public boolean activo;

    public Bache(int carril, int x) {
        this.carril = carril;
        this.x = x;
        this.ancho = 28;
        this.activo = true;
    }

    public boolean colisiona(int frenteAuto) {
        return activo && frenteAuto >= x && frenteAuto <= x + ancho + 20;
    }
}