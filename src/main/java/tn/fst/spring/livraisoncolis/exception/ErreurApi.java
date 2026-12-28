package tn.fst.spring.livraisoncolis.exception;

import java.time.LocalDateTime;

public record ErreurApi(int status, String message, LocalDateTime date) {

    public static ErreurApi de(int status, String message) {
        return new ErreurApi(status, message, LocalDateTime.now());
    }
}
