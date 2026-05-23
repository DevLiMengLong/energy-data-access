package io.github.energyiot.data.access.adapter.http;

import io.github.energyiot.data.access.latest.LatestCleanPoint;
import io.github.energyiot.data.access.query.PageResult;
import io.github.energyiot.data.access.query.PointQueryRequest;
import io.github.energyiot.data.access.query.PointQueryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/query")
public class PointQueryController {
    private final PointQueryService queryService;

    public PointQueryController(PointQueryService queryService) {
        this.queryService = queryService;
    }

    @PostMapping("/raw/points")
    public PageResult rawPoints(@RequestBody PointQueryRequest request) {
        return queryService.rawPoints(request);
    }

    @PostMapping("/clean/points")
    public PageResult cleanPoints(@RequestBody PointQueryRequest request) {
        return queryService.cleanPoints(request);
    }

    @PostMapping("/clean/latest")
    public List<LatestCleanPoint> latest(@RequestBody PointQueryRequest request) {
        return queryService.latest(request);
    }

    @PostMapping("/aggregate/points")
    public PageResult aggregatePoints(@RequestBody PointQueryRequest request) {
        return queryService.aggregatePoints(request);
    }
}
