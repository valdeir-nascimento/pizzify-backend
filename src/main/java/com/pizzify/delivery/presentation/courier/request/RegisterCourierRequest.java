package com.pizzify.delivery.presentation.courier.request;

import com.pizzify.delivery.application.courier.register.RegisterCourierCommand;

public record RegisterCourierRequest(String name, String phone) {

    public RegisterCourierCommand from() {
        return new RegisterCourierCommand(name, phone);
    }
}
