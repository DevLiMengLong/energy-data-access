package io.github.energyiot.data.access.configuration;

import io.github.energyiot.data.access.cleaning.CleanPointConfigProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CleanPointConfigService {
    private final JdbcTemplate jdbcTemplate;
    private final String configTable;
    private final CleanPointConfigProvider configProvider;

    public CleanPointConfigService(JdbcTemplate jdbcTemplate, String configTable, CleanPointConfigProvider configProvider) {
        this.jdbcTemplate = jdbcTemplate;
        this.configTable = configTable;
        this.configProvider = configProvider;
    }

    public void save(CleanPointConfigSaveRequest request) {
        validate(request);
        String sql = "INSERT INTO " + configTable + " (tenant_mark, model_mark, param_mark, transform_formula, min_value, max_value, max_delta, "
                + "is_cumulative, rollover_enabled, rollover_max_value, rollover_min_previous_value, rollover_max_current_value, enabled, version, updated_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now())";
        jdbcTemplate.update(sql,
                request.getTenantMark(), request.getModelMark(), request.getParamMark(),
                StringUtils.hasText(request.getTransformFormula()) ? request.getTransformFormula() : "x",
                request.getMinValue(), request.getMaxValue(), request.getMaxDelta(),
                request.isCumulative() ? 1 : 0,
                request.isRolloverEnabled() ? 1 : 0,
                request.getRolloverMaxValue(), request.getRolloverMinPreviousValue(), request.getRolloverMaxCurrentValue(),
                request.isEnabled() ? 1 : 0,
                System.currentTimeMillis());
        configProvider.reload();
    }

    public void disable(CleanPointConfigQueryRequest request) {
        CleanPointConfigSaveRequest save = new CleanPointConfigSaveRequest();
        save.setTenantMark(request.getTenantMark());
        save.setModelMark(request.getModelMark());
        save.setParamMark(request.getParamMark());
        save.setEnabled(false);
        save(save);
    }

    public List<Map<String, Object>> list(CleanPointConfigQueryRequest request) {
        StringBuilder sql = new StringBuilder("SELECT * FROM ").append(configTable).append(" FINAL WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(request.getTenantMark())) {
            sql.append(" AND tenant_mark = ?");
            args.add(request.getTenantMark());
        }
        if (StringUtils.hasText(request.getModelMark())) {
            sql.append(" AND model_mark = ?");
            args.add(request.getModelMark());
        }
        if (StringUtils.hasText(request.getParamMark())) {
            sql.append(" AND param_mark = ?");
            args.add(request.getParamMark());
        }
        sql.append(" ORDER BY tenant_mark, model_mark, param_mark");
        return jdbcTemplate.queryForList(sql.toString(), args.toArray());
    }

    public void reload() {
        configProvider.reload();
    }

    private static void validate(CleanPointConfigSaveRequest request) {
        if (!StringUtils.hasText(request.getTenantMark()) || !StringUtils.hasText(request.getModelMark()) || !StringUtils.hasText(request.getParamMark())) {
            throw new IllegalArgumentException("tenantMark, modelMark and paramMark are required");
        }
    }
}
