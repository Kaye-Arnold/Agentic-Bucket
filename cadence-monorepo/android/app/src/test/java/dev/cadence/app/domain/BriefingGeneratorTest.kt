package dev.cadence.app.domain

import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus
import org.junit.Assert.assertTrue
import org.junit.Test

class BriefingGeneratorTest {
    @Test fun morningBriefingIsStableAndLocal() {
        val text = BriefingGenerator.morning(listOf(TaskEntity(title = "Read notes", scheduledTime = 10L)))
        assertTrue(text.contains("Read notes"))
        assertTrue(text.contains("1 active task"))
    }

    @Test fun wrapUpCountsStatuses() {
        val text = BriefingGenerator.evening(
            listOf(
                TaskEntity(title = "A", scheduledTime = 1L, status = TaskStatus.COMPLETED),
                TaskEntity(title = "B", scheduledTime = 2L, status = TaskStatus.SKIPPED),
                TaskEntity(title = "C", scheduledTime = 3L, status = TaskStatus.PENDING)
            )
        )
        assertTrue(text.contains("1 task completed"))
        assertTrue(text.contains("1 skipped"))
        assertTrue(text.contains("1 still open"))
    }
}
