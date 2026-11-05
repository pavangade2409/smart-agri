package com.agri.auth.messaging;

public interface SmsSender {

    void send(String phone, String message);
}
