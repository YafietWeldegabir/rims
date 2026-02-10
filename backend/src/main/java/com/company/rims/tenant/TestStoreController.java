package com.company.rims.tenant;

import com.company.rims.common.context.TenantStoreContext;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/stores/{storeId}")
public class TestStoreController {

    @GetMapping("/ping")
    public Map<String, Object> ping(@PathVariable String storeId) {
        return Map.of(
                "ok", true,
                "tenantId", TenantStoreContext.tenantId(),
                "storeId", TenantStoreContext.storeId()
        );
    }
}
