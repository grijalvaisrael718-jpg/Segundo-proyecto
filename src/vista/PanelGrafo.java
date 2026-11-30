package vista;

import algoritmos.Ruteo;
import algoritmos.Ruteo.ResultadoRuta;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import modelo.Enlace;
import modelo.Nodo;

public class PanelGrafo extends JPanel {

    private Grafo grafo;
    private final List<String> tramosActivos = new ArrayList<>();
    private final List<String> paradasOrdenadas = new ArrayList<>();
    private String modoVisual = "RED";

    public PanelGrafo(Grafo grafo) {
        this.grafo = grafo;
    }

    public void setGrafo(Grafo grafo) {
        this.grafo = grafo;
        repaint();
    }

    public void limpiarRuta() {
        tramosActivos.clear();
        paradasOrdenadas.clear();
        modoVisual = "RED";
        repaint();
    }

    public void mostrarRutaDijkstra(String textoCamino) {
        tramosActivos.clear();
        paradasOrdenadas.clear();
        modoVisual = "DIJKSTRA";

        List<String> nodos = extraerSecuenciaNodos(textoCamino);
        tramosActivos.addAll(nodos);
        paradasOrdenadas.addAll(nodos);
        repaint();
    }

    public void mostrarCircuitoTSP(String salidaTsp) {
        tramosActivos.clear();
        paradasOrdenadas.clear();
        modoVisual = "TSP";

        List<String> paradas = extraerSecuenciaNodos(salidaTsp);
        paradasOrdenadas.addAll(paradas);

        for (int i = 0; i < paradas.size() - 1; i++) {
            String u = paradas.get(i);
            String v = paradas.get(i + 1);
            ResultadoRuta sub = Ruteo.calcularDijkstra(grafo, u, v, 0);
            List<String> subCamino = (sub != null) ? extraerSecuenciaNodos(sub.camino) : new ArrayList<>();

            if (subCamino.size() >= 2) {
                for (String paso : subCamino) {
                    if (tramosActivos.isEmpty() || !tramosActivos.get(tramosActivos.size() - 1).equalsIgnoreCase(paso)) {
                        tramosActivos.add(paso);
                    }
                }
            } else {
                if (tramosActivos.isEmpty()) {
                    tramosActivos.add(u);
                }
                tramosActivos.add(v);
            }
        }
        repaint();
    }

