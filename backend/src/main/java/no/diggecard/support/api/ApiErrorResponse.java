package no.diggecard.support.api;

public record ApiErrorResponse(int status, String error, String message, String field) { }
