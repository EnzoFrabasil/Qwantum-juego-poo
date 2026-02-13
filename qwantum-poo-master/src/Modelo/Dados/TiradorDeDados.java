package Modelo.Dados;

public class TiradorDeDados {
    //clase encarga de administrar los dados
    private Dado[] dados;
    private CaraDado[] resultadosDados;//resultados de los dados

    public TiradorDeDados() {
        this.dados = new Dado[7];         // Inicializa el arreglo de dados
        this.resultadosDados = new CaraDado[7]; // Inicializa los resultados de la tirada

        for (int i = 0; i < dados.length - 1; i++) {
            this.dados[i] = new Dado();   // Inicializa los dados normales
        }
        this.dados[dados.length - 1] = new DadoBlanco(); // El ultimo dado es blanco

    }

    public void tirarDados() {
        CaraDado[] tirada = new CaraDado[dados.length];
        for (int i = 0; i < dados.length; i++) {
            tirada[i] = dados[i].tirarDado();  // Guarda el resultado de cada dado
        }
        this.resultadosDados = tirada;
    }

    //metodo interno para el modelo.
    public CaraDado[] getResultadoDados(){
        return resultadosDados.clone();
    }

    // metodo seguro para la vista.
    public int[][] getResultadoDadosSeguro() {
        int[][] matriz = new int[resultadosDados.length][2];

        for (int i = 0; i < resultadosDados.length; i++) {
            matriz[i][0] = resultadosDados[i].getColorOrdinal();
            matriz[i][1] = resultadosDados[i].getValor();
        }

        return matriz;
    }
}

