package br.com.condommus.app.core.usecases

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet

@Service
class GatehouseAlertStream {
    private val emitters =
        ConcurrentHashMap<String, CopyOnWriteArraySet<SseEmitter>>()

    fun subscribe(tenantId: String): SseEmitter {
        val emitter = SseEmitter(0L)
        val tenantEmitters = emitters.computeIfAbsent(tenantId) {
            CopyOnWriteArraySet()
        }
        tenantEmitters.add(emitter)

        val remove = {
            tenantEmitters.remove(emitter)
            if (tenantEmitters.isEmpty()) {
                emitters.remove(tenantId, tenantEmitters)
            }
        }
        emitter.onCompletion(remove)
        emitter.onTimeout {
            remove()
            emitter.complete()
        }
        emitter.onError { remove() }

        send(emitter, "connected", "{}")
        return emitter
    }

    fun publish(tenantId: String) {
        publish(tenantId, "alerts", "refresh")
    }

    fun publish(tenantId: String, event: String, data: String) {
        emitters[tenantId]?.forEach { emitter ->
            if (!send(emitter, event, data)) {
                remove(tenantId, emitter)
            }
        }
    }

    @Scheduled(fixedRate = 15000)
    fun heartbeat() {
        emitters.forEach { (tenantId, tenantEmitters) ->
            tenantEmitters.forEach { emitter ->
                if (!send(emitter, "heartbeat", "{}")) {
                    remove(tenantId, emitter)
                }
            }
        }
    }

    private fun send(
        emitter: SseEmitter,
        event: String,
        data: String
    ): Boolean =
        runCatching {
            emitter.send(
                SseEmitter.event()
                    .name(event)
                    .data(data)
            )
        }.isSuccess

    private fun remove(tenantId: String, emitter: SseEmitter) {
        emitters[tenantId]?.let { tenantEmitters ->
            tenantEmitters.remove(emitter)
            if (tenantEmitters.isEmpty()) {
                emitters.remove(tenantId, tenantEmitters)
            }
        }
    }
}