    private List<String> extraerSecuenciaNodos(String texto) {
        List<String> lista = new ArrayList<>();
        if (texto == null || texto.isEmpty() || grafo == null) {
            return lista;
        }

        String[] centros = grafo.obtenerNombresCentros();
        String normalizado = texto.replace("→", "->").replace("=>", "->");

        for (String linea : normalizado.split("\\R")) {
            if (!linea.contains("->")) {
                continue;
            }

            int idxFlecha = linea.indexOf("->");
            int idxDosPuntos = linea.lastIndexOf(':', idxFlecha);
            String contenido = (idxDosPuntos != -1) ? linea.substring(idxDosPuntos + 1) : linea;

            for (String parte : contenido.split("->")) {
                String limpio = parte.replaceFirst("^\\s*\\d+[.)-]\\s*", "").trim().toLowerCase();
                String encontrado = null;
                int mejorLongitud = -1;

                for (String centro : centros) {
                    String cLower = centro.toLowerCase();
                    if (limpio.startsWith(cLower) && centro.length() > mejorLongitud) {
                        encontrado = centro;
                        mejorLongitud = centro.length();
                    }
                }

                if (encontrado != null) {
                    if (lista.isEmpty() || !lista.get(lista.size() - 1).equalsIgnoreCase(encontrado)) {
                        lista.add(encontrado);
                    }
                }
            }
        }
        return lista;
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

        Color colorActivo = "TSP".equals(modoVisual)
                ? new Color(243, 156, 18)
                : new Color(46, 204, 113);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (int i = 0; i < n; i++) {
            Nodo origen = grafo.getCentroPorIndice(i);
            Enlace e = origen.getCabezaAdyacencia();
            while (e != null) {
                int j = grafo.getIndiceCentro(e.getDestino());
                if (j != -1 && i < j) {
                    boolean activo = estaEnTramosActivos(origen.getNombre(), e.getDestino());

                    if (activo) {
                        g2.setColor(colorActivo);
                        g2.setStroke(new BasicStroke(3.6f));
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
                    g2.setColor(new Color(30, 34, 42, 225));
                    g2.fillRoundRect(mx - w / 2, my - h / 2, w, h, 8, 8);
                    g2.setColor(activo ? colorActivo : Color.LIGHT_GRAY);
                    g2.drawString(etiqueta, mx - w / 2 + 4, my + fm.getAscent() / 2 - 1);
                }
                e = e.getSiguiente();
            }
        }

        Map<String, String> ordenPorNodo = construirMapaOrdenVisita();

        int radio = 24;
        for (int i = 0; i < n; i++) {
            String nombre = grafo.getCentroPorIndice(i).getNombre();
            boolean esParada = contieneEnLista(paradasOrdenadas, nombre);
            boolean esTransito = contieneEnLista(tramosActivos, nombre);

            g2.setColor(new Color(0, 0, 0, 75));
            g2.fillOval(coords[i].x - radio + 2, coords[i].y - radio + 3, radio * 2, radio * 2);

            if (esParada) {
                g2.setColor(colorActivo);
            } else if (esTransito) {
                g2.setColor(colorActivo.darker());
            } else {
                g2.setColor(new Color(52, 152, 219));
            }
            g2.fillOval(coords[i].x - radio, coords[i].y - radio, radio * 2, radio * 2);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(coords[i].x - radio, coords[i].y - radio, radio * 2, radio * 2);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            String siglas = nombre.substring(0, Math.min(3, nombre.length())).toUpperCase();
            g2.drawString(siglas, coords[i].x - fm.stringWidth(siglas) / 2, coords[i].y + fm.getAscent() / 2 - 2);

            int anchoNombre = fm.stringWidth(nombre);
            g2.setColor(new Color(25, 28, 34, 215));
            g2.fillRoundRect(coords[i].x - anchoNombre / 2 - 5, coords[i].y + radio + 4, anchoNombre + 10, 18, 6, 6);
            g2.setColor(Color.WHITE);
            g2.drawString(nombre, coords[i].x - anchoNombre / 2, coords[i].y + radio + 17);

            String orden = ordenPorNodo.get(nombre.toLowerCase());
            if (orden != null) {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fmOrden = g2.getFontMetrics();
                int wOrd = fmOrden.stringWidth(orden) + 10;
                g2.setColor(new Color(20, 22, 28, 235));
                g2.fillRoundRect(coords[i].x - wOrd / 2, coords[i].y - radio - 20, wOrd, 16, 8, 8);
                g2.setColor(colorActivo);
                g2.drawString(orden, coords[i].x - wOrd / 2 + 5, coords[i].y - radio - 8);
            }
        }

        dibujarLeyenda(g2, colorActivo);
    }

    private void dibujarLeyenda(Graphics2D g2, Color colorActivo) {
        String titulo = switch (modoVisual) {
            case "DIJKSTRA" ->
                "Modo: Ruta Óptima Dijkstra";
            case "TSP" ->
                "Modo: Circuito Agente Viajero (TSP)";
            default ->
                "Modo: Topología General de Red";
        };
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(titulo) + 26;

        g2.setColor(new Color(25, 28, 34, 220));
        g2.fillRoundRect(12, 10, w, 24, 10, 10);
        g2.setColor("RED".equals(modoVisual) ? new Color(52, 152, 219) : colorActivo);
        g2.fillOval(20, 17, 10, 10);
        g2.setColor(Color.WHITE);
        g2.drawString(titulo, 36, 26);
    }

    private Map<String, String> construirMapaOrdenVisita() {
        Map<String, String> mapa = new LinkedHashMap<>();
        if ("RED".equals(modoVisual) || paradasOrdenadas.isEmpty()) {
            return mapa;
        }

        for (int i = 0; i < paradasOrdenadas.size(); i++) {
            String key = paradasOrdenadas.get(i).toLowerCase();
            String etiqueta = "#" + (i + 1);
            if (mapa.containsKey(key)) {
                mapa.put(key, mapa.get(key) + " → " + etiqueta);
            } else {
                mapa.put(key, etiqueta);
            }
        }
        return mapa;
    }

    private Point[] calcularPosiciones(int n) {
        Point[] pts = new Point[n];
        int cx = getWidth() / 2;
        int cy = getHeight() / 2 + 4;
        int rx = Math.max(140, (int) (getWidth() * 0.36));
        int ry = Math.max(100, (int) (getHeight() * 0.33));

        for (int i = 0; i < n; i++) {
            double angulo = (2 * Math.PI * i / n) - Math.PI / 2;
            int x = cx + (int) (rx * Math.cos(angulo));
            int y = cy + (int) (ry * Math.sin(angulo));
            pts[i] = new Point(x, y);
        }
        return pts;
    }

    private boolean estaEnTramosActivos(String a, String b) {
        for (int i = 0; i < tramosActivos.size() - 1; i++) {
            String u = tramosActivos.get(i);
            String v = tramosActivos.get(i + 1);
            if ((u.equalsIgnoreCase(a) && v.equalsIgnoreCase(b))
                    || (u.equalsIgnoreCase(b) && v.equalsIgnoreCase(a))) {
                return true;
            }
        }
        return false;
    }

    private boolean contieneEnLista(List<String> lista, String nombre) {
        for (String s : lista) {
            if (s.equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }
}
