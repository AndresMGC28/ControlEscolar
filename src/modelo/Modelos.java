package modelo;

/** Clases sencillas de datos (también se usan directo en los JComboBox). */
public final class Modelos {

    private Modelos() {}

    public static class Carrera {
        public final int id;
        public final String clave, nombre;
        public Carrera(int id, String clave, String nombre) { this.id = id; this.clave = clave; this.nombre = nombre; }
        @Override public String toString() { return clave + " - " + nombre; }
    }

    public static class Grupo {
        public final int id, semestre, idCarrera, total;
        public final String nombre, clave;
        public Grupo(int id, String nombre, int semestre, int idCarrera, String clave, int total) {
            this.id = id; this.nombre = nombre; this.semestre = semestre;
            this.idCarrera = idCarrera; this.clave = clave; this.total = total;
        }
        @Override public String toString() { return nombre + " (" + clave + ")"; }
    }

    public static class Materia {
        public final int id, semestre, creditos, idCarrera;
        public final String nombre;
        public Materia(int id, String nombre, int semestre, int creditos, int idCarrera) {
            this.id = id; this.nombre = nombre; this.semestre = semestre; this.creditos = creditos; this.idCarrera = idCarrera;
        }
        @Override public String toString() { return nombre + " (sem. " + semestre + ")"; }
    }
}
