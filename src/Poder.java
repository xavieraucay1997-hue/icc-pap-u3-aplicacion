public class Poder {
    public enum Tipo {
        NITRO,ESCUDO,EMP
    }
    public final int carril;
    public final int x;
    public final int ancho;
    public final Tipo tipo;
    public boolean activo;

    public Poder(int carril, int x, Tipo tipo) {
        this.carril = carril;
        this.x = x;
        this.ancho = 22;
        this.tipo = tipo;
        this.activo = true;
    }
    public boolean colisiona(int frenteAuto) {
        return activo && frenteAuto >= x && frenteAuto <= x + ancho + 20;
    }
}