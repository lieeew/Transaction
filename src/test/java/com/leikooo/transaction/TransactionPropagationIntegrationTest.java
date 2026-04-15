package com.leikooo.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.leikooo.transaction.domain.TxRecord;
import com.leikooo.transaction.service.OuterTransactionService;
import com.leikooo.transaction.tx.TxDemoMode;

@SpringBootTest
@DisplayName("事务传播集成测试（依赖本地 MySQL）")
class TransactionPropagationIntegrationTest {

    @Autowired
    private OuterTransactionService outerTransactionService;

    private String scene;

    @BeforeEach
    void setUp() {
        scene = "it_" + UUID.randomUUID().toString().replace("-", "");
        outerTransactionService.cleanupScene(scene);
    }

    @AfterEach
    void tearDown() {
        outerTransactionService.cleanupScene(scene);
    }

    @Nested
    @DisplayName("REQUIRED")
    class RequiredTests {

        @Test
        void withoutOuter_createsTransaction() {
            var r = outerTransactionService.requiredWithoutOuter(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getInnerState().isActualTransactionActive()).isTrue();
            assertThat(r.getInnerState().isNewTransaction()).isTrue();
            assertThat(r.getInnerState().getTransactionName()).contains("tx:inner:REQUIRED").contains(scene);
            assertThat(r.getRecordsAfter()).hasSize(1);
            assertThat(r.getRecordsAfter().get(0).getPropagation()).isEqualTo("REQUIRED");
        }

        @Test
        void withOuter_joinsExisting() {
            var r = outerTransactionService.requiredWithOuter(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getOuterStateBeforeCall().isActualTransactionActive()).isTrue();
            assertThat(r.getOuterStateBeforeCall().getTransactionName()).contains("tx:outer:REQUIRED").contains(scene);
            assertThat(r.getInnerState().isActualTransactionActive()).isTrue();
            assertThat(r.getInnerState().isNewTransaction()).isFalse();
            assertThat(r.getInnerState().getTransactionName()).contains("tx:inner:REQUIRED").contains(scene);
            assertThat(r.getRecordsAfter()).hasSize(1);
        }

        @Test
        void runMode_sameAsRequiredNoOuter() {
            var r = outerTransactionService.run(TxDemoMode.REQUIRED_NO_OUTER, scene);
            assertThat(r.getInnerState().getTransactionName()).startsWith("tx:inner:REQUIRED:");
        }
    }

    @Nested
    @DisplayName("SUPPORTS")
    class SupportsTests {

        @Test
        void withoutOuter_noTransaction() {
            var r = outerTransactionService.supportsWithoutOuter(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getInnerState().isActualTransactionActive()).isFalse();
            assertThat(r.getRecordsAfter()).hasSize(1);
        }

        @Test
        void withOuter_usesExisting() {
            var r = outerTransactionService.supportsWithOuter(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getInnerState().isActualTransactionActive()).isTrue();
            assertThat(r.getInnerState().getTransactionName()).contains("tx:inner:SUPPORTS").contains(scene);
            assertThat(r.getRecordsAfter()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("MANDATORY")
    class MandatoryTests {

        @Test
        void withoutOuter_throws() {
            var r = outerTransactionService.mandatoryWithoutOuter(scene);
            assertThat(r.getErrorMessage()).isNotNull();
            assertThat(r.getErrorMessage()).contains("IllegalTransactionStateException");
            assertThat(r.getRecordsAfter()).isEmpty();
        }

        @Test
        void withOuter_ok() {
            var r = outerTransactionService.mandatoryWithOuter(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getInnerState().getTransactionName()).contains("tx:inner:MANDATORY").contains(scene);
            assertThat(r.getRecordsAfter()).hasSize(1);
            assertThat(r.getRecordsAfter().get(0).getPropagation()).isEqualTo("MANDATORY");
        }
    }

    @Nested
    @DisplayName("REQUIRES_NEW")
    class RequiresNewTests {

        @Test
        void withOuterCommit_bothPersist() {
            var r = outerTransactionService.requiresNewOuterCommit(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getInnerState().getTransactionName()).contains("tx:inner:REQUIRES_NEW").contains(scene);
            assertThat(r.getRecordsAfter()).hasSize(2);
            assertThat(r.getRecordsAfter())
                    .extracting(TxRecord::getPropagation)
                    .containsExactlyInAnyOrder("REQUIRES_NEW", "REQUIRED");
        }

        @Test
        void outerRollback_innerStillCommitted() {
            var r = outerTransactionService.requiresNewOuterRollback(scene);
            assertThat(r.getErrorMessage()).contains("IllegalStateException");
            assertThat(r.getRecordsAfter()).hasSize(1);
            assertThat(r.getRecordsAfter().get(0).getPropagation()).isEqualTo("REQUIRES_NEW");
        }
    }

    @Nested
    @DisplayName("NOT_SUPPORTED")
    class NotSupportedTests {

        @Test
        void withOuter_suspendsAndInsertsWithoutTx() {
            var r = outerTransactionService.notSupportedWithOuter(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getInnerState().getDeclaredPropagation()).isEqualTo("NOT_SUPPORTED");
            assertThat(r.getInnerState().isActualTransactionActive()).isFalse();
            assertThat(r.getRecordsAfter()).hasSize(2);
            assertThat(r.getRecordsAfter())
                    .extracting(TxRecord::getPropagation)
                    .containsExactlyInAnyOrder("NOT_SUPPORTED", "REQUIRED");
        }
    }

    @Nested
    @DisplayName("NEVER")
    class NeverTests {

        @Test
        void withOuter_throwsAndNoRows() {
            var r = outerTransactionService.neverWithOuter(scene);
            assertThat(r.getErrorMessage()).isNotNull();
            assertThat(r.getErrorMessage()).contains("IllegalTransactionStateException");
            assertThat(r.getRecordsAfter()).isEmpty();
        }
    }

    @Nested
    @DisplayName("NESTED")
    class NestedTests {

        @Test
        void nestedFailure_doesNotAbortOuterCommit() {
            var r = outerTransactionService.nestedOuterCommit(scene);
            assertThat(r.getErrorMessage()).isNull();
            assertThat(r.getInnerState().getTransactionName()).contains("tx:inner:NESTED").contains(scene);
            assertThat(r.getRecordsAfter()).hasSize(2);
            assertThat(r.getRecordsAfter().get(0).getPropagation()).isEqualTo("REQUIRED");
            assertThat(r.getRecordsAfter().get(0).getRemark()).isEqualTo("before-nested");
            assertThat(r.getRecordsAfter().get(1).getPropagation()).isEqualTo("NESTED");
            assertThat(r.getRecordsAfter().get(1).getRemark()).isEqualTo("nested-ok");
            assertThat(r.getRecordsAfter())
                    .noneMatch(rec -> "nested-fail".equals(rec.getRemark()));
        }
    }
}
