package common;

import domain.exceptions.DatabaseError;
import domain.exceptions.DuplicatedUsernameError;
import domain.exceptions.ForeignKeyError;

import java.sql.SQLException;

public final class JPAErrors {
    private JPAErrors() {
    }

    public static RuntimeException translate(RuntimeException exception) {
        if (exception instanceof DatabaseError
                || exception instanceof DuplicatedUsernameError
                || exception instanceof ForeignKeyError) {
            return exception;
        }

        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException && "23000".equals(sqlException.getSQLState())) {
                String message = sqlException.getMessage();
                if (message != null && message.toLowerCase().contains("username")) {
                    return new DuplicatedUsernameError(Constants.DUPLICATED_USERNAME_ERROR);
                }
                return new ForeignKeyError(Constants.DATABASE_ERROR);
            }
        }
        return new DatabaseError(Constants.DATABASE_ERROR);
    }
}
