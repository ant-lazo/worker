package vcm.worker.db

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table


@Table("uploaded_file_event")
data class UploadedFileEvent(
    @Id
    val id: Long? = null,
    @Column("object_name")
    val objectName: String,
    @Column("filename")
    val filename: String,
    @Column("event_type")
    val eventType: String,
)