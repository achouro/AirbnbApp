package com.projects.AirbnbApp.advice;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApiResponse<T> {

    private LocalDateTime timeStamp;
    private ApiError error;
    private T data;

    public ApiResponse(){this.timeStamp=LocalDateTime.now();}

    public ApiResponse(ApiError error){this(); this.error=error;}

    public ApiResponse(T Data){this(); this.data=data;}


}
