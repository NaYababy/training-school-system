package dev.langchain4j.model.openai.internal;

import dev.langchain4j.http.client.HttpClient;
import dev.langchain4j.http.client.HttpRequest;

import java.util.function.Consumer;

/**
 * 请求执行器
 * 可用于同步、异步或流式请求。
 *
 * @param <Response> the type of the response
 */
class RequestExecutor<Response> implements SyncOrAsyncOrStreaming<Response> {

    private final HttpClient httpClient;
    private final HttpRequest httpRequest;
    private final HttpRequest streamingHttpRequest;
    private final Class<Response> responseClass;

    /**智谱API URL*/
    private final static String ZHI_PU_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";

    RequestExecutor(HttpClient httpClient,
                    HttpRequest httpRequest,
                    Class<Response> responseClass
    ) {
        this.httpClient = httpClient;
        this.httpRequest = httpRequest;
        this.streamingHttpRequest = null;
        this.responseClass = responseClass;
    }

    RequestExecutor(HttpClient httpClient,
                    HttpRequest httpRequest,
                    HttpRequest streamingHttpRequest,
                    Class<Response> responseClass
    ) {
        this.httpClient = httpClient;
        this.httpRequest = httpRequest;
        this.streamingHttpRequest = streamingHttpRequest;
        this.responseClass = responseClass;
    }

    @Override
    public Response execute() {
        return executeRaw().parsedResponse();
    }

    @Override
    public ParsedAndRawResponse<Response> executeRaw() {
        SyncRequestExecutor<Response> executor = new SyncRequestExecutor<>(httpClient, httpRequest, responseClass);
        return executor.execute();
    }

    @Override
    public AsyncResponseHandling onResponse(Consumer<Response> responseHandler) {
        throw new UnsupportedOperationException();
    }

    @Override
    public StreamingResponseHandling onPartialResponse(Consumer<Response> handler) {
        return onRawPartialResponse(parsedAndRawResponse -> handler.accept(parsedAndRawResponse.parsedResponse()));
    }

    @Override
    public StreamingResponseHandling onRawPartialResponse(Consumer<ParsedAndRawResponse<Response>> handler) {
        // 获取请求URL
        String url = streamingHttpRequest.url();
        // 判断请求URL采用不同的流式请求执行器
        if (url.equals(ZHI_PU_API_URL)){
            // 创建智谱流式请求执行器
            return new ZhiPuStreamingRequestExecutor<>(httpClient, streamingHttpRequest, responseClass).onPartialResponse(handler);
        }else {
            // 创建默认的流式请求执行器
            StreamingRequestExecutor<Response> executor = new StreamingRequestExecutor<>(httpClient, streamingHttpRequest, responseClass);
            return executor.onPartialResponse(handler);
        }
    }
}
