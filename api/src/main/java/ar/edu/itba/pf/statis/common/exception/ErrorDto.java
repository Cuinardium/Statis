package ar.edu.itba.pf.statis.common.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Collections;
import java.util.Map;

@Data
@AllArgsConstructor
public class ErrorDto {

    public ErrorDto(String code, String message) {
        this.code = code;
        this.message = message;
        this.details = Collections.emptyMap();
    }

    private String code;
    private String message;
    private Map<String, String> details;
}
