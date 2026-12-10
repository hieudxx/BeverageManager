package Utilities;

import java.sql.SQLException;

public class DeleteConstraintException extends RuntimeException {

    public DeleteConstraintException() {
        super("Không thể xóa vì dữ liệu đang được sử dụng ở chức năng khác!");
    }

    public static void throwIfConstraintViolation(SQLException ex) {
        String message = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        boolean foreignKeyError = ex.getErrorCode() == 547
                || "23000".equals(ex.getSQLState())
                || message.contains("reference constraint")
                || message.contains("khóa ngoại")
                || message.contains("conflicted");
        if (foreignKeyError) {
            throw new DeleteConstraintException();
        }
    }
}
