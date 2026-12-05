import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BancoCinema {
    private static final String URL = "jdbc:mysql://localhost:3306/cinema?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String SENHA = "";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static void inicializarBanco() {
        String sqlSessoes = """
            CREATE TABLE IF NOT EXISTS sessoes (
                id INT AUTO_INCREMENT PRIMARY KEY,
                filme VARCHAR(120) NOT NULL,
                horario VARCHAR(30) NOT NULL,
                sala VARCHAR(50) NOT NULL,
                preco_ingresso DOUBLE NOT NULL DEFAULT 30.00,
                linhas INT NOT NULL DEFAULT 11,
                colunas INT NOT NULL DEFAULT 11
            );
            """;

        String sqlReservas = """
            CREATE TABLE IF NOT EXISTS reservas (
                id INT AUTO_INCREMENT PRIMARY KEY,
                sessao_id INT NOT NULL,
                linha INT NOT NULL,
                coluna INT NOT NULL,
                valor_pago DOUBLE NOT NULL,
                UNIQUE(sessao_id, linha, coluna),
                FOREIGN KEY (sessao_id) REFERENCES sessoes(id)
            );
            """;

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlSessoes);
            stmt.execute(sqlReservas);
        } catch (SQLException e) {
            System.out.println("Erro ao inicializar o banco MySQL: " + e.getMessage());
        }
    }

    public static int buscarOuCriarSessaoId(String filme, String horario, String sala,
                                            double preco, int linhas, int colunas) {
        String selectSql = """
            SELECT id FROM sessoes
            WHERE filme = ? AND horario = ? AND sala = ?;
            """;

        String insertSql = """
            INSERT INTO sessoes (filme, horario, sala, preco_ingresso, linhas, colunas)
            VALUES (?, ?, ?, ?, ?, ?);
            """;

        try (Connection conn = conectar()) {
            try (PreparedStatement selectPs = conn.prepareStatement(selectSql)) {
                selectPs.setString(1, filme);
                selectPs.setString(2, horario);
                selectPs.setString(3, sala);
                ResultSet rs = selectPs.executeQuery();
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

            try (PreparedStatement insertPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertPs.setString(1, filme);
                insertPs.setString(2, horario);
                insertPs.setString(3, sala);
                insertPs.setDouble(4, preco);
                insertPs.setInt(5, linhas);
                insertPs.setInt(6, colunas);
                insertPs.executeUpdate();

                ResultSet keys = insertPs.getGeneratedKeys();
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar ou criar sessão no MySQL: " + e.getMessage());
        }
        return -1;
    }

    public static boolean salvarReserva(int sessaoId, int linha, int coluna, double valorPago) {
        String sql = """
            INSERT INTO reservas (sessao_id, linha, coluna, valor_pago)
            VALUES (?, ?, ?, ?);
            """;

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessaoId);
            ps.setInt(2, linha);
            ps.setInt(3, coluna);
            ps.setDouble(4, valorPago);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao salvar reserva no MySQL: " + e.getMessage());
            return false;
        }
    }

    public static boolean removerReserva(int sessaoId, int linha, int coluna) {
        String sql = """
            DELETE FROM reservas
            WHERE sessao_id = ? AND linha = ? AND coluna = ?;
            """;

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessaoId);
            ps.setInt(2, linha);
            ps.setInt(3, coluna);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao remover reserva no MySQL: " + e.getMessage());
            return false;
        }
    }

    public static List<String[]> carregarReservas(int sessaoId) {
        List<String[]> lista = new ArrayList<>();
        String sql = """
            SELECT linha, coluna, valor_pago
            FROM reservas
            WHERE sessao_id = ?;
            """;

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessaoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new String[]{
                        String.valueOf(rs.getInt("linha")),
                        String.valueOf(rs.getInt("coluna")),
                        String.valueOf(rs.getDouble("valor_pago"))
                });
            }
        } catch (SQLException e) {
            System.out.println("Erro ao carregar reservas do MySQL: " + e.getMessage());
        }
        return lista;
    }
}