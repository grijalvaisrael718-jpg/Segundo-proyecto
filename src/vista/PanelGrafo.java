package vista;

import estructuras.Grafo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import modelo.Enlace;
import modelo.Nodo;

public class PanelGrafo extends JPanel {

    private Grafo grafo;
    private List<String> rutaResaltada = new ArrayList<>();

    public PanelGrafo(Grafo grafo) {
        this.grafo = grafo;
    }

    public void setGrafo(Grafo grafo) {
        this.grafo = grafo;
        repaint();
    }

 
    public void setRutaResaltada(String textoRuta) {
        rutaResaltada.clear();
        if (textoRuta != null && !textoRuta.isEmpty()) {
            String[] partes = textoRuta.split("->");
            for (String p : partes) {
                String limpio = p.trim();
                if (!limpio.isEmpty()) {
                    rutaResaltada.add(limpio);
                }
            }
        }
        repaint();
    }

    public void limpiarRuta() {
        rutaResaltada.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (grafo == null || grafo.getTotalCentros() == 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int n = grafo.getTotalCentros();
        Point[] coords = calcularPosiciones(n);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (int i = 0; i < n; i++) {
            Nodo origen = grafo.getCentroPorIndice(i);
            Enlace e = origen.getCabezaAdyacencia();
            while (e != null) {
                int j = grafo.getIndiceCentro(e.getDestino());
                if (j != -1 && i < j) {
                    boolean esTramoActivo = estaEnRuta(origen.getNombre(), e.getDestino());

                    if (esTramoActivo) {
                        g2.setColor(new Color(46, 204, 113)); // Verde esmeralda para ruta optima
                        g2.setStroke(new BasicStroke(3.5f));
                    } else {
                        g2.setColor(new Color(130, 140, 155));
                        g2.setStroke(new BasicStroke(1.5f));
                    }

                    g2.drawLine(coords[i].x, coords[i].y, coords[j].x, coords[j].y);

                    int mx = (coords[i].x + coords[j].x) / 2;
                    int my = (coords[i].y + coords[j].y) / 2;
                    String etiqueta = (int) e.getTiempoBase() + "m / " + (int) e.getDistancia() + "km";

                    FontMetrics fm = g2.getFontMetrics();
                    int w = fm.stringWidth(etiqueta) + 8;
                    int h = fm.getHeight();
                    g2.setColor(new Color(30, 34, 42, 220));
                    g2.fillRoundRect(mx - w / 2, my - h / 2, w, h, 8, 8);
                    g2.setColor(esTramoActivo ? new Color(46, 204, 113) : Color.LIGHT_GRAY);
                    g2.drawString(etiqueta, mx - w / 2 + 4, my + fm.getAscent() / 2 - 1);
                }
                e = e.getSiguiente();
            }
        }

        int radio = 24;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        for (int i = 0; i < n; i++) {
            String nombre = grafo.getCentroPorIndice(i).getNombre();
            boolean enRuta = contieneNodo(nombre);

            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillOval(coords[i].x - radio + 2, coords[i].y - radio + 3, radio * 2, radio * 2);
            g2.setColor(enRuta ? new Color(39, 174, 96) : new Color(52, 152, 219));
            g2.fillOval(coords[i].x - radio, coords[i].y - radio, radio * 2, radio * 2);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(coords[i].x - radio, coords[i].y - radio, radio * 2, radio * 2);

            String siglas = nombre.substring(0, Math.min(3, nombre.length())).toUpperCase();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(siglas, coords[i].x - fm.stringWidth(siglas) / 2, coords[i].y + fm.getAscent() / 2 - 2);


            int anchoNombre = fm.stringWidth(nombre);
            g2.setColor(new Color(25, 28, 34, 210));
            g2.fillRoundRect(coords[i].x - anchoNombre / 2 - 5, coords[i].y + radio + 4, anchoNombre + 10, 18, 6, 6);
            g2.setColor(Color.WHITE);
            g2.drawString(nombre, coords[i].x - anchoNombre / 2, coords[i].y + radio + 17);
        }
    }

    private Point[] calcularPosiciones(int n) {
        Point[] pts = new Point[n];
        int cx = getWidth() / 2;
        int cy = getHeight() / 2 - 10;
        int rx = Math.max(140, (int) (getWidth() * 0.36));
        int ry = Math.max(100, (int) (getHeight() * 0.34));

        for (int i = 0; i < n; i++) {
            double angulo = (2 * Math.PI * i / n) - Math.PI / 2;
            int x = cx + (int) (rx * Math.cos(angulo));
            int y = cy + (int) (ry * Math.sin(angulo));
            pts[i] = new Point(x, y);
        }
        return pts;
    }

    private boolean estaEnRuta(String a, String b) {
        for (int i = 0; i < rutaResaltada.size() - 1; i++) {
            String u = rutaResaltada.get(i);
            String v = rutaResaltada.get(i + 1);
            if ((u.equalsIgnoreCase(a) && v.equalsIgnoreCase(b))
                    || (u.equalsIgnoreCase(b) && v.equalsIgnoreCase(a))) {
                return true;
            }
        }
        return false;
    }

    private boolean contieneNodo(String nombre) {
        for (String s : rutaResaltada) {
            if (s.equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }
}
