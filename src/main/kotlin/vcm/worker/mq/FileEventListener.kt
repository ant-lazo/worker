package vcm.worker.mq

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import vcm.worker.db.UploadedFileEvent
import vcm.worker.db.UploadedFileEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import vcm.worker.mq.dto.FileUploadedEvent


@Component
class FileEventListener(
    private val repo: UploadedFileEventRepository
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val mapper = jacksonObjectMapper()
    private val ioScope = CoroutineScope(Dispatchers.IO)


    /**
     * Escucha mensajes de la cola y los persiste con R2DBC sin bloquear el thread del listener.
     */
    @RabbitListener(queues = ["\${app.rabbit.queue}"])
    fun onMessage(evt: FileUploadedEvent) {
        ioScope.launch {
            val entity = UploadedFileEvent(
                objectName = evt.objectName,
                filename   = evt.filename,
                eventType  = evt.event
            )
            repo.save(entity)
        }
    }
}