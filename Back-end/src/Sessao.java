import java.util.Scanner;

public class Sessao {
    private int id;
    private String filme;
    private String horario;
    private String sala;
    private double precoIngresso;
    private Assento[][] mapaAssentos;

    public Sessao(String filme, String horario, String sala, double precoIngresso, int linhas, int colunas) {
        this.filme = filme;
        this.horario = horario;
        this.sala = sala;
        this.precoIngresso = precoIngresso;
        this.mapaAssentos = new Assento[linhas][colunas];

        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                mapaAssentos[i][j] = new Assento(i, j);
            }
        }

        this.id = BancoCinema.buscarOuCriarSessaoId(filme, horario, sala, precoIngresso, linhas, colunas);
        carregarReservasSalvas();
    }

    private void carregarReservasSalvas() {
        if (this.id == -1) return;

        for (String[] dados : BancoCinema.carregarReservas(this.id)) {
            int l = Integer.parseInt(dados[0]);
            int c = Integer.parseInt(dados[1]);
            double valor = Double.parseDouble(dados[2]);

            if (l >= 0 && l < mapaAssentos.length && c >= 0 && c < mapaAssentos[0].length) {
                mapaAssentos[l][c].reservar(valor);
            }
        }
    }

    public String getDescricao() {
        return filme + " - " + horario + " (" + sala + ") | R$ " + String.format("%.2f", precoIngresso);
    }

    public void menuAssentos(Scanner scanner) {
        int opcao;

        do {
            System.out.println("\n===== " + getDescricao() + " =====");
            System.out.println("1. Exibir Mapa de Assentos");
            System.out.println("2. Reservar Assento");
            System.out.println("3. Cancelar Reserva");
            System.out.println("4. Resumo da Sessao");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            opcao = scanner.nextInt();

            switch (opcao) {
                case 1:
                    exibirMapa();
                    break;
                case 2:
                    reservarAssento(scanner);
                    break;
                case 3:
                    cancelarReserva(scanner);
                    break;
                case 4:
                    exibirResumo();
                    break;
                case 0:
                    System.out.println("Voltando ao menu principal...");
                    break;
                default:
                    System.out.println("Opcao invalida! Tente novamente.");
            }
        } while (opcao != 0);
    }

    public void exibirMapa() {
        int totalLinhas = mapaAssentos.length;
        int totalColunas = mapaAssentos[0].length;

        System.out.println("\n--- MAPA DE ASSENTOS ([ ] = Livre | [X] = Ocupado) ---");
        System.out.printf("%-5s", "");
        for (int j = 0; j < totalColunas; j++) {
            System.out.printf("%-5s", "C" + j);
        }
        System.out.println();

        for (int i = 0; i < totalLinhas; i++) {
            System.out.printf("%-5s", "L" + i);
            for (int j = 0; j < totalColunas; j++) {
                String marcador = mapaAssentos[i][j].isOcupado() ? "[X]" : "[ ]";
                System.out.printf("%-5s", marcador);
            }
            System.out.println();
        }
    }

    public void reservarAssento(Scanner scanner) {
        int maxLinha = mapaAssentos.length - 1;
        int maxColuna = mapaAssentos[0].length - 1;

        System.out.println("\n--- RESERVA DE ASSENTO ---");
        System.out.print("Digite o numero da linha (0 a " + maxLinha + "): ");
        int linha = scanner.nextInt();

        System.out.print("Digite o numero da coluna (0 a " + maxColuna + "): ");
        int coluna = scanner.nextInt();

        if (linha >= 0 && linha <= maxLinha && coluna >= 0 && coluna <= maxColuna) {
            Assento escolhido = mapaAssentos[linha][coluna];
            if (!escolhido.isOcupado()) {
                System.out.println("Tipo de ingresso: 1 - Inteira | 2 - Meia-entrada");
                System.out.print("Escolha: ");
                int tipo = scanner.nextInt();

                double valorFinal = (tipo == 2) ? precoIngresso / 2.0 : precoIngresso;

                if (this.id != -1) {
                    if (BancoCinema.salvarReserva(this.id, linha, coluna, valorFinal)) {
                        escolhido.reservar(valorFinal);
                        System.out.println("Sucesso! Assento " + escolhido.getCodigo() +
                                " reservado por R$ " + String.format("%.2f", valorFinal) + ".");
                    }
                } else {
                    escolhido.reservar(valorFinal);
                    System.out.println("Aviso: reservado apenas na memória (sem ID no banco).");
                }
            } else {
                System.out.println("Erro: O assento " + escolhido.getCodigo() + " ja esta ocupado!");
            }
        } else {
            System.out.println("Erro: Coordenadas invalidas!");
        }
    }

    public void cancelarReserva(Scanner scanner) {
        int maxLinha = mapaAssentos.length - 1;
        int maxColuna = mapaAssentos[0].length - 1;

        System.out.println("\n--- CANCELAR RESERVA ---");
        System.out.print("Digite o numero da linha (0 a " + maxLinha + "): ");
        int linha = scanner.nextInt();

        System.out.print("Digite o numero da coluna (0 a " + maxColuna + "): ");
        int coluna = scanner.nextInt();

        if (linha >= 0 && linha <= maxLinha && coluna >= 0 && coluna <= maxColuna) {
            Assento escolhido = mapaAssentos[linha][coluna];
            if (escolhido.isOcupado()) {
                if (this.id != -1) {
                    if (BancoCinema.removerReserva(this.id, linha, coluna)) {
                        escolhido.cancelarReserva();
                        System.out.println("Reserva do assento " + escolhido.getCodigo() + " cancelada com sucesso.");
                    }
                } else {
                    escolhido.cancelarReserva();
                    System.out.println("Reserva cancelada na memória.");
                }
            } else {
                System.out.println("Esse assento ja esta livre.");
            }
        } else {
            System.out.println("Erro: Coordenadas invalidas!");
        }
    }

    public void exibirResumo() {
        int livres = 0;
        int ocupados = 0;
        double totalArrecadado = 0.0;

        for (Assento[] linhaAssentos : mapaAssentos) {
            for (Assento assento : linhaAssentos) {
                if (assento.isOcupado()) {
                    ocupados++;
                    totalArrecadado += assento.getValorPago();
                } else {
                    livres++;
                }
            }
        }

        System.out.println("\n--- RESUMO DA SESSAO ---");
        System.out.println("Assentos livres: " + livres);
        System.out.println("Assentos ocupados: " + ocupados);
        System.out.println("Total arrecadado: R$ " + String.format("%.2f", totalArrecadado));
    }
}