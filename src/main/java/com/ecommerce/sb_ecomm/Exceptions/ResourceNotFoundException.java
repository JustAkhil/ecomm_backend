package com.ecommerce.sb_ecomm.Exceptions;

public class ResourceNotFoundException extends RuntimeException{
    String resourceName;
    String fieldName;
    String field;
    Long fieldId;

    public ResourceNotFoundException(String field, String resourceName, Long fieldId) {
        super(String.format("%s not Found with %s : %d",
                resourceName, field, fieldId));
        this.field = field;
        this.resourceName = resourceName;
        this.fieldId = fieldId;
    }

    public ResourceNotFoundException(String fieldName, String resourceName, String field) {
        super(String.format("%s not Found with %s : %s",
                resourceName, field, fieldName));
        this.fieldName = fieldName;
        this.resourceName = resourceName;
        this.field = field;
    }

    public ResourceNotFoundException() {
    }
}
