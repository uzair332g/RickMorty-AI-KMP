package io.github.uzair332g.rickmorty.server

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer

fun main() {
    val config = ProxyConfig.from(System.getenv())
    embeddedServer(CIO, port = config.port, host = "0.0.0.0") {
        aiProxy(config, HttpClient(OkHttp))
    }.start(wait = true)
}
