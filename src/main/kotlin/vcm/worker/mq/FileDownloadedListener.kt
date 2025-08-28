package vcm.worker.mq

import org.springframework.stereotype.Component
import org.springframework.amqp.rabbit.annotation.RabbitListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import vcm.worker.mq.dto.FileDownloadedEvent
import vcm.worker.db.UploadedFileEvent
import vcm.worker.db.UploadedFileEventRepository

@Component
class FileDownloadedListener(
    private val repo: UploadedFileEventRepository
) {
    private val ioScope = CoroutineScope(Dispatchers.IO)

    @RabbitListener(queues = ["\${app.rabbit.downloadedQueue}"])
    fun onDownloaded(evt: FileDownloadedEvent) {
        ioScope.launch {
            // idempotencia opcional: verifica si ya insertaste este evento (por objectName + timestamp/traceId)
            repo.save(
                UploadedFileEvent(
                    objectName = evt.objectName,
                    filename   = evt.filename,
                    eventType  = "FILE_DOWNLOADED"
                )
            )
        }
    }
}