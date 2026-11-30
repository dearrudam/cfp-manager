package com.dearrudam.evaluation.control;

public class EvaluationForbiddenException extends RuntimeException {

    public EvaluationForbiddenException() {
        super("forbidden");
    }
}
