package com.leikooo.transaction.web;

import java.util.List;
import java.util.function.Supplier;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.leikooo.transaction.domain.TxRecord;
import com.leikooo.transaction.model.TransactionDemoResult;
import com.leikooo.transaction.model.TransactionStateResponse;
import com.leikooo.transaction.service.OuterTransactionService;
import com.leikooo.transaction.tx.TransactionLabel;
import com.leikooo.transaction.tx.TxDemoMode;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/tx")
@RequiredArgsConstructor
public class TransactionDemoController {

    private final OuterTransactionService outerTransactionService;

    private TransactionStateResponse invoke(
            TxDemoMode mode, String scene, HttpServletRequest request, Supplier<TransactionDemoResult> action) {
        String path = request != null ? request.getRequestURI() : null;
        TransactionLabel.putDemoContext(mode, scene);
        try {
            log.info("tx demo start mode={} scene={} path={}", mode.name(), scene, path);
            TransactionDemoResult result = action.get();
            log.info("tx demo end mode={} scene={} scenario={} records={} err={}",
                    mode.name(), scene, result.getScenario(),
                    result.getRecordsAfter() != null ? result.getRecordsAfter().size() : 0,
                    result.getErrorMessage());
            return TransactionStateResponse.of(mode, path, result);
        } finally {
            TransactionLabel.clearAll();
        }
    }

    @GetMapping("/modes")
    public List<TxModeInfo> modes() {
        return TxDemoMode.all().stream().map(TxModeInfo::from).toList();
    }

    @GetMapping("/demo")
    public TransactionStateResponse demo(
            @RequestParam("mode") String mode,
            @RequestParam("scene") String scene,
            HttpServletRequest request) {
        TxDemoMode m = TxDemoMode.fromParam(mode);
        return invoke(m, scene, request, () -> outerTransactionService.run(m, scene));
    }

    @DeleteMapping("/cleanup")
    public void cleanup(@RequestParam("scene") String scene) {
        outerTransactionService.cleanupScene(scene);
    }

    @GetMapping("/records")
    public List<TxRecord> records(@RequestParam("scene") String scene) {
        return outerTransactionService.listByScene(scene);
    }

    @GetMapping("/required/no-outer")
    public TransactionStateResponse requiredNoOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.REQUIRED_NO_OUTER, scene, request, () -> outerTransactionService.requiredWithoutOuter(scene));
    }

    @GetMapping("/required/with-outer")
    public TransactionStateResponse requiredWithOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.REQUIRED_WITH_OUTER, scene, request, () -> outerTransactionService.requiredWithOuter(scene));
    }

    @GetMapping("/supports/no-outer")
    public TransactionStateResponse supportsNoOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.SUPPORTS_NO_OUTER, scene, request, () -> outerTransactionService.supportsWithoutOuter(scene));
    }

    @GetMapping("/supports/with-outer")
    public TransactionStateResponse supportsWithOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.SUPPORTS_WITH_OUTER, scene, request, () -> outerTransactionService.supportsWithOuter(scene));
    }

    @GetMapping("/mandatory/no-outer")
    public TransactionStateResponse mandatoryNoOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.MANDATORY_NO_OUTER, scene, request, () -> outerTransactionService.mandatoryWithoutOuter(scene));
    }

    @GetMapping("/mandatory/with-outer")
    public TransactionStateResponse mandatoryWithOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.MANDATORY_WITH_OUTER, scene, request, () -> outerTransactionService.mandatoryWithOuter(scene));
    }

    @GetMapping("/requires-new/commit")
    public TransactionStateResponse requiresNewCommit(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.REQUIRES_NEW_COMMIT, scene, request, () -> outerTransactionService.requiresNewOuterCommit(scene));
    }

    @GetMapping("/requires-new/outer-rollback")
    public TransactionStateResponse requiresNewOuterRollback(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.REQUIRES_NEW_OUTER_ROLLBACK, scene, request,
                () -> outerTransactionService.requiresNewOuterRollback(scene));
    }

    @GetMapping("/not-supported/with-outer")
    public TransactionStateResponse notSupportedWithOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.NOT_SUPPORTED_WITH_OUTER, scene, request,
                () -> outerTransactionService.notSupportedWithOuter(scene));
    }

    @GetMapping("/never/with-outer")
    public TransactionStateResponse neverWithOuter(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.NEVER_WITH_OUTER, scene, request, () -> outerTransactionService.neverWithOuter(scene));
    }

    @GetMapping("/nested/outer-commit")
    public TransactionStateResponse nestedOuterCommit(
            @RequestParam("scene") String scene, HttpServletRequest request) {
        return invoke(TxDemoMode.NESTED_OUTER_COMMIT, scene, request, () -> outerTransactionService.nestedOuterCommit(scene));
    }
}
