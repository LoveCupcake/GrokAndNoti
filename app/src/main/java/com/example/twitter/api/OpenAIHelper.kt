package com.example.twitter.api

import com.aallam.openai.api.chat.ChatCompletion
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.http.Timeout
import com.aallam.openai.client.OpenAI
import com.aallam.openai.client.OpenAIConfig
import com.aallam.openai.client.OpenAIHost
import com.aallam.openai.client.ProxyConfig
import com.aallam.openai.client.RetryStrategy
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.future
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.CompletableFuture
import kotlin.time.Duration.Companion.seconds

/**
 * Kotlin helper for Java projects to interact with OpenAI Kotlin SDK
 */
object OpenAIHelper {

    // Dedicated scope for async operations
    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * Create an OpenAI client with full options
     *
     * @param apiKey Your OpenAI API key
     * @param timeoutSeconds Connect/Socket/Request timeout in seconds
     * @param host Optional: override host
     * @param proxy Optional: Java Proxy
     * @param retry Optional: max retry count
     * @param engine Optional: Ktor HTTP engine
     * @param httpClientConfig Optional: lambda to configure HttpClient
     */
    @JvmStatic
    fun createOpenAI(
        apiKey: String,
        timeoutSeconds: Long = 60,
        host: String? = null,
        proxy: Proxy? = null,
        retry: Int? = null,
        engine: HttpClientEngine? = null,
        httpClientConfig: (HttpClientConfig<*>.() -> Unit)? = null
    ): OpenAI {

        val timeout = Timeout(
            socket = timeoutSeconds.seconds,
            connect = timeoutSeconds.seconds,
            request = timeoutSeconds.seconds
        )

        val proxyConfig = proxy?.let {
            val address = it.address()
            if (address is InetSocketAddress) {
                val proxyUrl = "http://${address.hostString}:${address.port}"
                ProxyConfig.Http(proxyUrl)
            } else {
                null
            }
        }

        val config = OpenAIConfig(
            token = apiKey,
            timeout = timeout,
            host = host?.let { OpenAIHost(it) } ?: OpenAIHost.OpenAI,
            retry = retry?.let { RetryStrategy(maxRetries = it) } ?: RetryStrategy(),
            httpClientConfig = httpClientConfig ?: {}
        )

        // Apply proxy if available using copy or builder pattern
        val finalConfig = if (proxyConfig != null) {
            OpenAIConfig(
                token = apiKey,
                timeout = timeout,
                host = host?.let { OpenAIHost(it) } ?: OpenAIHost.OpenAI,
                proxy = proxyConfig,
                retry = retry?.let { RetryStrategy(maxRetries = it) } ?: RetryStrategy(),
                httpClientConfig = httpClientConfig ?: {}
            )
        } else {
            config
        }

        return OpenAI(finalConfig)
    }



    /**
     * Async wrapper for Java to fetch chat completion
     */
    @JvmStatic
    fun fetchChatCompletion(
        openAI: OpenAI,
        request: ChatCompletionRequest
    ): CompletableFuture<ChatCompletion> {
        return scope.future {
            openAI.chatCompletion(request)
        }
    }
}