package com.franchise.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class FranchiseExceptions {

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class FranchiseNotFoundException extends RuntimeException {
        public FranchiseNotFoundException(String id) {
            super("Franquicia no encontrada con id: " + id);
        }
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class BranchNotFoundException extends RuntimeException {
        public BranchNotFoundException(String branchName) {
            super("Sucursal no encontrada: " + branchName);
        }
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class ProductNotFoundException extends RuntimeException {
        public ProductNotFoundException(String productName) {
            super("Producto no encontrado: " + productName);
        }
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    public static class DuplicateNameException extends RuntimeException {
        public DuplicateNameException(String message) {
            super(message);
        }
    }
}
