package com.prooflayer.ai;

public interface AiProvider {

    <T> T generateStructured(AiOperation operation, Object input, Class<T> outputType);
}
