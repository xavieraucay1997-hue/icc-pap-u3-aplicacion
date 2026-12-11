import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.File;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

public class Ventana extends JFrame {
    private final Pista pista;
    private final JPanel lienzo;
    private final JLabel estado;

    private static final int IZQ = 95;
    private static final int ALTO_FONDO = 427;
    private static final int[] CARRILES = {76, 130, 184, 241, 297, 352};
    private static final int ANCHO_AUTO = 64;
    private static final int ALTO_AUTO = 28;

    private final Image fondo = cargar("pista_meta.jpg");
    private final Image autoRojo = cargar("auto_rojo.png");
    private final Image autoVerde = cargar("auto_verde.png");
    private final Image autoAzul = cargar("auto_azul.png");
    private final Image autoAmarillo = cargar("auto_amarillo.png");
    private Point mouse;

    public Ventana(Pista pista) {
        super("Carrera de hilos");
        this.pista = pista;
        this.estado = new JLabel();

        lienzo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujar(g, pista.vista());
            }
        };
        lienzo.setBackground(new Color(18, 14, 38));
        lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, ALTO_FONDO));

        lienzo.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = e.getPoint();
            }
        });
        lienzo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                mouse = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                colocarBacheConClic(e.getPoint());
            }
        });

        add(new JScrollPane(lienzo), BorderLayout.CENTER);

        JPanel controles = new JPanel();
        for (String name : new String[]{"A", "B"}) {
            JButton btnClonar = new JButton("Clonar " + name);
            btnClonar.addActionListener(e -> pista.clonar(name));
            controles.add(btnClonar);
        }

        JButton btnBache = new JButton("Lanzar Bache");
        btnBache.addActionListener(e -> pista.lanzarBacheAlLider());
        controles.add(btnBache);

        controles.add(estado);
        add(controles, BorderLayout.SOUTH);

        Timer refresco = new Timer(30, null);
        refresco.addActionListener(e -> {
            Pista.Vista vista = pista.vista();
            actualizarMouse(vista);
            int altura = bloques(vista.corredores().size()) * ALTO_FONDO;

            if (lienzo.getPreferredSize().height != altura) {
                lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, altura));
                lienzo.revalidate();
            }
            lienzo.repaint();

            if (vista.ganador() != null) {
                estado.setText("Ganador: " + vista.ganador());
                refresco.stop();
            }
        });
        refresco.start();

        JButton btnReiniciar = new JButton("Reiniciar ");
        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
            estado.setText("En carrera....");
            refresco.restart();
            lienzo.repaint();
        });
        controles.add(btnReiniciar);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void colocarBacheConClic(Point p) {
        int total = pista.vista().corredores().size();
        for (int i = 0; i < total; i++) {
            int y = yAuto(i);
            if (p.y >= y - 10 && p.y <= y + ALTO_AUTO + 10) {
                pista.agregarBache(i, p.x - IZQ);
                return;
            }
        }
    }

    private static Image cargar(String nombre) {
        try {
            File archivo = new File("assets/" + nombre);
            if (archivo.exists()) {
                return ImageIO.read(archivo);
            }
            URL ruta = Ventana.class.getResource("/assets/" + nombre);
            if (ruta != null) {
                return ImageIO.read(ruta);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la imagen: " + nombre, e);
        }
        throw new IllegalStateException("No se encontro la imagen: " + nombre);
    }

    private Image imagenAuto(Color color) {
        if (Color.RED.equals(color)) return autoRojo;
        if (Color.GREEN.equals(color)) return autoVerde;
        if (Color.BLUE.equals(color)) return autoAzul;
        return autoAmarillo;
    }

    private static int bloques(int autos) {
        return Math.max(1, (autos + CARRILES.length - 1) / CARRILES.length);
    }

    private static int yAuto(int i) {
        return (i / CARRILES.length) * ALTO_FONDO + CARRILES[i % CARRILES.length] - ALTO_AUTO / 2;
    }

    private Rectangle areaAuto(Pista.Estado c, int y) {
        return new Rectangle(IZQ + c.x() + Pista.LADO - ANCHO_AUTO, y, ANCHO_AUTO, ALTO_AUTO);
    }

    private void dibujar(Graphics graficos, Pista.Vista vista) {
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int ancho = IZQ + pista.meta() + 65;
        for (int bloque = 0; bloque < bloques(vista.corredores().size()); bloque++) {
            g.drawImage(fondo, 0, bloque * ALTO_FONDO, ancho, ALTO_FONDO, null);
        }

        for (Pista.EstadoBache b : vista.baches()) {
            if (b.activo()) {
                int by = yAuto(b.carril()) + ALTO_AUTO - 10;
                int bx = IZQ + b.x();
                g.setColor(new Color(255, 110, 0));
                g.fillOval(bx, by, b.ancho(), 12);
                g.setColor(new Color(20, 10, 15));
                g.fillOval(bx + 4, by + 2, b.ancho() - 8, 8);
            }
        }

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        int i = 0;
        for (Pista.Estado c : vista.corredores()) {
            int y = yAuto(i++);

            g.setColor(new Color(0, 0, 0, 180));
            g.fillRoundRect(4, y + 5, 50, 18, 8, 8);
            g.setColor(Color.WHITE);
            g.drawString(c.nombre(), 8, y + 18);

            Rectangle area = areaAuto(c, y);
            g.drawImage(imagenAuto(c.color()), area.x, area.y, area.width, area.height, null);

            if (c.enBache()) {
                g.setColor(new Color(255, 200, 0));
                g.drawString("BACHE!", area.x + 6, area.y - 3);
            }
        }
        g.dispose();
    }

    private void actualizarMouse(Pista.Vista vista) {
        String seleccionado = null;
        int i = 0;
        for (Pista.Estado c : vista.corredores()) {
            if (mouse != null && areaAuto(c, yAuto(i++)).contains(mouse)) {
                seleccionado = c.nombre();
            }
        }
        pista.acelerar(seleccionado);
    }
}