package com.dazayamil.salemanagementapi.exception;

public class SaleNotEditableException extends RuntimeException{
    public SaleNotEditableException(){
        super("Only COMPLETED sales can be modified");
    }
}
