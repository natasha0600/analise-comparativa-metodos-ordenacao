import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AnaliseOrdenacao {

    public static long executarBubbleSort(int[] vetorOriginal) {
        int[] vetor = vetorOriginal.clone();

        // tempo em NANOSSEGUNDOS
        long inicio = System.nanoTime();

        int aux;
        for (int i = 0; i < vetor.length; i++) {
            for (int j = i + 1; j < vetor.length; j++) {
                if (vetor[i] > vetor[j]) {
                    aux = vetor[j];
                    vetor[j] = vetor[i];
                    vetor[i] = aux;
                }
            }
        }
        long fim = System.nanoTime();
        return (fim - inicio); // Retorna o tempo em nanossegundos
    }

    public static void main(String[] args) {
        String caminhoJson = "arrays.json";

        try (FileReader reader = new FileReader(caminhoJson)) {
            JSONObject jsonCompleto = new JSONObject(new JSONTokener(reader));

            // tamamhos
            String[] tamanhos = {"128", "256", "512", "1024", "2048", "4096", "65536"};

            // cenarios
            String[] cenarios = {"crescente", "decrescente", "aleatorio_sem_repeticao", "aleatorio_com_repeticao"};

            for (String tamanho : tamanhos) {
                if (!jsonCompleto.has(tamanho)) continue;

                JSONObject dadosTamanho = jsonCompleto.getJSONObject(tamanho);
                System.out.println("\n================ TAMANHO N = " + tamanho + " ================");

                for (String cenario : cenarios) {
                    if (!dadosTamanho.has(cenario)) continue;

                    JSONArray jsonArray = dadosTamanho.getJSONArray(cenario);
                    int[] arrayOriginal = new int[jsonArray.length()];
                    for (int i = 0; i < jsonArray.length(); i++) {
                        arrayOriginal[i] = jsonArray.getInt(i);
                    }

                    // 1. Executa 10 vezes e armazena os tempos
                    long[] tempos = new long[10];
                    for (int k = 0; k < 10; k++) {
                        tempos[k] = executarBubbleSort(arrayOriginal);
                    }

                    // 2. Processa a estatística
                    calcularMediaEstatistica(tempos, cenario);
                }
            }

        } catch (Exception e) {
            System.err.println("Erro ao processar o arquivo JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Método que faz o cálculo solicitado
    private static void calcularMediaEstatistica(long[] tempos, String cenario) {
        int n = tempos.length;

        // Cálculo da média inicial
        double soma = 0;
        for (long t : tempos) soma += t;
        double mediaInicial = soma / n;

        // Cálculo da variância da amostra (n - 1)
        double somaVariancia = 0;
        for (long t : tempos) {
            somaVariancia += Math.pow(t - mediaInicial, 2);
        }
        double variancia = somaVariancia / (n - 1);

        // Cálculo do Desvio Padrão
        double desvioPadrao = Math.sqrt(variancia);

        // Filtrar valores fora do intervalo (Média ± Desvio Padrão)
        double limiteInferior = mediaInicial - desvioPadrao;
        double limiteSuperior = mediaInicial + desvioPadrao;

        List<Long> temposValidos = new ArrayList<>();
        double somaValidos = 0;

        for (long t : tempos) {
            if (t >= limiteInferior && t <= limiteSuperior) {
                temposValidos.add(t);
                somaValidos += t;
            }
        }

        double mediaFinal = somaValidos / temposValidos.size();

        
        System.out.printf("Cenário: %-25s -> Média Final: %.2f ns (Valores utilizados: %d de 10)%n",
                cenario, mediaFinal, temposValidos.size());
    }
}