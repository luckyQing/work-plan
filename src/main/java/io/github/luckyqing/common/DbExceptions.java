package io.github.luckyqing.common;

import org.springframework.dao.DuplicateKeyException;

import java.sql.SQLException;

/**
 * 数据库异常判断工具
 */
public final class DbExceptions {

    /** MySQL 唯一键冲突错误码：Duplicate entry ... for key ... */
    private static final int MYSQL_DUPLICATE_ENTRY = 1062;

    private DbExceptions() {
    }

    /**
     * 是否为唯一键冲突。
     * 经 ShardingSphere 数据源时，Spring 不一定能把 MySQL 1062 转成 DuplicateKeyException，
     * 可能只是 DataIntegrityViolationException，所以同时沿异常链检查 MySQL 错误码
     */
    public static boolean isDuplicateKey(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof DuplicateKeyException) {
                return true;
            }
            if (t instanceof SQLException && ((SQLException) t).getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
                return true;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return false;
    }

    /** 取异常链最底层的消息，用于日志 */
    public static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage();
    }
}
