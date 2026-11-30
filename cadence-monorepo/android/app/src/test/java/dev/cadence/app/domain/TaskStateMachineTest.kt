package dev.cadence.app.domain

import dev.cadence.app.data.TaskStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskStateMachineTest {
    @Test fun pendingTransitionsAreConstrained() {
        assertTrue(TaskStateMachine.canTransition(TaskStatus.PENDING, TaskStatus.IN_PROGRESS))
        assertTrue(TaskStateMachine.canTransition(TaskStatus.PENDING, TaskStatus.SKIPPED))
        assertTrue(TaskStateMachine.canTransition(TaskStatus.PENDING, TaskStatus.RESCHEDULED))
        assertFalse(TaskStateMachine.canTransition(TaskStatus.PENDING, TaskStatus.COMPLETED))
        assertFalse(TaskStateMachine.canTransition(TaskStatus.PENDING, TaskStatus.SNOOZED))
    }

    @Test fun inProgressTransitionsAreConstrained() {
        assertTrue(TaskStateMachine.canTransition(TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED))
        assertTrue(TaskStateMachine.canTransition(TaskStatus.IN_PROGRESS, TaskStatus.SNOOZED))
        assertTrue(TaskStateMachine.canTransition(TaskStatus.IN_PROGRESS, TaskStatus.SKIPPED))
        assertFalse(TaskStateMachine.canTransition(TaskStatus.IN_PROGRESS, TaskStatus.RESCHEDULED))
    }

    @Test fun completedAndSkippedCanBeReopenedButNotSnoozed() {
        listOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED).forEach { terminal ->
            assertTrue(TaskStateMachine.canTransition(terminal, TaskStatus.PENDING))
            assertFalse(TaskStateMachine.canTransition(terminal, TaskStatus.IN_PROGRESS))
        }
    }

    @Test fun timedHoldingStatesHaveExplicitRecoveryEdges() {
        listOf(TaskStatus.SNOOZED, TaskStatus.RESCHEDULED).forEach { holding ->
            assertTrue(TaskStateMachine.canTransition(holding, TaskStatus.IN_PROGRESS))
            assertTrue(TaskStateMachine.canTransition(holding, TaskStatus.SKIPPED))
            assertFalse(TaskStateMachine.canTransition(holding, TaskStatus.COMPLETED))
        }
    }
}
