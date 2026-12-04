package com.pizzify.shared.application;

public interface QueryUseCase<Q extends Query<R>, R> {
    Result<R> execute(Q query);
}
