package org.example.exception;

/**
 * 找不到菜色
 */
public class DishNotFoundException extends RuntimeException{
    public DishNotFoundException(String message){super(message);}

}
