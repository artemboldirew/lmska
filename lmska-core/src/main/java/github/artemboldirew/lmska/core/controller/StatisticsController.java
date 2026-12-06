package github.artemboldirew.lmska.core.controller;

import com.github.artemboldirew.lmska.bring.annotation.Component;
import com.github.artemboldirew.lmska.bring.web.annotation.GET;
import com.github.artemboldirew.lmska.bring.web.annotation.Param;
import github.artemboldirew.lmska.core.dto.response.UserStatisticsDTO;
import github.artemboldirew.lmska.core.service.StatisticsService;

import java.util.UUID;

@Component
public final class StatisticsController {
    private final StatisticsService service;

    public StatisticsController(StatisticsService service) {
        this.service = service;
    }

    @GET("/statistics")
    public UserStatisticsDTO forUser(@Param("userId") UUID userId) {
        return UserStatisticsDTO.from(service.forUser(userId));
    }
}
