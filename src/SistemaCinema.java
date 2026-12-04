import java.util.Scanner;

public class SistemaCinema {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Matriz de 5 linhas e 5 colunas para o cinema (0 = Livre, 1 = Ocupado)
        int[][] assentos = new int[11][11];

        int opcao;

        //Menu
        do {
            System.out.println("\n===== BILHETERIA CINEMA =====");
            System.out.println("1. Exibir Mapa de Assentos");
            System.out.println("2. Reservar Assento");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opcao: ");

            opcao = scanner.nextInt();

            switch (opcao) {
                case 1:
                    exibirMapa(assentos);
                    break;
                case 2:
                    reservarAssento(assentos, scanner);
                    break;
                case 0:
                    System.out.println("Encerrando o sistema. Obrigado por utilizar!");
                    break;
                default:
                    System.out.println("Opcao invalida! Tente novamente.");
            }

        } while (opcao != 0);

        scanner.close();
    }

    //Método para exibir o mapa de assentos formatado
    public static void exibirMapa(int[][] matriz) {
        System.out.println("\n--- MAPA DE ASSENTOS (. = Livre | X = Ocupado) ---");
        System.out.print("   ");
        for (int i = 0; i < matriz.length; i++) {
            System.out.print( "C" + i + "  "); //Coluna
        }
        System.out.println();

        for (int i = 0; i < matriz.length; i++) {  //Linha
            if (i > 9){
                System.out.print( "L" + i);
            }
            else{
                System.out.print( "L" + i + " ");
            }
            for (int j = 0; j < matriz[i].length; j++) {
                if (matriz[i][j] == 0) {
                    System.out.print(" .  "); // Livre
                } else {
                    System.out.print(" X  "); // Ocupado
                }
            }
            System.out.println();
        }
    }

    // Método para realizar a reserva de um assento
    public static void reservarAssento(int[][] matriz, Scanner scanner) {
        System.out.println("\n--- RESERVA DE ASSENTO ---");
        System.out.print("Digite o numero da linha (0 a 8): ");
        int linha = scanner.nextInt();

        System.out.print("Digite o numero da coluna (0 a 8): ");
        int coluna = scanner.nextInt();

        // Validação corporativa básica: verificar se a posição existe e está livre
        if (linha >= 0 && linha < matriz.length && coluna >= 0 && coluna < matriz[0].length) {
            if (matriz[linha][coluna] == 0) {
                matriz[linha][coluna] = 1; // Ocupa o assento
                System.out.println("Sucesso! Assento reservado com sucesso.");
            } else {
                System.out.println("Erro: Este assento ja esta ocupado! Escolha outro.");
            }
        } else {
            System.out.println("Erro: Coordenadas invalidas! O cinema possui linhas e colunas de 0 a 4.");
        }
    }
}