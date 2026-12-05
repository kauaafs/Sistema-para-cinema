public class Assento {
    private int linha;
    private int coluna;
    private boolean ocupado;
    private double valorPago;

    public Assento(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
        this.ocupado = false;
        this.valorPago = 0.0;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public double getValorPago() {
        return valorPago;
    }

    public void reservar(double valor) {
        this.ocupado = true;
        this.valorPago = valor;
    }

    public void cancelarReserva() {
        this.ocupado = false;
        this.valorPago = 0.0;
    }

    public String getCodigo() {
        return "L" + linha + "C" + coluna;
    }
}