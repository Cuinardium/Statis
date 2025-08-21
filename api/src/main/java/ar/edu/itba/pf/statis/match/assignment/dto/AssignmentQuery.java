package ar.edu.itba.pf.statis.match.assignment.dto;

import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** AssignmentQuery */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentQuery {

    @Positive(message = "userId must be a positive number")
    private Long userId;
}