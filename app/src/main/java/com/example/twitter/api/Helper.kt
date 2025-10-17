package com.example.twitter.api

import com.aallam.openai.api.http.Timeout
import com.aallam.openai.api.logging.LogLevel
import com.aallam.openai.client.LoggingConfig
import com.aallam.openai.client.OpenAIHost
import com.aallam.openai.client.ProxyConfig
import com.aallam.openai.client.RetryStrategy
import io.ktor.client.HttpClientConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import java.net.InetSocketAddress
import java.net.Proxy
import kotlin.time.Duration.Companion.seconds
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.model.ModelId

/**
 * Create a logging configuration
 */
fun createLoggingConfig(logLevel: LogLevel = LogLevel.Info): LoggingConfig {
    return LoggingConfig(logLevel = logLevel)
}

/**
 * Create a timeout configuration
 */
fun createTimeout(seconds: Long = 60): Timeout {
    return Timeout(
        socket = seconds.seconds,
        connect = seconds.seconds,
        request = seconds.seconds
    )
}

/**
 * Create OpenAI host configuration
 */
fun createOpenAIHost(hostUrl: String = ""): OpenAIHost {
    return if (hostUrl.isEmpty()) {
        OpenAIHost.OpenAI
    } else {
        OpenAIHost(hostUrl)
    }
}

/**
 * Create proxy configuration from Java Proxy
 */
fun createProxyConfig(proxy: Proxy?): ProxyConfig? {
    return proxy?.let {
        val address = it.address()
        if (address is InetSocketAddress) {
            val proxyUrl = "http://${address.hostString}:${address.port}"
            ProxyConfig.Http(proxyUrl)
        } else {
            null
        }
    }
}

/**
 * Create retry strategy
 */
fun createRetryStrategy(maxRetries: Int = 3): RetryStrategy {
    return RetryStrategy(maxRetries = maxRetries)
}

/**
 * Create an empty HTTP client config (no-op)
 */
fun createEmptyHttpConfig(): HttpClientConfig<*>.() -> Unit {
    return {}
}

/**
 * Create HTTP client config with logging
 */
fun createHttpConfigWithLogging(): HttpClientConfig<*>.() -> Unit {
    return {
        // Add any logging configuration here
        // Example: install(Logging) { level = LogLevel.INFO }
    }
}

/**
 * Create custom headers map
 */
fun createHeaders(vararg pairs: Pair<String, String>): Map<String, String> {
    return mapOf(*pairs)
}

/**
 * Create HTTP client with Android engine
 */
fun createHttpClient(): HttpClient {
    return HttpClient(Android)
}

fun makeChatCompletionRequest(
    model: String,
    messages: List<ChatMessage>,

    ): ChatCompletionRequest {
    return ChatCompletionRequest(
        model = ModelId(model),
        messages = messages,

        )
}
