package github.artemboldirew.lmska.core.dto.response;

import github.artemboldirew.lmska.core.service.StatisticsService.UserStatistics;

public record UserStatisticsDTO(long total, long inProgress, long submitted, long correct,
                                long incorrect, double correctPercent, double averageScore) {
    public static UserStatisticsDTO from(UserStatistics statistics) {
        return new UserStatisticsDTO(statistics.total(), statistics.inProgress(), statistics.submitted(),
                statistics.correct(), statistics.incorrect(), statistics.correctPercent(), statistics.averageScore());
    }
}
