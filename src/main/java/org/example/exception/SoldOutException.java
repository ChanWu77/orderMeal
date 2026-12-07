package org.example.exception;

/***
 * 庫存不足例外
 */
public class SoldOutException extends RuntimeException{
    public SoldOutException(String message){
        super(message);
    }
}
