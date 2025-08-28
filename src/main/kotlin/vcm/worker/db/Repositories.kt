package vcm.worker.db

import org.springframework.data.repository.kotlin.CoroutineCrudRepository


interface UploadedFileEventRepository : CoroutineCrudRepository<UploadedFileEvent, Long>