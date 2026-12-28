package com.drug.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库连接工具类。
 * 设计要点：
 * 1. 连接参数写在 db.properties 里，不硬编码在 Java 源码中，换机器只改配置文件；
 * 2. 静态块只加载一次驱动，避免每次取连接都反射；
 * 3. 所有资源关闭方法都做 null 判断，防止连接未建立时二次抛异常掩盖原始错误。
 */
public class DBUtil {

    private static String url;
    private static String user;
    private static String password;

    static {
        try {
            Properties p = new Properties();
            // db.properties 位于 src 根目录，编译后落在 WEB-INF/classes 下
            InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            if (in == null) {
                throw new IllegalStateException("未找到 db.properties，请确认它放在 src 根目录");
            }
            p.load(in);
            in.close();

            url = p.getProperty("jdbc.url");
            user = p.getProperty("jdbc.username");
            password = p.getProperty("jdbc.password");

            // MySQL 8 的驱动类名，写全路径避免 Tomcat 下驱动注册失败
            Class.forName(p.getProperty("jdbc.driver"));
        } catch (Exception e) {
            // 静态初始化失败必须抛出，否则后面 getConnection 会报空指针，掩盖真实原因
            throw new ExceptionInInitializerError("数据库配置加载失败：" + e.getMessage());
        }
    }

    /** 获取数据库连接。调用方负责关闭。 */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** 统一释放资源。顺序必须是 ResultSet -> Statement -> Connection。 */
    public static void close(ResultSet rs, Statement st, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (st != null) {
            try { st.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}
