import java.util.Scanner;

public class SistemaCinema {
    public static void main(String[] args) {
        BancoCinema.inicializarBanco();

        Scanner scanner = new Scanner(System.in);

        Sessao sessaoBatman = new Sessao("The Batman", "19:30", "Sala 01", 32.00, 11, 11);
        Sessao sessaoDune = new Sessao("Dune 2", "21:15", "Sala 02", 28.00, 11, 11);

        int opcao;

        do {
            System.out.println("\n=== Cine One ===");
            System.out.println("Selecione a sessao:");
            System.out.println("1. " + sessaoBatman.getDescricao());
            System.out.println("2. " + sessaoDune.getDescricao());
            System.out.println("0. Sair");
            System.out.print("Escolha uma opcao: ");

            opcao = scanner.nextInt();

            switch (opcao) {
                case 1:
                    sessaoBatman.menuAssentos(scanner);
                    break;
                case 2:
                    sessaoDune.menuAssentos(scanner);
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
}