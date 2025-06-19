package ar.edu.itba.pf.statis.testsupport.util;

import java.util.List;

public record SliceResponse<T>(
        List<T> content,
        boolean last,
        boolean first,
        int numberOfElements,
        int size,
        int number,
        boolean empty) {
}
