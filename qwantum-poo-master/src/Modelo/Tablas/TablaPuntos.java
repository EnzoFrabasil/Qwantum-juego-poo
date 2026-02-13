package Modelo.Tablas;

public class TablaPuntos extends Tabla {

    private static final int TOTAL_ELEMENTOS = 6;
    private static final int MAYORES = 4; // Los primeros 4 son mayores
    private static final int MENORES = 2; // Los ultimos 2 son menores

    private int[] tablaMayores = new int[MAYORES];
    private int[] tablaMenores = new int[MENORES];

    public TablaPuntos() {
        super(TOTAL_ELEMENTOS); // la tabla de mayores + menores se encuentra aca
    }

    public boolean puedeInsertarMayores(int valor) {

        // el primero siempre valido
        if (tablaMayores[0] == 0) return true;

        // recorrer buscando el primer lugar vacio
        for (int i = 1; i < MAYORES; i++) {

            // si el lugar esta vacio, valida contra el anterior
            if (tablaMayores[i] == 0) {
                return valor > tablaMayores[i - 1];
            }
            // si no esta vacio, seguir buscando
        }
        // no queda espacio
        return false;
    }

    public boolean puedeInsertarMenores(int valor) {

        // insertar en menores 1
        if (tablaMenores[0] == 0) {
            int mayor4 = tablaMayores[MAYORES - 1];
            if (mayor4 == 0) return false;            // no existe Mayor 4to
            return valor < mayor4;                    // debe ser menor que el 4to mayor
        }
        // insertar en m2
        if (tablaMenores[1] == 0) {
            return valor < tablaMenores[0];           // Debe ser menor que m1
        }
        // Menores llenos
        return false;
    }

    public boolean agregarPuntos(int valor) {

        if (valor <= 0) return false;

        // 1) Intentar mayores
        if (puedeInsertarMayores(valor)) {
            insertarEnMayores(valor);
            return true;
        }

        // 2) Intentar menores
        if (puedeInsertarMenores(valor)) {
            insertarEnMenores(valor);
            return true;
        }

        return false;
    }


    private void insertarEnMayores(int valor) {
        for (int i = 0; i < MAYORES; i++) {
            if (tablaMayores[i] == 0) {
                tablaMayores[i] = valor;
                tabla[i] = valor;
                return;
            }
        }
    }

    private void insertarEnMenores(int valor) {
        // Insertar en m1
        if (tablaMenores[0] == 0) {
            tablaMenores[0] = valor;
            tabla[MAYORES] = valor;
            return;
        }

        // Insertar en m2
        if (tablaMenores[1] == 0) {
            tablaMenores[1] = valor;
            tabla[MAYORES + 1] = valor;
        }
    }

    @Override
    public boolean tablaLLena() {
        for (int i = 0; i < tabla.length; i++) {
            if (tabla[i] == 0) {
                return false; // Si hay alguna posicion vacia, la tabla no esta llena
            }
        }
        return true; // Si no hay posiciones vacias, la tabla esta llena
    }
    //COPIA EL CONTENIDO DEL ARREGLO TABLA DE OTRO OBJETO TABLAPUNTOS DENTRO DEL ARREGLO DE ESTE OBJETO
    public void copiarDesde(TablaPuntos otra) {
        if (otra == null) return;

        System.arraycopy(otra.tabla, 0, this.tabla, 0, this.tabla.length);

        // reconstruir tablas derivadas
        for (int i = 0; i < MAYORES; i++) tablaMayores[i] = this.tabla[i];
        for (int i = 0; i < MENORES; i++) tablaMenores[i] = this.tabla[MAYORES + i];
    }

}