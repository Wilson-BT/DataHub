 package com.dpline.api.config;


 import com.dpline.api.enums.StatusEnum;
 import lombok.Data;
 import java.io.Serializable;
 import java.util.Objects;

 import static com.dpline.api.enums.StatusEnum.SUCCESS;
 import static com.dpline.common.Constants.DEFAULT_SUCCESS_MESSAGE;
 import static com.dpline.common.Constants.DEFAULT_SYSTEM_ERROR_MESSAGE;

 @Data
 public class Result<T> implements Serializable {
   private static final long serialVersionUID = 1L;

   private int code;
   private String msg;
   private T data;

   public static <T> Result<T> success(T data) {
     Result<T> result = new Result<>();
     result.setCode(SUCCESS.getCode());
     result.setMsg(SUCCESS.getMsg());
     result.setData(data);
     return result;
   }

     public static <T> Result<T> success() {
         Result<T> result = new Result<>();
         result.setCode(SUCCESS.getCode());
         result.setMsg(SUCCESS.getMsg());
         result.setData(null);
         return result;
     }
   public static <T> Result<T> success(StatusEnum statusEnum, T data) {
     Result<T> result = new Result<>();
     result.setCode(statusEnum.getCode());
     result.setMsg(Objects.isNull(statusEnum.getMsg()) ? DEFAULT_SUCCESS_MESSAGE : statusEnum.getMsg());
     result.setData(data);
     return result;
   }
   
   public static <T> Result<T> error(StatusEnum statusEnum) {
     Result<T> result = new Result<>();
     result.setCode(statusEnum.getCode());
     result.setMsg(Objects.isNull(statusEnum.getMsg()) ? DEFAULT_SYSTEM_ERROR_MESSAGE : statusEnum.getMsg());
     return result;
   }

 }