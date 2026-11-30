package com.dearrudam.evaluation.control;

public class EvaluationNotFoundException extends RuntimeException {

    public EvaluationNotFoundException() {
        super("proposal not found");
    }
}
