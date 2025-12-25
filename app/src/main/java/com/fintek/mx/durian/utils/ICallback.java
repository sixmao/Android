package com.fintek.mx.durian.utils;

/**
 * Common callback for asynchronous operation.
 *
 * @param <RESULT>
 */
public interface ICallback<RESULT> {

    void onResult(RESULT result);

    void onError(Throwable error);

}
