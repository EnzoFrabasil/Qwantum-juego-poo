package Modelo.Tablas;

public class TablaFaltas extends Tabla{
    //funciona como un arreglo de bits, cada posicion representa una falta, si es 1 hay falta, si es 0 no hay falta
    public TablaFaltas(){
        super(5);
    }
    @Override

    public int[] getTabla(){
        return this.tabla.clone();
    }

    public boolean setFalta(){
        if(!tablaLLena()){
            for(int i =0; i < tabla.length; i++){
                if(tabla[i]==0){
                    tabla[i] = 1;
                    return true;
                }
            }
        }
        System.out.println("Limite de faltas");
        return false;
    }

    public int calcularPenalizacion() {
        int penalizacion = 0;
        // funciona como un arreglo de bits
        for (int i = 0; i < tabla.length; i++) {
            if (tabla[i] == 1) {
                penalizacion += (i + 1); // suma la posicion ordinal
            }
        }
        return penalizacion;
    }

    @Override
    public boolean tablaLLena() {
        for (int i = 0; i < tabla.length; i++) {
            if (tabla[i] == 0) {
                return false;
            }
        }
        return true;
    }
    //COPIA EL CONTENIDO DEL ARREGLO TABLA DE OTRO OBJETO TABLAFALTA DENTRO DEL ARREGLO DE ESTE OBJETO
    public void copiarDesde(TablaFaltas otra) {
        if (otra == null) return;
        System.arraycopy(otra.tabla, 0, this.tabla, 0, this.tabla.length);
    }

}
