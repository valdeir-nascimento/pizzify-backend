package com.pizzify.shared.application;

public interface CommandUseCase<C extends Command<R>, R> {
    Result<R> execute(C command);
}
