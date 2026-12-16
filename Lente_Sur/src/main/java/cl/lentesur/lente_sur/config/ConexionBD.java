package cl.lentesur.lente_sur.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final String WALLET_DIR = "C:\\Users\\miche\\Downloads\\Wallet_unidad3";
    private static final String TNS_ALIAS = "unidad3_high";
    private static final String URL = "jdbc:oracle:thin:@" + TNS_ALIAS;

    private static final String USUARIO = "admin";
    private static final String CONTRASENA = "Apex.duoc.2026";

    static {
        configurarWallet();
    }

    private ConexionBD() {
    }

    private static void configurarWallet() {
        Path walletPath = Path.of(WALLET_DIR);
        if (!Files.isDirectory(walletPath)) {
            throw new IllegalStateException("No existe la carpeta del Wallet en: " + walletPath);
        }

        System.setProperty("oracle.net.tns_admin", walletPath.toString());
        System.setProperty("TNS_ADMIN", walletPath.toString());
        System.setProperty("oracle.net.wallet_location", walletPath.toString());
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de Oracle (ojdbc11).", e);
        }

        Properties props = new Properties();
        props.setProperty("user", USUARIO);
        props.setProperty("password", CONTRASENA);
        props.setProperty("oracle.net.ssl_server_dn_match", "true");

        return DriverManager.getConnection(URL, props);
    }
}