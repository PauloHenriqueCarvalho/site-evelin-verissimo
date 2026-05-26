package conexao;

import config.Env;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Conexao {

    private static final Logger LOGGER = Logger.getLogger(Conexao.class.getName());
    private static final String URL = Env.get("DB_URL");
    private static final String USER = Env.get("DB_USER");
    private static final String PASSWORD = Env.get("DB_PASSWORD");
    private static final String DRIVER = Env.getOrDefault("DB_DRIVER", "com.mysql.cj.jdbc.Driver");

    private Conexao() {
    }

    public static Connection getConn() {
        try {
            if (URL == null || USER == null || PASSWORD == null) {
                throw new IllegalStateException("Configure DB_URL, DB_USER e DB_PASSWORD no ambiente ou no arquivo .env.");
            }
            Class.forName(DRIVER);
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao conectar ao banco de dados", e);
            throw new IllegalStateException("Nao foi possivel conectar ao banco de dados.", e);
        }
    }
}
