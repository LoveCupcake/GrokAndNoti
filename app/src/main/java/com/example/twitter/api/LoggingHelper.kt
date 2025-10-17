package com.example.twitter.api

import com.aallam.openai.api.logging.LogLevel
import com.aallam.openai.client.LoggingConfig

fun createLoggingConfig(): LoggingConfig = LoggingConfig(logLevel = LogLevel.Info)