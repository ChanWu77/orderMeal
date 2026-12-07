package org.example.exception;

import org.example.service.MetricsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/***
 * 全域例外處理器。將各類錯誤轉為一致的json格式回應，並記錄metric
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MetricsService metricsService;

    public GlobalExceptionHandler(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @ExceptionHandler(SoldOutException.class)
    public ResponseEntity<Map<String,Object>> handleSoldOut(SoldOutException ex) {
        // 處理例外並回傳一致的JSON格式
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(body("SOLD_OUT", ex.getMessage()));
    }

    @ExceptionHandler(DishNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleNotFound(DishNotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(body("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handlerValidation(MethodArgumentNotValidException ex){
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(f->f.getField() + ":" + f.getDefaultMessage())
                .orElse("參數驗證失敗");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(body("VALIDATION_ERROR", msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleGeneric(Exception ex){
        metricsService.recordError();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(body("INTERNAL_ERROR", ex.getMessage()));
    }

    private Map<String,Object> body(String code, String message){
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("code",code);
        map.put("message",message);

        return map;
    }


}
