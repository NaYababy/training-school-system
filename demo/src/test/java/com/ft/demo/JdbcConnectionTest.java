package com.ft.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@SpringBootTest
class JdbcConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void testJdbcConnection() {
        System.out.println("========== JDBC 连接测试开始 ==========");
        System.out.println("DataSource 类型: " + dataSource.getClass().getName());

        try {
            System.out.println("尝试获取数据库连接...");
            try (Connection connection = dataSource.getConnection()) {
                System.out.println("数据库连接成功!");
                System.out.println("数据库产品名称: " + connection.getMetaData().getDatabaseProductName());
                System.out.println("数据库产品版本: " + connection.getMetaData().getDatabaseProductVersion());
                System.out.println("JDBC URL: " + connection.getMetaData().getURL());
                System.out.println("用户名: " + connection.getMetaData().getUserName());
                System.out.println("连接是否有效: " + !connection.isClosed());

                System.out.println("========== JDBC 连接测试成功 ==========");
            }
        } catch (SQLException e) {
            System.err.println("========== JDBC 连接测试失败 ==========");
            System.err.println("SQLException 错误信息: " + e.getMessage());
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("ErrorCode: " + e.getErrorCode());
            System.err.println("详细堆栈跟踪:");
            e.printStackTrace();
            throw new RuntimeException("数据库连接失败", e);
        }
    }

    @Test
    void testConnectionProperties() {
        System.out.println("========== 连接属性检查 ==========");
        System.out.println("DataSource: " + dataSource);
        System.out.println("toString: " + dataSource.toString());

        if (dataSource instanceof com.zaxxer.hikari.HikariDataSource) {
            com.zaxxer.hikari.HikariDataSource hikariDS = (com.zaxxer.hikari.HikariDataSource) dataSource;
            System.out.println("HikariCP 配置:");
            System.out.println("  - JDBC URL: " + hikariDS.getJdbcUrl());
            System.out.println("  - 用户名: " + hikariDS.getUsername());
            System.out.println("  - 驱动类名: " + hikariDS.getDriverClassName());
            System.out.println("  - 最大连接数: " + hikariDS.getMaximumPoolSize());
            System.out.println("  - 最小空闲连接: " + hikariDS.getMinimumIdle());
            System.out.println("  - 连接超时: " + hikariDS.getConnectionTimeout() + "ms");
            System.out.println("  - 空闲超时: " + hikariDS.getIdleTimeout() + "ms");
            System.out.println("  - 连接超时: " + hikariDS.getConnectionTimeout() + "ms");
        }
        System.out.println("========== 连接属性检查完成 ==========");
    }
}