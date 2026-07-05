import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

import java.util.Properties;

public class HibernateUtil {
    private static SessionFactory sessionFactory;

    public static boolean connect() {
        Config config = Config.getInstance();
        try {
            Properties props = new Properties();
            props.put(Environment.DIALECT, "org.hibernate.community.dialect." + config.dbDialect + "Dialect");
            props.put(Environment.URL, config.dbUrl);
            if (!config.dbUsername.isEmpty()) props.put(Environment.USER, config.dbUsername);
            if (!config.dbPassword.isEmpty()) props.put(Environment.PASS, config.dbPassword);
            props.put(Environment.HBM2DDL_AUTO, "update");
            props.put(Environment.SHOW_SQL, "false");

            sessionFactory = new Configuration()
                    .addProperties(props)
                    .addAnnotatedClass(User.class)
                    .buildSessionFactory();

            System.out.println("  \u2705 Hibernate connected successfully (" + config.dbUrl + ")");
            return true;
        } catch (Exception e) {
            System.out.println("  \u274c Hibernate connection failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) sessionFactory.close();
    }
}
