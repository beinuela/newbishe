package com.bishe.emergency;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 配送员推荐算法测试
 */
@DisplayName("配送员推荐测试")
public class CourierRecommendTest {

    /**
     * 模拟配送员推荐评分逻辑
     */
    static class CourierScorer {

        public double calculateScore(double distanceKm, int pendingCount, int locationAgeMin) {
            // 距离评分：1 / (1 + distanceKm)
            double distanceScore = 1.0 / (1.0 + distanceKm);

            // 工作量评分：1 / (1 + pendingCount)
            double workloadScore = 1.0 / (1.0 + pendingCount);

            // 位置新鲜度评分
            double freshScore;
            if (locationAgeMin <= 10) {
                freshScore = 1.0;
            } else if (locationAgeMin <= 30) {
                freshScore = 0.7;
            } else {
                freshScore = 0.4;
            }

            // 综合评分：0.55 * 距离 + 0.35 * 工作量 + 0.10 * 新鲜度
            return (0.55 * distanceScore + 0.35 * workloadScore + 0.10 * freshScore) * 100;
        }

        public List<String> generateReasons(double distanceKm, int pendingCount, int locationAgeMin) {
            List<String> reasons = new ArrayList<>();

            if (pendingCount == 0) {
                reasons.add("当前无待处理任务");
            } else if (pendingCount <= 2) {
                reasons.add("任务量较少");
            }

            if (distanceKm < 3) {
                reasons.add("距离较近");
            }

            if (locationAgeMin <= 10) {
                reasons.add("位置更新及时");
            } else if (locationAgeMin >= 999) {
                reasons.add("缺少位置数据，按任务量均衡推荐");
            } else if (locationAgeMin > 30) {
                reasons.add("位置更新时间较旧，已降权");
            }

            return reasons;
        }
    }

    @Test
    @DisplayName("评分公式验证 - 近距离低任务量高新鲜度应得高分")
    void testHighScoreScenario() {
        CourierScorer scorer = new CourierScorer();

        // 最优情况：距离近、无待处理任务、位置刚更新
        double score = scorer.calculateScore(1.0, 0, 5);

        // 期望高分
        assertTrue(score > 60);
        System.out.println("最优情况评分：" + score);
    }

    @Test
    @DisplayName("评分公式验证 - 远距离高任务量低新鲜度应得低分")
    void testLowScoreScenario() {
        CourierScorer scorer = new CourierScorer();

        // 最差情况：距离远、待处理任务多、位置过期
        double score = scorer.calculateScore(10.0, 5, 60);

        // 期望低分
        assertTrue(score < 30);
        System.out.println("最差情况评分：" + score);
    }

    @Test
    @DisplayName("推荐排序验证 - 近距离应排在远距离前面")
    void testDistancePriority() {
        CourierScorer scorer = new CourierScorer();

        double nearScore = scorer.calculateScore(2.0, 1, 10);
        double farScore = scorer.calculateScore(8.0, 1, 10);

        assertTrue(nearScore > farScore);
        System.out.println("近距离评分：" + nearScore + ", 远距离评分：" + farScore);
    }

    @Test
    @DisplayName("推荐排序验证 - 低任务量应排在高任务量前面")
    void testWorkloadPriority() {
        CourierScorer scorer = new CourierScorer();

        double lowWorkloadScore = scorer.calculateScore(3.0, 0, 10);
        double highWorkloadScore = scorer.calculateScore(3.0, 5, 10);

        assertTrue(lowWorkloadScore > highWorkloadScore);
        System.out.println("低任务量评分：" + lowWorkloadScore + ", 高任务量评分：" + highWorkloadScore);
    }

    @Test
    @DisplayName("位置新鲜度影响验证")
    void testFreshScoreImpact() {
        CourierScorer scorer = new CourierScorer();

        double freshScore = scorer.calculateScore(3.0, 1, 5); // 新鲜：5分钟
        double staleScore = scorer.calculateScore(3.0, 1, 60); // 过期：60分钟

        assertTrue(freshScore > staleScore);
        System.out.println("位置新鲜评分：" + freshScore + ", 位置过期评分：" + staleScore);
    }

    @Test
    @DisplayName("推荐理由生成验证")
    void testReasonGeneration() {
        CourierScorer scorer = new CourierScorer();

        // 无待处理任务 + 距离近 + 位置及时
        List<String> reasons1 = scorer.generateReasons(2.0, 0, 5);
        assertTrue(reasons1.contains("当前无待处理任务"));
        assertTrue(reasons1.contains("距离较近"));
        assertTrue(reasons1.contains("位置更新及时"));

        // 无位置数据
        List<String> reasons2 = scorer.generateReasons(5.0, 2, 999);
        assertTrue(reasons2.contains("任务量较少"));
        assertTrue(reasons2.contains("缺少位置数据，按任务量均衡推荐"));

        System.out.println("理由1：" + reasons1);
        System.out.println("理由2：" + reasons2);
    }

    @Test
    @DisplayName("多配送员排序验证")
    void testMultipleCouriersRanking() {
        CourierScorer scorer = new CourierScorer();

        // 配送员A：近、少任务、位置新鲜
        double scoreA = scorer.calculateScore(1.5, 0, 5);

        // 配送员B：中等距离、少任务
        double scoreB = scorer.calculateScore(4.0, 1, 15);

        // 配送员C：远、多任务
        double scoreC = scorer.calculateScore(8.0, 4, 40);

        // 排序验证
        assertTrue(scoreA > scoreB);
        assertTrue(scoreB > scoreC);

        System.out.println("配送员A评分：" + scoreA);
        System.out.println("配送员B评分：" + scoreB);
        System.out.println("配送员C评分：" + scoreC);
    }
}
