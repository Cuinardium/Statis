package ar.edu.itba.pf.statis.testsupport.util;

import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentDto;

import java.util.List;

public record AssignmentSliceResponse(
        List<AssignmentDto> content,
        boolean last,
        boolean first,
        int numberOfElements,
        int size,
        int number,
        boolean empty) {
}